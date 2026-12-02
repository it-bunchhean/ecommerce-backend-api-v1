package com.it_chhean.ecommerce.identity.application.dto;

import java.time.Instant;

public record IssuedRefreshToken(String rawRefreshToken, Instant expiryAt) {
}
