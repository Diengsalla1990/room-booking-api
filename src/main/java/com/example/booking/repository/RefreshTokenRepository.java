package com.example.booking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.example.booking.entity.RefreshToken;
import com.example.booking.entity.User;
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long>{

	 Optional<RefreshToken> findByToken(String token);

	    // Révoque tous les tokens d'un user (utile au logout ou si compte compromis)
	    @Modifying
	    @Query("UPDATE RefreshToken r SET r.revoked = true WHERE r.user = :user")
	    void revokeAllUserTokens(User user);
}
