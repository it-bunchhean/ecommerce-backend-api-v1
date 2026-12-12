package com.it_chhean.ecommerce.product.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateVariantRequest(
    @NotBlank
    @Size(max = 120)
    String name,

    String color,

    String imageUrl,

    @NotBlank
    @Size(max = 100)
    String sku,

    @NotNull
    @PositiveOrZero
    Integer stockQuantity
) {}
