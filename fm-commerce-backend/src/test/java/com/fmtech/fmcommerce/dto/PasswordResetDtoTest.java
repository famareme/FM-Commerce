
package com.fmtech.fmcommerce.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

class PasswordResetDtoTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    // --------------------------------------------------
    // FORGOT PASSWORD REQUEST
    // --------------------------------------------------

    @Test
    void forgotPasswordRequestShouldSetAndGetEmail() {

        ForgotPasswordRequest request =
                new ForgotPasswordRequest();

        request.setEmail("fatou@example.com");

        assertEquals("fatou@example.com", request.getEmail());
    }

    @Test
    void forgotPasswordRequestShouldAcceptValidEmail() {

        ForgotPasswordRequest request =
                new ForgotPasswordRequest();

        request.setEmail("fatou@example.com");

        Set<ConstraintViolation<ForgotPasswordRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void forgotPasswordRequestShouldRejectBlankEmail() {

        ForgotPasswordRequest request =
                new ForgotPasswordRequest();

        request.setEmail(" ");

        Set<ConstraintViolation<ForgotPasswordRequest>> violations =
                validator.validate(request);

        assertEquals(2, violations.size());
    }

    @Test
    void forgotPasswordRequestShouldRejectInvalidEmail() {

        ForgotPasswordRequest request =
                new ForgotPasswordRequest();

        request.setEmail("invalid-email");

        Set<ConstraintViolation<ForgotPasswordRequest>> violations =
                validator.validate(request);

        assertEquals(1, violations.size());
    }

    // --------------------------------------------------
    // RESET PASSWORD REQUEST
    // --------------------------------------------------

    @Test
    void resetPasswordRequestShouldSetAndGetFields() {

        ResetPasswordRequest request =
                new ResetPasswordRequest();

        request.setToken("token123");
        request.setNewPassword("newPassword123");

        assertEquals("token123", request.getToken());
        assertEquals("newPassword123", request.getNewPassword());
    }

    @Test
    void resetPasswordRequestShouldAcceptValidData() {

        ResetPasswordRequest request =
                new ResetPasswordRequest();

        request.setToken("token123");
        request.setNewPassword("newPassword123");

        Set<ConstraintViolation<ResetPasswordRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void resetPasswordRequestShouldRejectBlankToken() {

        ResetPasswordRequest request =
                new ResetPasswordRequest();

        request.setToken(" ");
        request.setNewPassword("newPassword123");

        Set<ConstraintViolation<ResetPasswordRequest>> violations =
                validator.validate(request);

        assertEquals(1, violations.size());
    }

    @Test
    void resetPasswordRequestShouldRejectBlankPassword() {

        ResetPasswordRequest request =
                new ResetPasswordRequest();

        request.setToken("token123");
        request.setNewPassword(" ");

        Set<ConstraintViolation<ResetPasswordRequest>> violations =
                validator.validate(request);

        assertEquals(2, violations.size());
    }

    @Test
    void resetPasswordRequestShouldRejectPasswordTooShort() {

        ResetPasswordRequest request =
                new ResetPasswordRequest();

        request.setToken("token123");
        request.setNewPassword("short");

        Set<ConstraintViolation<ResetPasswordRequest>> violations =
                validator.validate(request);

        assertEquals(1, violations.size());
    }

    @Test
    void resetPasswordRequestShouldRejectPasswordTooLong() {

        ResetPasswordRequest request =
                new ResetPasswordRequest();

        request.setToken("token123");
        request.setNewPassword("a".repeat(101));

        Set<ConstraintViolation<ResetPasswordRequest>> violations =
                validator.validate(request);

        assertEquals(1, violations.size());
    }
}

