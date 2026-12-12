package com.it_chhean.ecommerce.product.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductSpecRequest(
    @NotBlank
    @Size(max = 120)
    String label,

    @NotBlank
    @Size(max = 500)
    String value
) {}
