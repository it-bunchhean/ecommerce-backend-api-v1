package com.it_chhean.ecommerce.identity.application.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VerifyEmailResponse(
        @NotBlank String success,
        @NotBlank String message,
        @NotBlank String accessToken,
        @NotNull UserSummaryResponse user
) {}
