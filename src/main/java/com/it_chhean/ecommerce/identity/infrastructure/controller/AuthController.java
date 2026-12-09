package com.it_chhean.ecommerce.identity.infrastructure.controller;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;

import com.it_chhean.ecommerce.common.exception.InvalidRefreshTokenException;
import com.it_chhean.ecommerce.identity.application.dto.request.LoginRequest;
import com.it_chhean.ecommerce.identity.application.dto.request.LogoutRequest;
import com.it_chhean.ecommerce.identity.application.dto.request.RefreshTokenRequest;
import com.it_chhean.ecommerce.identity.application.dto.request.RegisterRequest;
import com.it_chhean.ecommerce.identity.application.dto.response.AuthResponse;
import com.it_chhean.ecommerce.identity.application.dto.response.UserResponse;
import com.it_chhean.ecommerce.identity.application.service.AuthService;
import com.it_chhean.ecommerce.identity.application.service.RefreshTokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final String REFRESH_TOKEN_COOKIE = "token";
    private static final String AUTH_PATH = "/auth";

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(
            AuthService authService,
            RefreshTokenService refreshTokenService
    ) {
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse created = authService.registerUseCase(request);
        return ResponseEntity.created(URI.create("/api/v1/users/" + created.id())).body(created);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        AuthResponse auth = authService.loginUseCase(request);

        writeRefreshTokenCookie(
                httpRequest,
                httpResponse,
                auth.refreshToken(),
                auth.refreshTokenExpiresAt()
        );

        return ResponseEntity.ok(auth);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @RequestBody(required = false) RefreshTokenRequest body,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        String refreshToken = resolveRefreshToken(
                httpRequest,
                body != null ? body.refreshToken() : null
        );

        if (refreshToken == null) {
            throw new InvalidRefreshTokenException();
        }

        AuthResponse auth = refreshTokenService.refresh(refreshToken);

        writeRefreshTokenCookie(
                httpRequest,
                httpResponse,
                auth.refreshToken(),
                auth.refreshTokenExpiresAt()
        );

        return ResponseEntity.ok(auth);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestBody(required = false) LogoutRequest body,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        String refreshToken = resolveRefreshToken(
                httpRequest,
                body != null ? body.refreshToken() : null
        );

        // Logout is idempotent: revoke the token when we know it, always clear the cookie.
        if (refreshToken != null) {
            refreshTokenService.logout(refreshToken);
        }

        clearRefreshTokenCookie(httpRequest, httpResponse);

        return ResponseEntity.noContent().build();
    }

    private String resolveRefreshToken(HttpServletRequest request, String bodyToken) {
        return readRefreshTokenCookie(request)
                .filter(token -> !token.isBlank())
                .orElseGet(() -> {
                    if (bodyToken != null && !bodyToken.isBlank()) {
                        return bodyToken;
                    }
                    return null;
                });
    }

    private Optional<String> readRefreshTokenCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return Optional.empty();
        }

        return Arrays.stream(cookies)
                .filter(cookie -> REFRESH_TOKEN_COOKIE.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    private void writeRefreshTokenCookie(
            HttpServletRequest request,
            HttpServletResponse response,
            String refreshToken,
            Instant expiryAt
    ) {
        if (refreshToken == null || refreshToken.isBlank() || expiryAt == null) {
            return;
        }

        long maxAgeSeconds = Math.max(0, Duration.between(Instant.now(), expiryAt).toSeconds());

        ResponseCookie cookie = ResponseCookie
                .from(REFRESH_TOKEN_COOKIE, refreshToken)
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path(cookiePath(request))
                .maxAge(Duration.ofSeconds(maxAgeSeconds))
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearRefreshTokenCookie(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        ResponseCookie cookie = ResponseCookie
                .from(REFRESH_TOKEN_COOKIE, "")
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path(cookiePath(request))
                .maxAge(0)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String cookiePath(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        return (contextPath == null ? "" : contextPath) + AUTH_PATH;
    }
}
