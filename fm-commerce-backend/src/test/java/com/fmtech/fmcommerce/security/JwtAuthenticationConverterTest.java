
package com.fmtech.fmcommerce.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.core.convert.converter.Converter;

class JwtAuthenticationConverterTest {

    private Converter<Jwt, org.springframework.security.core.Authentication>
            converter;

    private JwtAuthenticationConverter configuration;

    @BeforeEach
    void setUp() {
        configuration = new JwtAuthenticationConverter();

        converter = jwt -> configuration
                .jwtAuthenticationTokenConverter()
                .convert(jwt);
    }

    @Test
    void shouldConvertJwtRolesToAuthorities() {

        // Arrange
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .subject("client@test.com")
                .claim("roles", List.of("ROLE_CLIENT", "ROLE_ADMIN"))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();

        // Act
        JwtAuthenticationToken result =
                (JwtAuthenticationToken) converter.convert(jwt);

        // Assert
        assertEquals("client@test.com", result.getName());
        assertEquals(2, result.getAuthorities().size());

        List<String> authorities = result.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        assertTrue(authorities.contains("ROLE_CLIENT"));
        assertTrue(authorities.contains("ROLE_ADMIN"));
    }

    @Test
    void shouldThrowExceptionWhenRolesClaimIsMissing() {

        // Arrange
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .subject("client@test.com")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();

        // Act & Assert
        assertThrows(
                NullPointerException.class,
                () -> converter.convert(jwt)
        );
    }
}
