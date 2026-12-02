package com.it_chhean.ecommerce.identity.application.dto.response;

import java.time.Instant;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    long accessTokenExpiresIn,
    Instant refreshTokenExpiresAt
) {
    public static AuthResponse of(
            String accessToken,
            String rawRefreshToken,
            long accessTtlSeconds,
            Instant refreshExpiryAt
    ) {
        return new AuthResponse(
                accessToken, rawRefreshToken, "Bearer", accessTtlSeconds, refreshExpiryAt);
    }
}
