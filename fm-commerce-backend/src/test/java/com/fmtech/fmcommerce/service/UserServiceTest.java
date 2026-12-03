package com.fmtech.fmcommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.fmtech.fmcommerce.dto.UserResponse;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.exception.OrderException;
import com.fmtech.fmcommerce.repository.UserRepository;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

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

        when(userRepository.findByEmail("client@test.com"))
                .thenReturn(Optional.of(user));

        // Act
        UserResponse response =
                userService.getMyProfile("client@test.com");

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
        when(userRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                OrderException.class,
                () -> userService.getMyProfile("unknown@test.com")
        );

        verify(userRepository).findByEmail("unknown@test.com");
    }
}