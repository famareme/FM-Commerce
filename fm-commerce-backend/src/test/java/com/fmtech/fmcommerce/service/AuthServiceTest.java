
package com.fmtech.fmcommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fmtech.fmcommerce.dto.AuthResponse;
import com.fmtech.fmcommerce.dto.LoginRequest;
import com.fmtech.fmcommerce.dto.RegisterRequest;
import com.fmtech.fmcommerce.entity.Role;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.repository.RoleRepository;
import com.fmtech.fmcommerce.repository.UserRepository;
import com.fmtech.fmcommerce.security.JwtService;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    private final long jwtExpiration = 900000L;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        authService = new AuthService(
                userRepository,
                roleRepository,
                passwordEncoder,
                authenticationManager,
                jwtService,
                jwtExpiration
        );
    }

    @Test
    void shouldRegisterUserSuccessfully() {

        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setFirstName("Fatou");
        request.setLastName("Seck");
        request.setEmail("client@test.com");
        request.setPassword("Password123");

        Role clientRole = new Role();
        clientRole.setName("ROLE_CLIENT");

        when(userRepository.existsByEmail("client@test.com"))
                .thenReturn(false);

        when(roleRepository.findByName("ROLE_CLIENT"))
                .thenReturn(Optional.of(clientRole));

        when(passwordEncoder.encode("Password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(jwtService.generateToken(any(User.class)))
                .thenReturn("generated-jwt-token");

        // Act
        AuthResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals("generated-jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(jwtExpiration, response.getExpiresIn());

        verify(userRepository).existsByEmail("client@test.com");
        verify(roleRepository).findByName("ROLE_CLIENT");
        verify(passwordEncoder).encode("Password123");
        verify(userRepository).save(any(User.class));
        verify(jwtService).generateToken(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setEmail("existing@test.com");

        when(userRepository.existsByEmail("existing@test.com"))
                .thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        assertEquals(
                "Cette adresse courriel est déjà utilisée.",
                exception.getMessage()
        );

        verify(roleRepository, never()).findByName(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenClientRoleDoesNotExist() {

        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setEmail("client@test.com");

        when(userRepository.existsByEmail("client@test.com"))
                .thenReturn(false);

        when(roleRepository.findByName("ROLE_CLIENT"))
                .thenReturn(Optional.empty());

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> authService.register(request)
        );

        assertEquals(
                "Le rôle ROLE_CLIENT n'existe pas.",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void shouldLoginSuccessfully() {

        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("client@test.com");
        request.setPassword("Password123");

        User user = new User();
        user.setEmail("client@test.com");
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail("client@test.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(user))
                .thenReturn("generated-jwt-token");

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals("generated-jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(jwtExpiration, response.getExpiresIn());

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );

        verify(userRepository).findByEmail("client@test.com");
        verify(jwtService).generateToken(user);
    }

    @Test
    void shouldThrowExceptionWhenAuthenticatedUserDoesNotExist() {

        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@test.com");
        request.setPassword("Password123");

        when(userRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> authService.login(request)
        );

        assertEquals(
                "Utilisateur authentifié introuvable.",
                exception.getMessage()
        );

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );

        verify(jwtService, never()).generateToken(any(User.class));
    }
}
