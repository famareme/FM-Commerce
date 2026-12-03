package com.fmtech.fmcommerce.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import com.fmtech.fmcommerce.dto.UserResponse;
import com.fmtech.fmcommerce.service.UserService;

class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldGetMyProfileSuccessfully() {

        // Arrange
        UserResponse serviceResponse = new UserResponse(
                1L,
                "Fatou",
                "Seck",
                "client@test.com"
        );

        when(authentication.getName())
                .thenReturn("client@test.com");

        when(userService.getMyProfile("client@test.com"))
                .thenReturn(serviceResponse);

        // Act
        ResponseEntity<UserResponse> response =
                userController.getMyProfile(authentication);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Fatou", response.getBody().getFirstName());
        assertEquals("Seck", response.getBody().getLastName());
        assertEquals("client@test.com", response.getBody().getEmail());

        verify(authentication).getName();
        verify(userService).getMyProfile("client@test.com");
    }
}