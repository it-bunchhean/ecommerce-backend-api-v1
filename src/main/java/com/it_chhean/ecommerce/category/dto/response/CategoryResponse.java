package com.it_chhean.ecommerce.category.dto.response;


import java.time.Instant;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        String slug,
        String imageUrl,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt
)  {}
