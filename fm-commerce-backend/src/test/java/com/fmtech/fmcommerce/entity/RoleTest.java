package com.fmtech.fmcommerce.entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RoleTest {

    @Test
    void shouldCreateRoleWithDefaultConstructor() {

        Role role = new Role();

        assertNull(role.getId());
        assertNull(role.getName());
    }

    @Test
    void shouldCreateRoleWithNameConstructor() {

        Role role = new Role("ROLE_ADMIN");

        assertEquals("ROLE_ADMIN", role.getName());
        assertNull(role.getId());
    }

    @Test
    void shouldSetAndGetId() {

        Role role = new Role();

        role.setId(1L);

        assertEquals(1L, role.getId());
    }

    @Test
    void shouldSetAndGetName() {

        Role role = new Role();

        role.setName("ROLE_CLIENT");

        assertEquals("ROLE_CLIENT", role.getName());
    }
}
