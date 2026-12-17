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

  @Test
  void shouldSetAndGetContactInformation() {

    // Arrange
    UserResponse response = new UserResponse();

    // Act
    response.setPhone("5145551234");
    response.setAddress("123 rue Principale");
    response.setCity("Montréal");
    response.setProvince("Québec");
    response.setPostalCode("H2X 1Y4");

    // Assert
    assertEquals("5145551234", response.getPhone());
    assertEquals("123 rue Principale", response.getAddress());
    assertEquals("Montréal", response.getCity());
    assertEquals("Québec", response.getProvince());
    assertEquals("H2X 1Y4", response.getPostalCode());
  }
}
