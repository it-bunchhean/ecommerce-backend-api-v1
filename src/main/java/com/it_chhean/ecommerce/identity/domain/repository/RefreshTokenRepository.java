package com.it_chhean.ecommerce.identity.domain.repository;

import com.it_chhean.ecommerce.identity.domain.model.RefreshToken;
import java.util.Optional;

public interface RefreshTokenRepository {

     RefreshToken save(RefreshToken token);

     Optional<RefreshToken> findByTokenHash(String tokenHash);

     void revokeAllByUserId(Long userId);

     void deleteByUserId(Long userId);   // new

     void flush();
}
