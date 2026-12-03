package com.fmtech.fmcommerce.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fmtech.fmcommerce.dto.UserResponse;
import com.fmtech.fmcommerce.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/users")
@Tag(
    name = "Users",
    description = "API for managing customer profiles in FM-Commerce"
)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
        summary = "Get customer profile",
        description = "Retrieves the profile of the authenticated customer."
    )
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(
            Authentication authentication) {

        String userEmail = authentication.getName();

        UserResponse response = userService.getMyProfile(userEmail);

        return ResponseEntity.ok(response);
    }
}