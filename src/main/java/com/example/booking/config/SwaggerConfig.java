package com.example.booking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

	@Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Room Booking API")
                .description("API de gestion de réservation de salles de réunion")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Ibra DIENG")
                    .email("diengdev66@gmail.com")
                )
            )
            // On déclare le schéma de sécurité JWT
            .components(new Components()
                .addSecuritySchemes("bearerAuth", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Colle ton token JWT ici (sans 'Bearer ')")
                )
            )
            // On applique la sécurité JWT à tous les endpoints par défaut
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
