package com.it_chhean.ecommerce.identity.application.dto.request;

import com.it_chhean.ecommerce.identity.domain.model.UserStatus;

import java.util.Set;

public record UserRequest(
        String username,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        UserStatus status,
        Set<String> roles
) {}
