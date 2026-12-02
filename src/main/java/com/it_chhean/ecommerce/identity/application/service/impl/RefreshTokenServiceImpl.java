package com.it_chhean.ecommerce.identity.application.service.impl;

import com.it_chhean.ecommerce.common.utils.TokenGenerator;
import com.it_chhean.ecommerce.common.utils.TokenHasher;
import com.it_chhean.ecommerce.identity.application.dto.response.RefreshTokenResponse;
import com.it_chhean.ecommerce.identity.application.service.RefreshTokenService;
import com.it_chhean.ecommerce.identity.domain.model.RefreshToken;
import com.it_chhean.ecommerce.identity.domain.model.User;
import com.it_chhean.ecommerce.identity.domain.repository.RefreshTokenRepository;
import com.it_chhean.ecommerce.identity.domain.repository.UserRepository;
import com.it_chhean.ecommerce.identity.infrastructure.security.jwt.JwtService;
import com.it_chhean.ecommerce.identity.infrastructure.security.user.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final Clock clock;

    @Value("${security.jwt.refresh-token-expiration:10d}")
    private Duration refreshTtl;

    @Value("${security.jwt.access-token-expiration:15m}")
    private Duration accessTtl;

    @Override
    @Transactional
    public String createForUser(Long userId) {
        Instant now = Instant.now(clock);

        String rawToken = TokenGenerator.secureRandom();
        RefreshToken token = RefreshToken.issue(userId, TokenHasher.sha256(rawToken), now, refreshTtl);

        refreshTokenRepository.save(token);
        return rawToken;                          // only time the raw value exists
    }

    @Override
    @Transactional(noRollbackFor = RuntimeException.class)
    public RefreshTokenResponse refresh(String rawRefreshToken) {
        Instant now = Instant.now(clock);

        RefreshToken current = refreshTokenRepository
                .findByTokenHash(TokenHasher.sha256(rawRefreshToken))
                .orElseThrow(RuntimeException::new);

        // Reuse detection: a revoked token being presented again is suspicious
        if (current.isRevoked()) {
            refreshTokenRepository.revokeAllByUserId(current.getUserId());
            throw new RuntimeException();
        }

        if (current.isExpired(now)) {
            throw new RuntimeException();
        }

        User user = userRepository.findById(current.getUserId())
                .orElseThrow(RuntimeException::new);

        current.revoke();
        refreshTokenRepository.save(current);

        String newRaw = TokenGenerator.secureRandom();
        RefreshToken saved = refreshTokenRepository.save(
                RefreshToken.issue(user.getId(), TokenHasher.sha256(newRaw), now, refreshTtl));

        UserDetails userDetails = new CustomUserDetails(user);

        String accessToken = jwtService.geneateToken(userDetails);

        return RefreshTokenResponse.of(accessToken, newRaw, accessTtl.toSeconds(), saved.getExpiryAt());
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenRepository.findByTokenHash(TokenHasher.sha256(rawRefreshToken))
                .ifPresent(token -> {
                    token.revoke();
                    refreshTokenRepository.save(token);
                });
    }

    @Override
    @Transactional
    public void logoutAll(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

}