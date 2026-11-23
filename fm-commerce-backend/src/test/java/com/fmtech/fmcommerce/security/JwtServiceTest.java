
package com.fmtech.fmcommerce.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import com.fmtech.fmcommerce.entity.Role;
import com.fmtech.fmcommerce.entity.User;

class JwtServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private Jwt jwt;

    private JwtService jwtService;

    private final long expiration = 900000L;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        jwtService = new JwtService(jwtEncoder, expiration);
    }

    @Test
    void shouldGenerateTokenWithCorrectClaims() {

        // Arrange
        User user = new User();
        user.setEmail("client@test.com");

        Role clientRole = new Role();
        clientRole.setName("ROLE_CLIENT");

        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");

        user.setRoles(Set.of(clientRole, adminRole));

        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);

        when(jwt.getTokenValue()).thenReturn("generated-jwt-token");

        // Act
        String result = jwtService.generateToken(user);

        // Capture les paramètres transmis au JwtEncoder
        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        verify(jwtEncoder).encode(captor.capture());

        JwtClaimsSet claims = captor.getValue().getClaims();

        // Assert
        assertEquals("generated-jwt-token", result);
        assertEquals("fm-commerce", claims.getClaims().get("iss"));
        assertEquals("client@test.com", claims.getSubject());

        List<String> roles = claims.getClaimAsStringList("roles");

        assertEquals(2, roles.size());
        assertTrue(roles.contains("ROLE_CLIENT"));
        assertTrue(roles.contains("ROLE_ADMIN"));

        assertTrue(claims.getIssuedAt() != null);
        assertTrue(claims.getExpiresAt() != null);

        assertEquals(
                expiration,
                Duration.between(
                        claims.getIssuedAt(),
                        claims.getExpiresAt()
                ).toMillis()
        );
    }
}
