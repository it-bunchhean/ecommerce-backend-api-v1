package com.it_chhean.ecommerce.identity.application.service;

import com.it_chhean.ecommerce.identity.application.dto.response.RefreshTokenResponse;

public interface RefreshTokenService {

    RefreshTokenResponse refresh(String rawRefreshToken);

    String createForUser(Long userId);          // used by login, returns the raw token

    void logout(String rawRefreshToken);

    void logoutAll(Long userId);

}
