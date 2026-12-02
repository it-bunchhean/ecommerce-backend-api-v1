package com.it_chhean.ecommerce.identity.application.dto.response;

import java.time.Instant;

public record RefreshTokenResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    long accessTokenExpiresIn,
    Instant refreshTokenExpiresAt
) {
    public static RefreshTokenResponse of(
            String accessToken,
            String rawRefreshToken,
            long accessTtlSeconds,
            Instant refreshExpiryAt
    ) {
        return new RefreshTokenResponse(
                accessToken, rawRefreshToken, "Bearer", accessTtlSeconds, refreshExpiryAt);
    }
}
