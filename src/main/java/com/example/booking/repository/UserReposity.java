package com.example.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.booking.entity.User;

import java.util.Optional;


public interface UserReposity extends JpaRepository<User, Long> {
	
	Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    // ✅ Cherche par email OU username en une seule requête
    @Query("""
        SELECT u FROM User u
        WHERE u.email = :identifier
        OR u.username = :identifier
    """)
    Optional<User> findByEmailOrUsername(@Param("identifier") String identifier);

    boolean existsByEmail(String email);

    // ✅ Vérifie si le username est déjà pris
    boolean existsByUsername(String username);

}
