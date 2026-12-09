package com.it_chhean.ecommerce.identity.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
                @NotBlank(message = "Token is required") String refreshToken
) {
    @Override
    public String toString() {
        return "RefreshTokenRequest[refreshToken=***]";
    }
}
