package com.fmtech.fmcommerce.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class UserResponseTest {

    @Test
    void shouldCreateEmptyUserResponse() {

        // Act
        UserResponse response = new UserResponse();

        // Assert
        assertNull(response.getId());
        assertNull(response.getFirstName());
        assertNull(response.getLastName());
        assertNull(response.getEmail());
    }

    @Test
    void shouldSetAndGetAllFields() {

        // Arrange
        UserResponse response = new UserResponse();

        // Act
        response.setId(1L);
        response.setFirstName("Fatou");
        response.setLastName("Seck");
        response.setEmail("client@test.com");

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("Fatou", response.getFirstName());
        assertEquals("Seck", response.getLastName());
        assertEquals("client@test.com", response.getEmail());
    }
}