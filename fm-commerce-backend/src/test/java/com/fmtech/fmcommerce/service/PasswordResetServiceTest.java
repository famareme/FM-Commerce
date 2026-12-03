
package com.fmtech.fmcommerce.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fmtech.fmcommerce.entity.PasswordResetToken;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.exception.InvalidPasswordResetTokenException;
import com.fmtech.fmcommerce.repository.PasswordResetTokenRepository;
import com.fmtech.fmcommerce.repository.UserRepository;

import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {

    private static final LocalDateTime NOW =
            LocalDateTime.of(2026, 12, 3, 15, 0);

    private static final String FRONTEND_URL =
            "http://localhost:4200";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    private PasswordResetService passwordResetService;

    private User user;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-12-03T15:00:00Z"),
                ZoneOffset.UTC
        );

        passwordResetService = new PasswordResetService(
                userRepository,
                tokenRepository,
                passwordEncoder,
                emailService,
                new java.security.SecureRandom(),
                clock,
                FRONTEND_URL,
                30
        );

        user = new User();
        user.setId(1L);
        user.setFirstName("Fatou");
        user.setLastName("Seck");
        user.setEmail("fatou@example.com");
        user.setPassword("oldPassword");
        user.setEnabled(true);
    }

    // --------------------------------------------------
    // REQUEST PASSWORD RESET
    // --------------------------------------------------

    @Test
    void requestPasswordResetShouldDoNothingWhenUserDoesNotExist() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        passwordResetService.requestPasswordReset(
                "UNKNOWN@example.com"
        );

        verify(userRepository).findByEmail("unknown@example.com");
        verifyNoInteractions(tokenRepository);
        verifyNoInteractions(emailService);
    }

    @Test
    void requestPasswordResetShouldDoNothingWhenUserIsDisabled() {

        user.setEnabled(false);

        when(userRepository.findByEmail("fatou@example.com"))
                .thenReturn(Optional.of(user));

        passwordResetService.requestPasswordReset(
                "Fatou@Example.com"
        );

        verify(userRepository).findByEmail("fatou@example.com");
        verifyNoInteractions(tokenRepository);
        verifyNoInteractions(emailService);
    }

    @Test
    void requestPasswordResetShouldCreateTokenAndSendEmail()
            throws Exception {

        when(userRepository.findByEmail("fatou@example.com"))
                .thenReturn(Optional.of(user));

        passwordResetService.requestPasswordReset(
                "  Fatou@Example.com  "
        );

        verify(tokenRepository).deleteByUser_Id(1L);

        ArgumentCaptor<PasswordResetToken> tokenCaptor =
                ArgumentCaptor.forClass(PasswordResetToken.class);

        verify(tokenRepository).save(tokenCaptor.capture());

        PasswordResetToken savedToken = tokenCaptor.getValue();

        assertNotNull(savedToken.getTokenHash());
        assertEquals(64, savedToken.getTokenHash().length());
        assertEquals(user, savedToken.getUser());
        assertEquals(NOW.plusMinutes(30), savedToken.getExpiryDate());
        assertNull(savedToken.getUsedAt());

        ArgumentCaptor<String> linkCaptor =
                ArgumentCaptor.forClass(String.class);

        verify(emailService).sendPasswordResetEmail(
                eq("fatou@example.com"),
                linkCaptor.capture()
        );

        String resetLink = linkCaptor.getValue();

        assertTrue(resetLink.startsWith(
                FRONTEND_URL + "/reset-password?token="
        ));

        String rawToken = resetLink.substring(
                resetLink.indexOf("token=") + 6
        );

        assertEquals(43, rawToken.length());
        assertNotEquals(rawToken, savedToken.getTokenHash());

        assertEquals(
                hashToken(rawToken),
                savedToken.getTokenHash()
        );
    }

    @Test
    void requestPasswordResetShouldDeleteTokenWhenEmailSendingFails() {

        when(userRepository.findByEmail("fatou@example.com"))
                .thenReturn(Optional.of(user));

        doThrow(new MailSendException("SMTP unavailable"))
                .when(emailService)
                .sendPasswordResetEmail(anyString(), anyString());

        assertDoesNotThrow(() ->
                passwordResetService.requestPasswordReset(
                        "fatou@example.com"
                )
        );

        verify(tokenRepository, times(2))
                .deleteByUser_Id(1L);

        verify(tokenRepository).save(any(PasswordResetToken.class));
    }

    // --------------------------------------------------
    // RESET PASSWORD
    // --------------------------------------------------

    @Test
    void resetPasswordShouldRejectUnknownToken() {

        when(tokenRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidPasswordResetTokenException.class,
                () -> passwordResetService.resetPassword(
                        "unknown-token",
                        "newPassword123"
                )
        );

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPasswordShouldRejectAlreadyUsedToken() {

        PasswordResetToken token = createValidToken();

        token.setUsedAt(NOW.minusMinutes(1));

        when(tokenRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(token));

        assertThrows(
                InvalidPasswordResetTokenException.class,
                () -> passwordResetService.resetPassword(
                        "valid-token",
                        "newPassword123"
                )
        );

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPasswordShouldRejectExpiredToken() {

        PasswordResetToken token = createValidToken();

        token.setExpiryDate(NOW);

        when(tokenRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(token));

        assertThrows(
                InvalidPasswordResetTokenException.class,
                () -> passwordResetService.resetPassword(
                        "valid-token",
                        "newPassword123"
                )
        );

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPasswordShouldRejectDisabledUser() {

        user.setEnabled(false);

        PasswordResetToken token = createValidToken();

        when(tokenRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(token));

        assertThrows(
                InvalidPasswordResetTokenException.class,
                () -> passwordResetService.resetPassword(
                        "valid-token",
                        "newPassword123"
                )
        );

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPasswordShouldUpdatePasswordAndMarkTokenAsUsed() {

        PasswordResetToken token = createValidToken();

        when(tokenRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(token));

        when(passwordEncoder.encode("newPassword123"))
                .thenReturn("encodedPassword");

        passwordResetService.resetPassword(
                "valid-token",
                "newPassword123"
        );

        assertEquals("encodedPassword", user.getPassword());

        verify(passwordEncoder).encode("newPassword123");
        verify(userRepository).save(user);

        assertEquals(NOW, token.getUsedAt());

        verify(tokenRepository).save(token);
    }

    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------

    private PasswordResetToken createValidToken() {

        PasswordResetToken token = new PasswordResetToken();

        token.setId(1L);
        token.setTokenHash(hashToken("valid-token"));
        token.setUser(user);
        token.setExpiryDate(NOW.plusMinutes(30));
        token.setUsedAt(null);

        return token;
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    @Test
void resetPasswordShouldHandleUnavailableSha256Algorithm() {

    try (MockedStatic<MessageDigest> digestMock =
            mockStatic(MessageDigest.class)) {

        digestMock.when(() -> MessageDigest.getInstance("SHA-256"))
                .thenThrow(new NoSuchAlgorithmException("SHA-256 unavailable"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> passwordResetService.resetPassword(
                        "valid-token",
                        "newPassword123"
                )
        );

        assertEquals(
                "L'algorithme SHA-256 est indisponible.",
                exception.getMessage()
        );

        assertInstanceOf(
                NoSuchAlgorithmException.class,
                exception.getCause()
        );
    }

    verifyNoInteractions(tokenRepository);
    verifyNoInteractions(passwordEncoder);
}
}
