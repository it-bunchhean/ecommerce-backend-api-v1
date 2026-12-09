package com.it_chhean.ecommerce.identity.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RoleRequest(
        @NotBlank(message = "Role name cannot be blank")
        String name
) {}
