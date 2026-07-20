package com.example.booking.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

import com.example.booking.dto.AuthDto;
import com.example.booking.entity.RefreshToken;
import com.example.booking.entity.User;
import com.example.booking.repository.UserReposity;
import com.example.booking.security.JwtService;
import com.example.booking.service.RefreshTokenService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Inscription et connexion")
@SecurityRequirements  // pas de JWT requis pour ces endpoints
public class AuthController {
	
	private final UserReposity userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Inscription",
            description = "Crée un nouveau compte utilisateur et retourne un token JWT",
            responses = {
                @ApiResponse(responseCode = "201", description = "Compte créé avec succès"),
                @ApiResponse(responseCode = "400", description = "Email déjà utilisé")
            }
        )
    public AuthDto.TokenResponse register(@RequestBody AuthDto.RegisterRequest request) {

        // ✅ Vérification confirmation mot de passe
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas");
        }

        // ✅ Vérification longueur mot de passe
        if (request.password().length() < 8) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 8 caractères");
        }

        // ✅ Vérification unicité email
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        // ✅ Vérification unicité username
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà pris");
        }

        // ✅ Vérification format username (lettres, chiffres, underscore uniquement)
        if (!request.username().matches("^[a-zA-Z0-9_]{3,20}$")) {
            throw new IllegalArgumentException(
                "Le nom d'utilisateur doit contenir entre 3 et 20 caractères (lettres, chiffres, _)"
            );
        }

        User user = User.builder()
            .username(request.username())
            .email(request.email())
            .password(passwordEncoder.encode(request.password()))  // on hash le mot de passe
            .firstName(request.firstName())
            .lastName(request.lastName())
            .role(User.Role.USER)  // par défaut USER, on met ADMIN en base directement
            .build();

        userRepository.save(user);

        return buildTokenResponse(user);
    }
    
    @PostMapping("/login")
    @Operation(
            summary = "Connexion",
            description = "Authentifie un utilisateur et retourne un token JWT",
            responses = {
                @ApiResponse(responseCode = "200", description = "Connexion réussie"),
                @ApiResponse(responseCode = "400", description = "Email ou mot de passe incorrect")
            }
        )
    public AuthDto.TokenResponse login(@RequestBody AuthDto.LoginRequest request) {

        // ✅ On cherche par email OU username
        User user = userRepository.findByEmailOrUsername(request.identifier())
            .orElseThrow(() -> new IllegalArgumentException("Identifiant ou mot de passe incorrect"));

        // ✅ Vérification mot de passe
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Identifiant ou mot de passe incorrect");
        }

        return buildTokenResponse(user);
    }


    @PostMapping("/refresh")
    @Operation(summary = "Rafraîchir l'access token")
    public AuthDto.TokenResponse refresh(@RequestBody AuthDto.RefreshRequest request) {
        RefreshToken refreshToken = refreshTokenService.validateRefreshToken(request.refreshToken());
        User user = refreshToken.getUser();
        String newAccessToken = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new AuthDto.TokenResponse(
            newAccessToken,
            request.refreshToken(),
            user.getEmail(),
            user.getUsername(),
            user.getRole().name()
        );
    }

    @PostMapping("/logout")
    @Operation(summary = "Déconnexion")
    public void logout(@RequestBody AuthDto.LogoutRequest request) {
        refreshTokenService.revokeRefreshToken(request.refreshToken());
    }
    
 // ─── Helper privé ────────────────────────────────────────────────

    private AuthDto.TokenResponse buildTokenResponse(User user) {
        String accessToken = jwtService.generateToken(user.getEmail(), user.getRole().name());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthDto.TokenResponse(
            accessToken,
            refreshToken.getToken(),
            user.getEmail(),
            user.getUsername(),
            user.getRole().name()
        );
    }

}
