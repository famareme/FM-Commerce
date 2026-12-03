package com.fmtech.fmcommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.fmtech.fmcommerce.dto.AuthResponse;
import com.fmtech.fmcommerce.dto.LoginRequest;
import com.fmtech.fmcommerce.dto.RegisterRequest;
import com.fmtech.fmcommerce.dto.ForgotPasswordRequest;
import com.fmtech.fmcommerce.dto.ResetPasswordRequest;
import com.fmtech.fmcommerce.service.AuthService;
import com.fmtech.fmcommerce.service.PasswordResetService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    public AuthController(
            AuthService authService,
            PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordResetService.requestPasswordReset(request.getEmail());

        return ResponseEntity.accepted().body(
                "Si un compte correspond à cette adresse courriel, "
                + "un lien de réinitialisation lui sera envoyé.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(
                request.getToken(),
                request.getNewPassword());

        return ResponseEntity.ok(
                "Votre mot de passe a été réinitialisé avec succès.");
    }
}
