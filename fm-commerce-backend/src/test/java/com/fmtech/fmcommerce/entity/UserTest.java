
package com.fmtech.fmcommerce.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void shouldCreateUserWithDefaultConstructor() {

        User user = new User();

        assertNull(user.getId());
        assertNull(user.getFirstName());
        assertNull(user.getLastName());
        assertNull(user.getEmail());
        assertNull(user.getPassword());
        assertTrue(user.isEnabled());
        assertNotNull(user.getRoles());
        assertTrue(user.getRoles().isEmpty());
    }

    @Test
    void shouldSetAndGetId() {

        User user = new User();

        user.setId(1L);

        assertEquals(1L, user.getId());
    }

    @Test
    void shouldSetAndGetFirstName() {

        User user = new User();

        user.setFirstName("Fatou");

        assertEquals("Fatou", user.getFirstName());
    }

    @Test
    void shouldSetAndGetLastName() {

        User user = new User();

        user.setLastName("Seck");

        assertEquals("Seck", user.getLastName());
    }

    @Test
    void shouldSetAndGetEmail() {

        User user = new User();

        user.setEmail("test@example.com");

        assertEquals("test@example.com", user.getEmail());
    }

    @Test
    void shouldSetAndGetPassword() {

        User user = new User();

        user.setPassword("encoded-password");

        assertEquals("encoded-password", user.getPassword());
    }

    @Test
    void shouldSetAndGetEnabled() {

        User user = new User();

        user.setEnabled(false);

        assertFalse(user.isEnabled());

        user.setEnabled(true);

        assertTrue(user.isEnabled());
    }

    @Test
    void shouldSetAndGetRoles() {

        User user = new User();

        Role clientRole = new Role("ROLE_CLIENT");
        Role adminRole = new Role("ROLE_ADMIN");

        Set<Role> roles = new HashSet<>();
        roles.add(clientRole);
        roles.add(adminRole);

        user.setRoles(roles);

        assertEquals(2, user.getRoles().size());
        assertTrue(user.getRoles().contains(clientRole));
        assertTrue(user.getRoles().contains(adminRole));
    }

    @Test
    void shouldAllowEmptyRolesByDefault() {

        User user = new User();

        assertNotNull(user.getRoles());
        assertTrue(user.getRoles().isEmpty());
    }
}
