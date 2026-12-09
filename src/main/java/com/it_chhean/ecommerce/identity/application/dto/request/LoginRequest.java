package com.it_chhean.ecommerce.identity.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record LoginRequest(
        @NotBlank(message = "Email cannot be blank")
        @Email(message = "Invalid email format")
        @Size(max = 50, message = "Email is too long")
        String email,

        @NotBlank(message = "Password cannot be blank")
        @Size(min = 8, max = 72, message = "Password must be 8-72 characters long")
        String password
) {
    public LoginRequest {
        email = email != null ? email.trim().toLowerCase(Locale.ROOT) : null;
    }

    @Override
    public String toString() {
        return "LoginRequest[email=" + email + "]";
    }
}
