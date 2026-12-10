package com.fmtech.fmcommerce.config;

import java.time.LocalDateTime;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import java.util.List;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            Converter<Jwt, AbstractAuthenticationToken>
                    jwtAuthenticationConverter) throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .csrf(AbstractHttpConfigurer::disable)

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .authorizeHttpRequests(auth -> auth

                // Authentification publique
                .requestMatchers("/api/auth/**").permitAll()

                // Documentation Swagger
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                // Health check
                // Health check public pour Render et les contrôles de disponibilité
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/health/**"
                ).permitAll()

                // Lecture publique du catalogue
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/products",
                    "/api/products/**"
                ).permitAll()

                // Gestion des produits réservée aux administrateurs
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                // Consultation de toutes les commandes réservée aux administrateurs
                .requestMatchers(HttpMethod.GET, "/api/orders/admin").hasRole("ADMIN")

                // Modification du statut des commandes réservée aux administrateurs
                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/orders/admin/*/status"
                ).hasRole("ADMIN")

                // Création des commandes réservée aux clients
                .requestMatchers(HttpMethod.POST, "/api/orders").hasRole("CLIENT")

                // Annulation des commandes réservée aux clients
                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/orders/*/cancel"
                ).hasRole("CLIENT")

                // Webhook Stripe : accès public, signature vérifiée dans le contrôleur
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/payments/webhook"
                ).permitAll()

                // Création d'une session Stripe réservée aux clients
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/payments/checkout"
                ).hasRole("CLIENT")

                // Consultation du statut d'une commande réservée aux clients
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/payments/orders/*/status"
                ).hasRole("CLIENT")

                // Toutes les autres routes nécessitent une authentification
                .anyRequest().authenticated()
            )

            .exceptionHandling(exceptions -> exceptions

    // HTTP 401 : utilisateur non authentifié
    .authenticationEntryPoint((request, response, ex) -> {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
            "{\"status\":401,"
            + "\"error\":\"Unauthorized\","
            + "\"message\":\"Authentification requise ou jeton JWT invalide.\","
            + "\"timestamp\":\"" + LocalDateTime.now() + "\"}"
        );
    })

    // HTTP 403 : utilisateur authentifié, mais accès interdit
    .accessDeniedHandler((request, response, ex) -> {

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
            "{\"status\":403,"
            + "\"error\":\"Forbidden\","
            + "\"message\":\"Vous n'avez pas les autorisations nécessaires.\","
            + "\"timestamp\":\"" + LocalDateTime.now() + "\"}"
        );
    })
)

            // Activation de la validation JWT
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(
                        jwtAuthenticationConverter
                    )
                )
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of(
                "http://localhost:4200",
                "https://fm-commerce-front-end.vercel.app"
            )
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type", "Accept")
        );

        configuration.setExposedHeaders(
            List.of("Authorization")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
