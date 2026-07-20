package com.example.booking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RefreshToken {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Le token lui-même (une chaîne aléatoire unique)
    @Column(nullable = false, unique = true)
    private String token;

    // À qui appartient ce token
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Date d'expiration
    @Column(nullable = false)
    private Instant expiresAt;

    // A-t-il été révoqué manuellement ? (ex: logout)
    @Column(nullable = false)
    private boolean revoked = false;

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isValid() {
        return !revoked && !isExpired();
    }

}
