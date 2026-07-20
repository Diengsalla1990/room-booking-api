package com.example.booking.dto;

public class AuthDto {
	

		// ✅ Inscription avec username + confirmation de mot de passe
    public record RegisterRequest(
    @jakarta.validation.constraints.NotBlank(message = "Le username est obligatoire")
    @jakarta.validation.constraints.Pattern(
        regexp = "^[a-zA-Z0-9_]{3,20}$",
        message = "Le username doit contenir entre 3 et 20 caractères (lettres, chiffres, _)"
    )
    String username,

    @jakarta.validation.constraints.NotBlank(message = "L'email est obligatoire")
    @jakarta.validation.constraints.Email(message = "Format email invalide")
    String email,

    @jakarta.validation.constraints.NotBlank(message = "Le mot de passe est obligatoire")
    @jakarta.validation.constraints.Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    String password,

    @jakarta.validation.constraints.NotBlank(message = "La confirmation est obligatoire")
    String confirmPassword,

    String firstName,
    String lastName
) {}

    // ✅ Login par email OU username
    public record LoginRequest(
        String identifier,    // ← email ou username (on appelle ça "identifier")
        String password
    ) {}
	

	    public record TokenResponse(
	    	String accessToken,
		    String refreshToken,
		    String username,
	        String email,
	        String role
	    ) {}

	    // ✅ Nouveau DTO pour le rafraîchissement
	    public record RefreshRequest(
	        String refreshToken
	    ) {}

	    // ✅ Nouveau DTO pour le logout
	    public record LogoutRequest(
	        String refreshToken
	    ) {}

}
