package com.it_chhean.ecommerce.identity.infrastructure.persistence.jpa;


import com.it_chhean.ecommerce.identity.domain.model.RefreshToken;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "refresh_tokens", indexes = {
        @Index(name = "idx_refresh_token_user_id", columnList = "user_id")
})
@Getter
@Setter
public class RefreshTokenJpaEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expiry_at", nullable = false)
    private Instant expiryAt;

    @Column(name = "revoked", nullable = false)
    private boolean revoked;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserJpaEntity user;

    protected RefreshTokenJpaEntity() {}

    public RefreshToken toDomain() {
        return RefreshToken.reconstitute(
                this.id,
                this.user.getId(),
                this.tokenHash,
                this.createdAt,
                this.expiryAt,
                this.revoked
        );
    }

    public static RefreshTokenJpaEntity fromDomain(RefreshToken token, UserJpaEntity userRef) {
        RefreshTokenJpaEntity e = new RefreshTokenJpaEntity();
        e.id = token.getId();
        e.tokenHash = token.getTokenHash();
        e.expiryAt = token.getExpiryAt();
        e.revoked = token.isRevoked();
        e.createdAt = token.getCreatedAt();
        e.user = userRef;
        return e;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RefreshTokenJpaEntity other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
