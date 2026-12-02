package com.it_chhean.ecommerce.identity.infrastructure.persistence.impl;

import com.it_chhean.ecommerce.identity.domain.model.RefreshToken;
import com.it_chhean.ecommerce.identity.domain.repository.RefreshTokenRepository;
import com.it_chhean.ecommerce.identity.infrastructure.persistence.SpringDataUserRepository;
import com.it_chhean.ecommerce.identity.infrastructure.persistence.jpa.RefreshTokenJpaEntity;
import com.it_chhean.ecommerce.identity.infrastructure.persistence.jpa.SpringDataRefreshTokenRepository;
import com.it_chhean.ecommerce.identity.infrastructure.persistence.jpa.UserJpaEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RefreshTokenRepositryImpl implements RefreshTokenRepository {

    private final SpringDataRefreshTokenRepository refreshTokenRepository;
    private final SpringDataUserRepository userRepository;

    public RefreshTokenRepositryImpl(SpringDataRefreshTokenRepository refreshTokenRepository, SpringDataUserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        UserJpaEntity userRef = userRepository.getReferenceById(token.getUserId());
        return refreshTokenRepository.save(RefreshTokenJpaEntity.fromDomain(token, userRef)).toDomain();
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return refreshTokenRepository.findByTokenHash(tokenHash).map(RefreshTokenJpaEntity::toDomain);
    }

    @Override
    public void revokeAllByUserId(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    @Override
    public void deleteByUserId(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    @Override
    public void flush() {
        refreshTokenRepository.flush();
    }
}
