package com.fmtech.fmcommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fmtech.fmcommerce.dto.UserResponse;
import com.fmtech.fmcommerce.dto.request.UserUpdateRequest;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.exception.OrderException;
import com.fmtech.fmcommerce.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class UserServiceTest {

  @Mock private UserRepository userRepository;

  @InjectMocks private UserService userService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldGetMyProfileSuccessfully() {

    // Arrange
    User user = new User();
    user.setId(1L);
    user.setFirstName("Fatou");
    user.setLastName("Seck");
    user.setEmail("client@test.com");

    when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));

    // Act
    UserResponse response = userService.getMyProfile("client@test.com");

    // Assert
    assertEquals(1L, response.getId());
    assertEquals("Fatou", response.getFirstName());
    assertEquals("Seck", response.getLastName());
    assertEquals("client@test.com", response.getEmail());

    verify(userRepository).findByEmail("client@test.com");
  }

  @Test
  void shouldThrowExceptionWhenUserDoesNotExist() {

    // Arrange
    when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(OrderException.class, () -> userService.getMyProfile("unknown@test.com"));

    verify(userRepository).findByEmail("unknown@test.com");
  }

  @Test
  void shouldUpdateMyProfileSuccessfully() {

    // Arrange
    User user = new User();
    user.setId(1L);
    user.setFirstName("Fatou");
    user.setLastName("Seck");
    user.setEmail("client@test.com");

    UserUpdateRequest request = new UserUpdateRequest();
    request.setFirstName("  Marie  ");
    request.setLastName("  Dupont  ");
    request.setPhone("5141234567");
    request.setAddress("  123 Rue Principale  ");
    request.setCity("  Montréal  ");
    request.setProvince("  QC  ");
    request.setPostalCode("  h2x1y4  ");

    when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));
    when(userRepository.save(user)).thenReturn(user);

    // Act
    UserResponse response = userService.updateMyProfile("client@test.com", request);

    // Assert
    assertEquals(1L, response.getId());
    assertEquals("Marie", response.getFirstName());
    assertEquals("Dupont", response.getLastName());
    assertEquals("client@test.com", response.getEmail());
    assertEquals("5141234567", response.getPhone());
    assertEquals("123 Rue Principale", response.getAddress());
    assertEquals("Montréal", response.getCity());
    assertEquals("QC", response.getProvince());
    assertEquals("H2X1Y4", response.getPostalCode());

    verify(userRepository).findByEmail("client@test.com");
    verify(userRepository).save(user);
  }

  @Test
  void shouldThrowExceptionWhenUpdatingProfileOfNonExistingUser() {

    // Arrange
    UserUpdateRequest request = new UserUpdateRequest();

    when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
        OrderException.class, () -> userService.updateMyProfile("unknown@test.com", request));

    verify(userRepository).findByEmail("unknown@test.com");
  }
}
