package com.it_chhean.ecommerce.identity.application.service.impl;

import com.it_chhean.ecommerce.common.exception.InvalidRefreshTokenException;
import com.it_chhean.ecommerce.common.utils.TokenGenerator;
import com.it_chhean.ecommerce.common.utils.TokenHasher;
import com.it_chhean.ecommerce.identity.application.dto.IssuedRefreshToken;
import com.it_chhean.ecommerce.identity.application.dto.JwtProperties;
import com.it_chhean.ecommerce.identity.application.dto.response.AuthResponse;
import com.it_chhean.ecommerce.identity.application.service.RefreshTokenService;
import com.it_chhean.ecommerce.identity.domain.model.RefreshToken;
import com.it_chhean.ecommerce.identity.domain.model.User;
import com.it_chhean.ecommerce.identity.domain.repository.RefreshTokenRepository;
import com.it_chhean.ecommerce.identity.domain.repository.UserRepository;
import com.it_chhean.ecommerce.identity.infrastructure.security.jwt.JwtService;
import com.it_chhean.ecommerce.identity.infrastructure.security.user.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final Clock clock = Clock.systemUTC();

    @Override
    @Transactional
    public IssuedRefreshToken createForUser(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
        refreshTokenRepository.flush();

        Instant now = Instant.now(clock);
        String rawToken = TokenGenerator.secureRandom();

        RefreshToken saved = refreshTokenRepository.save(
                RefreshToken.issue(userId, TokenHasher.sha256(rawToken), now,
                        jwtProperties.refreshTokenExpiration()));

        return new IssuedRefreshToken(rawToken, saved.getExpiryAt());
    }

    @Override
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public AuthResponse refresh(String rawRefreshToken) {
        Instant now = Instant.now(clock);

        RefreshToken current = refreshTokenRepository
                .findByTokenHash(TokenHasher.sha256(rawRefreshToken))
                .orElseThrow(InvalidRefreshTokenException::new);

        if (current.isRevoked()) {
            refreshTokenRepository.revokeAllByUserId(current.getUserId());
            throw new InvalidRefreshTokenException();
        }

        if (current.isExpired(now)) {
            throw new InvalidRefreshTokenException();
        }

        User user = userRepository.findById(current.getUserId())
                .orElseThrow(InvalidRefreshTokenException::new);

        if (user.isSuspended()) {
            refreshTokenRepository.revokeAllByUserId(user.getId());
            throw new InvalidRefreshTokenException();
        }

        current.revoke();
        refreshTokenRepository.save(current);

        String newRaw = TokenGenerator.secureRandom();
        RefreshToken saved = refreshTokenRepository.save(
                RefreshToken.issue(user.getId(), TokenHasher.sha256(newRaw), now,
                        jwtProperties.refreshTokenExpiration()));

        UserDetails userDetails = new CustomUserDetails(user);

        String accessToken = jwtService.generateToken(userDetails);

        return AuthResponse.of(
                accessToken,
                newRaw,
                jwtProperties.accessTokenExpiration().toSeconds(),
                saved.getExpiryAt());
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
