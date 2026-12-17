package com.fmtech.fmcommerce.controller;

import com.fmtech.fmcommerce.dto.UserResponse;
import com.fmtech.fmcommerce.dto.request.UserUpdateRequest;
import com.fmtech.fmcommerce.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "API for managing customer profiles in FM-Commerce")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @Operation(
      summary = "Get customer profile",
      description = "Retrieves the profile of the authenticated customer.")
  @GetMapping("/me")
  public ResponseEntity<UserResponse> getMyProfile(Authentication authentication) {

    String userEmail = authentication.getName();

    UserResponse response = userService.getMyProfile(userEmail);

    return ResponseEntity.ok(response);
  }

  @Operation(
      summary = "Update customer profile",
      description = "Updates the profile of the authenticated customer.")
  @PutMapping("/me")
  public ResponseEntity<UserResponse> updateMyProfile(
      Authentication authentication, @Valid @RequestBody UserUpdateRequest request) {

    String userEmail = authentication.getName();

    UserResponse response = userService.updateMyProfile(userEmail, request);

    return ResponseEntity.ok(response);
  }
}
