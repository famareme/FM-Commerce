
package com.fmtech.fmcommerce.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fmtech.fmcommerce.entity.Role;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.repository.RoleRepository;
import com.fmtech.fmcommerce.repository.UserRepository;

class LocalAdminInitializerTest {

    private static final String ADMIN_EMAIL = "famareme_seck@yahoo.fr";

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;
    private LocalAdminInitializer initializer;

    private Role clientRole;
    private Role adminRole;

    @BeforeEach
    void setUp() {
        userRepository = org.mockito.Mockito.mock(UserRepository.class);
        roleRepository = org.mockito.Mockito.mock(RoleRepository.class);
        passwordEncoder = org.mockito.Mockito.mock(PasswordEncoder.class);

        initializer = new LocalAdminInitializer(
                userRepository,
                roleRepository,
                passwordEncoder
        );

        clientRole = new Role("ROLE_CLIENT");
        adminRole = new Role("ROLE_ADMIN");

        when(roleRepository.findByName("ROLE_CLIENT"))
                .thenReturn(Optional.of(clientRole));

        when(roleRepository.findByName("ROLE_ADMIN"))
                .thenReturn(Optional.of(adminRole));
    }

    @Test
    void shouldThrowExceptionWhenClientRoleDoesNotExist() {
        when(roleRepository.findByName("ROLE_CLIENT"))
                .thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> initializer.run()
        );

        assertEquals("ROLE_CLIENT introuvable.", exception.getMessage());

        verify(roleRepository).findByName("ROLE_CLIENT");
        verify(roleRepository, never()).findByName("ROLE_ADMIN");
        verify(userRepository, never()).findByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenAdminRoleDoesNotExist() {
        when(roleRepository.findByName("ROLE_ADMIN"))
                .thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> initializer.run()
        );

        assertEquals("ROLE_ADMIN introuvable.", exception.getMessage());

        verify(roleRepository).findByName("ROLE_CLIENT");
        verify(roleRepository).findByName("ROLE_ADMIN");
        verify(userRepository, never()).findByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldUpdateExistingAdminWithoutReplacingExistingRoles() {
        User existingUser = new User();
        existingUser.setFirstName("Fatou");
        existingUser.setLastName("Seck");
        existingUser.setEmail(ADMIN_EMAIL);
        existingUser.setPassword("existing-password");
        existingUser.setEnabled(false);

        Role existingRole = new Role("ROLE_OTHER");
        existingUser.setRoles(new HashSet<>(Set.of(existingRole)));

        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.of(existingUser));

        initializer.run();

        assertTrue(existingUser.isEnabled());
        assertEquals(3, existingUser.getRoles().size());
        assertTrue(existingUser.getRoles().contains(existingRole));
        assertTrue(existingUser.getRoles().contains(clientRole));
        assertTrue(existingUser.getRoles().contains(adminRole));

        verify(userRepository).save(existingUser);
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void shouldCreateAdminUserSuccessfully() {
        ReflectionTestUtils.setField(
                initializer,
                "adminPassword",
                "test-password"
        );

        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("test-password"))
                .thenReturn("encoded-password");

        initializer.run();

        org.mockito.ArgumentCaptor<User> captor =
                org.mockito.ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertNotNull(savedUser);
        assertEquals("Fatou", savedUser.getFirstName());
        assertEquals("Seck", savedUser.getLastName());
        assertEquals(ADMIN_EMAIL, savedUser.getEmail());
        assertEquals("encoded-password", savedUser.getPassword());
        assertTrue(savedUser.isEnabled());

        assertEquals(2, savedUser.getRoles().size());
        assertTrue(savedUser.getRoles().contains(clientRole));
        assertTrue(savedUser.getRoles().contains(adminRole));

        verify(passwordEncoder).encode("test-password");
    }

    @Test
    void shouldThrowExceptionWhenAdminPasswordIsNull() {
        ReflectionTestUtils.setField(initializer, "adminPassword", null);

        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> initializer.run()
        );

        assertEquals(
                "La variable LOCAL_ADMIN_PASSWORD doit être définie.",
                exception.getMessage()
        );

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenAdminPasswordIsBlank() {
        ReflectionTestUtils.setField(initializer, "adminPassword", "   ");

        when(userRepository.findByEmail(ADMIN_EMAIL))
                .thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> initializer.run()
        );

        assertEquals(
                "La variable LOCAL_ADMIN_PASSWORD doit être définie.",
                exception.getMessage()
        );

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }
}
