package com.it_chhean.ecommerce.identity.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
        @NotBlank String refreshToken
) {
    @Override
    public String toString() {
        return "LogoutRequest[refreshToken=***]";
    }
}
