
package com.fmtech.fmcommerce.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class AuthResponseTest {

    @Test
    void shouldCreateAuthResponseWithDefaultConstructor() {
        AuthResponse response = new AuthResponse();

        assertEquals(null, response.getAccessToken());
        assertEquals(null, response.getTokenType());
        assertEquals(0L, response.getExpiresIn());
    }

    @Test
    void shouldCreateAuthResponseWithParameterizedConstructor() {
        AuthResponse response = new AuthResponse("jwt-token", 900000L);

        assertEquals("jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(900000L, response.getExpiresIn());
    }

    @Test
    void shouldSetAndGetAccessToken() {
        AuthResponse response = new AuthResponse();

        response.setAccessToken("new-jwt-token");

        assertEquals("new-jwt-token", response.getAccessToken());
    }

    @Test
    void shouldSetAndGetTokenType() {
        AuthResponse response = new AuthResponse();

        response.setTokenType("Custom");

        assertEquals("Custom", response.getTokenType());
    }

    @Test
    void shouldSetAndGetExpiresIn() {
        AuthResponse response = new AuthResponse();

        response.setExpiresIn(3600L);

        assertEquals(3600L, response.getExpiresIn());
    }
}
