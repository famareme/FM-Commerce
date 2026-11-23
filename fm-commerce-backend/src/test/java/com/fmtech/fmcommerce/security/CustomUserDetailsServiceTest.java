
package com.fmtech.fmcommerce.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.fmtech.fmcommerce.entity.Role;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.repository.UserRepository;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    private CustomUserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userDetailsService = new CustomUserDetailsService(userRepository);
    }

    @Test
    void shouldLoadEnabledUserWithRoles() {

        // Arrange
        User user = new User();
        user.setEmail("client@test.com");
        user.setPassword("encodedPassword");
        user.setEnabled(true);

        Role clientRole = new Role();
        clientRole.setName("ROLE_CLIENT");

        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");

        user.setRoles(Set.of(clientRole, adminRole));

        when(userRepository.findByEmail("client@test.com"))
                .thenReturn(Optional.of(user));

        // Act
        UserDetails result =
                userDetailsService.loadUserByUsername("client@test.com");

        // Assert
        assertEquals("client@test.com", result.getUsername());
        assertEquals("encodedPassword", result.getPassword());
        assertTrue(result.isEnabled());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT")));
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertEquals(2, result.getAuthorities().size());

        verify(userRepository).findByEmail("client@test.com");
    }

    @Test
    void shouldLoadDisabledUser() {

        // Arrange
        User user = new User();
        user.setEmail("disabled@test.com");
        user.setPassword("encodedPassword");
        user.setEnabled(false);
        user.setRoles(Set.of());

        when(userRepository.findByEmail("disabled@test.com"))
                .thenReturn(Optional.of(user));

        // Act
        UserDetails result =
                userDetailsService.loadUserByUsername("disabled@test.com");

        // Assert
        assertFalse(result.isEnabled());
        assertEquals("disabled@test.com", result.getUsername());

        verify(userRepository).findByEmail("disabled@test.com");
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        // Arrange
        when(userRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("unknown@test.com")
        );

        assertEquals(
                "Utilisateur introuvable : unknown@test.com",
                exception.getMessage()
        );

        verify(userRepository).findByEmail("unknown@test.com");
    }
}
