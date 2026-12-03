
package com.fmtech.fmcommerce.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fmtech.fmcommerce.dto.AuthResponse;
import com.fmtech.fmcommerce.dto.LoginRequest;
import com.fmtech.fmcommerce.dto.RegisterRequest;
import com.fmtech.fmcommerce.service.AuthService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fmtech.fmcommerce.dto.ForgotPasswordRequest;
import com.fmtech.fmcommerce.dto.ResetPasswordRequest;
import com.fmtech.fmcommerce.exception.InvalidPasswordResetTokenException;
import com.fmtech.fmcommerce.service.PasswordResetService;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private PasswordResetService passwordResetService;

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setFirstName("Jean");
        request.setLastName("Dupont");
        request.setEmail("jean@example.com");
        request.setPassword("Password123!");

        AuthResponse authResponse = new AuthResponse("fake-jwt-token", 900000L);

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("fake-jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900000));

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("jean@example.com");
        request.setPassword("Password123!");

        AuthResponse authResponse = new AuthResponse("fake-jwt-token", 900000L);

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("fake-jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900000));

        verify(authService).login(any(LoginRequest.class));
    }

    @Test
        void shouldRejectRegistrationWithInvalidEmail() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName("Jean");
            request.setLastName("Dupont");
            request.setEmail("invalid-email");
            request.setPassword("Password123!");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectRegistrationWithBlankPassword() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName("Jean");
            request.setLastName("Dupont");
            request.setEmail("jean@example.com");
            request.setPassword(" ");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectLoginWithInvalidEmail() throws Exception {

            LoginRequest request = new LoginRequest();
            request.setEmail("invalid-email");
            request.setPassword("Password123!");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).login(any(LoginRequest.class));
        }

        @Test
        void shouldRejectLoginWithBlankPassword() throws Exception {

            LoginRequest request = new LoginRequest();
            request.setEmail("jean@example.com");
            request.setPassword(" ");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).login(any(LoginRequest.class));
        }

        @Test
        void shouldRejectRegistrationWithEmailExceedingMaxLength() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName("Jean");
            request.setLastName("Dupont");
            request.setEmail("a".repeat(140) + "@example.com");
            request.setPassword("Password123!");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectLoginWithPasswordExceedingMaxLength() throws Exception {

            LoginRequest request = new LoginRequest();
            request.setEmail("jean@example.com");
            request.setPassword("A".repeat(101));

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).login(any(LoginRequest.class));
        }

        @Test
        void shouldRejectRegistrationWithPasswordShorterThanMinLength() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName("Jean");
            request.setLastName("Dupont");
            request.setEmail("jean@example.com");
            request.setPassword("Abc123!");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectRegistrationWithPasswordExceedingMaxLength() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName("Jean");
            request.setLastName("Dupont");
            request.setEmail("jean@example.com");
            request.setPassword("A".repeat(73));

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectRegistrationWithBlankFirstName() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName(" ");
            request.setLastName("Dupont");
            request.setEmail("jean@example.com");
            request.setPassword("Abc12345!");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectRegistrationWithBlankLastName() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName("Jean");
            request.setLastName(" ");
            request.setEmail("jean@example.com");
            request.setPassword("Abc12345!");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectRegistrationWithFirstNameExceedingMaxLength() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName("A".repeat(101));
            request.setLastName("Dupont");
            request.setEmail("jean@example.com");
            request.setPassword("Abc12345!");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectRegistrationWithLastNameExceedingMaxLength() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName("Jean");
            request.setLastName("A".repeat(101));
            request.setEmail("jean@example.com");
            request.setPassword("Abc12345!");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectRegistrationWithBlankEmail() throws Exception {

            RegisterRequest request = new RegisterRequest();
            request.setFirstName("Jean");
            request.setLastName("Dupont");
            request.setEmail(" ");
            request.setPassword("Abc12345!");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).register(any(RegisterRequest.class));
        }

        @Test
        void shouldRejectLoginWithBlankEmail() throws Exception {

            LoginRequest request = new LoginRequest();
            request.setEmail(" ");
            request.setPassword("Abc12345!");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).login(any(LoginRequest.class));
        }

        @Test
        void shouldRejectLoginWithEmailExceedingMaxLength() throws Exception {

            LoginRequest request = new LoginRequest();
            request.setEmail("a".repeat(140) + "@example.com");
            request.setPassword("Abc12345!");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(authService, never()).login(any(LoginRequest.class));
        }


        @Test
        void shouldRequestPasswordResetSuccessfully() throws Exception {

            ForgotPasswordRequest request = new ForgotPasswordRequest();
            request.setEmail("jean@example.com");

            doNothing().when(passwordResetService)
                    .requestPasswordReset("jean@example.com");

            mockMvc.perform(post("/api/auth/forgot-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isAccepted())
                    .andExpect(content().string(
                            org.hamcrest.Matchers.containsString(
                                    "Si un compte correspond")));

            verify(passwordResetService)
                    .requestPasswordReset("jean@example.com");
        }

        @Test
        void shouldRejectForgotPasswordWithInvalidEmail() throws Exception {

            ForgotPasswordRequest request = new ForgotPasswordRequest();
            request.setEmail("invalid-email");

            mockMvc.perform(post("/api/auth/forgot-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordResetService);
        }

        @Test
        void shouldResetPasswordSuccessfully() throws Exception {

            ResetPasswordRequest request = new ResetPasswordRequest();
            request.setToken("valid-reset-token");
            request.setNewPassword("NewPassword123!");

            doNothing().when(passwordResetService)
                    .resetPassword("valid-reset-token", "NewPassword123!");

            mockMvc.perform(post("/api/auth/reset-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(content().string(
                            org.hamcrest.Matchers.containsString(
                                    "réinitialisé avec succès")));

            verify(passwordResetService)
                    .resetPassword("valid-reset-token", "NewPassword123!");
        }

        @Test
        void shouldReturnBadRequestWhenResetTokenIsInvalid() throws Exception {

            ResetPasswordRequest request = new ResetPasswordRequest();
            request.setToken("invalid-reset-token");
            request.setNewPassword("NewPassword123!");

            doThrow(new InvalidPasswordResetTokenException(
                    "Le lien de réinitialisation est invalide ou expiré."))
                    .when(passwordResetService)
                    .resetPassword("invalid-reset-token", "NewPassword123!");

            mockMvc.perform(post("/api/auth/reset-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(passwordResetService)
                    .resetPassword("invalid-reset-token", "NewPassword123!");
        }

}
