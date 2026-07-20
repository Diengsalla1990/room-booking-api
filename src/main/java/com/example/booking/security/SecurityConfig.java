package com.example.booking.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity        // active @PreAuthorize sur les méthodes
@RequiredArgsConstructor

public class SecurityConfig {
	
	 private final JwtAuthFilter jwtAuthFilter;

	    @Bean
	    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	        return http
	            .csrf(csrf -> csrf.disable())          // désactivé car on utilise JWT (stateless)
	            .sessionManagement(session ->
	                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS) // pas de session HTTP
	            )
	            .authorizeHttpRequests(auth -> auth
	                // Routes publiques
	                .requestMatchers("/api/auth/**").permitAll()
	                .requestMatchers(
	                        "/swagger-ui/**",
	                        "/swagger-ui.html",
	                        "/v3/api-docs/**"
	                    ).permitAll()
	                // Seul un ADMIN peut créer/supprimer des salles
	                .requestMatchers(HttpMethod.POST, "/api/rooms/**").hasRole("ADMIN")
	                .requestMatchers(HttpMethod.DELETE, "/api/rooms/**").hasRole("ADMIN")
	                // Tout le reste nécessite d'être authentifié
	                .anyRequest().authenticated()
	            )
	            // Notre filtre JWT passe avant le filtre d'auth classique Spring
	            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
	            .build();
	    }

	    @Bean
	    public PasswordEncoder passwordEncoder() {
	        return new BCryptPasswordEncoder();   // standard industrie pour hasher les mots de passe
	    }

	    @Bean
	    public AuthenticationManager authenticationManager(
	        AuthenticationConfiguration config
	    ) throws Exception {
	        return config.getAuthenticationManager();
	    }

}
