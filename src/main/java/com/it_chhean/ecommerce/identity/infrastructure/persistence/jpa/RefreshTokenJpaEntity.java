package com.it_chhean.ecommerce.identity.infrastructure.persistence.jpa;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name = "refresh_token")
@Getter
@Setter
public class RefreshTokenJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "access_token")
    private String accessToken;

    @Column(name = "expiryAt")
    private Instant expiryAt;

    @Column(name = "revoked")
    private boolean revoked = false;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    private UserJpaEntity user;

    public RefreshTokenJpaEntity() {}

    public com.it_chhean.ecommerce.identity.domain.model.RefreshToken toDomain() {
        return com.it_chhean.ecommerce.identity.domain.model.RefreshToken.reconstitute(
                this.id,
                this.accessToken,
                this.expiryAt,
                this.user
        );
    }

}