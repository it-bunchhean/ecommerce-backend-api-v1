package com.it_chhean.ecommerce.identity.application.service;

import com.it_chhean.ecommerce.identity.application.dto.IssuedRefreshToken;
import com.it_chhean.ecommerce.identity.application.dto.response.AuthResponse;

public interface RefreshTokenService {

    AuthResponse refresh(String rawRefreshToken);

    IssuedRefreshToken createForUser(Long userId);

    void logout(String rawRefreshToken);

    void logoutAll(Long userId);

}
