package com.example.booking.service;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.booking.entity.RefreshToken;
import com.example.booking.entity.User;
import com.example.booking.repository.RefreshTokenRepository;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
	
	private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    // Crée un nouveau refresh token pour un user
    @Transactional
    public RefreshToken createRefreshToken(User user) {
        // On révoque les anciens tokens du user avant d'en créer un nouveau
        // → un seul refresh token actif par user à la fois
        refreshTokenRepository.revokeAllUserTokens(user);

        RefreshToken refreshToken = RefreshToken.builder()
            .token(UUID.randomUUID().toString())  // token aléatoire unique
            .user(user)
            .expiresAt(Instant.now().plusMillis(refreshExpirationMs))
            .revoked(false)
            .build();

        return refreshTokenRepository.save(refreshToken);
    }

    // Valide et retourne le refresh token
    public RefreshToken validateRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
            .orElseThrow(() -> new IllegalArgumentException("Refresh token invalide"));

        if (!refreshToken.isValid()) {
            throw new IllegalArgumentException(
                refreshToken.isExpired()
                    ? "Refresh token expiré, veuillez vous reconnecter"
                    : "Refresh token révoqué"
            );
        }

        return refreshToken;
    }

    // Révoque un token (logout)
    @Transactional
    public void revokeRefreshToken(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

}
