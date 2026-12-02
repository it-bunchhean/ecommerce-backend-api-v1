package com.it_chhean.ecommerce.identity.domain.model;

import com.it_chhean.ecommerce.identity.infrastructure.persistence.jpa.UserJpaEntity;

import java.time.Instant;
import java.util.Objects;


public class RefreshToken {

    private Long id;
    private String accessToken;
    private Instant expiryAt;
    private boolean revoked = false;
    private User user;

    public RefreshToken() {}

    public RefreshToken(
            Long id,
            String accessToken,
            Instant expiryAt,
            User user
    ) {
        this.id = id;
        this.accessToken = accessToken;
        this.expiryAt = expiryAt;
        this.user = user;
    }

    public Long getId() {
        return this.id;
    }

    public String getAccessToken() {
        return this.accessToken;
    }

    public Instant getExpiryAt() {
        return expiryAt;
    }

    public User getUser() {
        return this.user;
    }

    public void setId(Long id) {
        this.id=id;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public void setExpiryAt(Instant expiryAt) {
        this.expiryAt = expiryAt;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public static RefreshToken reconstitute(Long id, String accessToken, Instant expiryAt, UserJpaEntity user) {
        Objects.requireNonNull(id, "Refresh ID connot be null during reconsitute");
        return new RefreshToken(id, accessToken, expiryAt, user);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof RefreshToken refreshToken)) {
            return false;
        }

        return id != null && id.equals(refreshToken.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
