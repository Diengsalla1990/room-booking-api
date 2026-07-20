package com.example.booking.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.booking.repository.UserReposity;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor

public class JwtAuthFilter extends OncePerRequestFilter {
	
	 private final JwtService jwtService;
	 private final UserReposity userRepository;
	 
	 @Override
	    protected void doFilterInternal(
	        HttpServletRequest request,
	        HttpServletResponse response,
	        FilterChain filterChain
	    ) throws ServletException, IOException {

	        // 1. Lire le header Authorization
	        String authHeader = request.getHeader("Authorization");

	        // 2. Si pas de token → on laisse passer (Spring Security bloquera si la route est protégée)
	        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
	            filterChain.doFilter(request, response);
	            return;
	        }

	        // 3. Extraire le token (enlever "Bearer ")
	        String token = authHeader.substring(7);

	        // 4. Valider le token
	        if (!jwtService.isTokenValid(token)) {
	            filterChain.doFilter(request, response);
	            return;
	        }

	        // 5. Extraire l'email et charger l'utilisateur
	        String email = jwtService.extractEmail(token);

	        userRepository.findByEmail(email).ifPresent(user -> {
	            // 6. Créer l'objet d'authentification Spring Security
	            var auth = new UsernamePasswordAuthenticationToken(
	                user.getEmail(),
	                null,
	                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
	            );
	            // 7. Dire à Spring Security que cet utilisateur est authentifié
	            SecurityContextHolder.getContext().setAuthentication(auth);
	        });

	        filterChain.doFilter(request, response);
	    }

}
