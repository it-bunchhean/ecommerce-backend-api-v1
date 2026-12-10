package com.it_chhean.ecommerce.category.dto.response;


import java.time.Instant;

public record CategoryResponse(
        String name,
        String description,
        String slug,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt
)  {}
