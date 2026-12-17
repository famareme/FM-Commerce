package com.fmtech.fmcommerce.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fmtech.fmcommerce.dto.UserResponse;
import com.fmtech.fmcommerce.dto.request.UserUpdateRequest;
import com.fmtech.fmcommerce.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

class UserControllerTest {

  @Mock private UserService userService;

  @Mock private Authentication authentication;

  @InjectMocks private UserController userController;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldGetMyProfileSuccessfully() {

    // Arrange
    UserResponse serviceResponse =
        new UserResponse(
            1L,
            "Fatou",
            "Seck",
            "client@test.com",
            "5145551234",
            "123 rue Principale",
            "Montréal",
            "Québec",
            "H2X 1Y4");

    when(authentication.getName()).thenReturn("client@test.com");

    when(userService.getMyProfile("client@test.com")).thenReturn(serviceResponse);

    // Act
    ResponseEntity<UserResponse> response = userController.getMyProfile(authentication);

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

  @Test
  void shouldUpdateMyProfileSuccessfully() {

    String userEmail = "client@test.com";

    UserUpdateRequest request = new UserUpdateRequest();
    request.setFirstName("Fatou");
    request.setLastName("Seck");
    request.setPhone("5145551234");
    request.setAddress("123 rue Principale");
    request.setCity("Montréal");
    request.setProvince("Québec");
    request.setPostalCode("H2X 1Y4");

    UserResponse serviceResponse =
        new UserResponse(
            1L,
            "Fatou",
            "Seck",
            userEmail,
            "5145551234",
            "123 rue Principale",
            "Montréal",
            "Québec",
            "H2X 1Y4");

    when(authentication.getName()).thenReturn(userEmail);
    when(userService.updateMyProfile(userEmail, request)).thenReturn(serviceResponse);

    ResponseEntity<UserResponse> response = userController.updateMyProfile(authentication, request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(1L, response.getBody().getId());
    assertEquals("Fatou", response.getBody().getFirstName());
    assertEquals("Seck", response.getBody().getLastName());
    assertEquals(userEmail, response.getBody().getEmail());

    verify(authentication).getName();
    verify(userService).updateMyProfile(userEmail, request);
  }
}
