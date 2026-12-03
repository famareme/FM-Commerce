
package com.fmtech.fmcommerce.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fmtech.fmcommerce.entity.PasswordResetToken;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.exception.InvalidPasswordResetTokenException;
import com.fmtech.fmcommerce.repository.PasswordResetTokenRepository;
import com.fmtech.fmcommerce.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PasswordResetService {

    private static final int TOKEN_BYTES = 32;
    private static final Logger logger =
        LoggerFactory.getLogger(PasswordResetService.class);

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom;
    private final Clock clock;
    private final String frontendUrl;
    private final long expirationMinutes;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            SecureRandom secureRandom,
            Clock clock,
            @Value("${app.frontend.url}") String frontendUrl,
            @Value("${app.password-reset.expiration-minutes}") long expirationMinutes) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.secureRandom = secureRandom;
        this.clock = clock;
        this.frontendUrl = frontendUrl;
        this.expirationMinutes = expirationMinutes;
    }

    @Transactional
    public void requestPasswordReset(String email) {

        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElse(null);

        if (user == null || !user.isEnabled()) {
            return;
        }

        tokenRepository.deleteByUser_Id(user.getId());

        String rawToken = generateToken();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setTokenHash(hashToken(rawToken));
        resetToken.setUser(user);
        resetToken.setExpiryDate(
                LocalDateTime.now(clock).plusMinutes(expirationMinutes));

        tokenRepository.save(resetToken);

        String resetLink = frontendUrl
                + "/reset-password?token=" + rawToken;

        try {
            emailService.sendPasswordResetEmail(user.getEmail(), resetLink);

        } catch (MailException ex) {

            tokenRepository.deleteByUser_Id(user.getId());

            logger.error(
                    "Échec de l'envoi du courriel de réinitialisation du mot de passe."
            );
        }
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {

        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidPasswordResetTokenException(
                        "Le lien de réinitialisation est invalide ou expiré."));

        LocalDateTime now = LocalDateTime.now(clock);

        if (resetToken.getUsedAt() != null
                || !resetToken.getExpiryDate().isAfter(now)
                || !resetToken.getUser().isEnabled()) {

            throw new InvalidPasswordResetTokenException(
                    "Le lien de réinitialisation est invalide ou expiré.");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        resetToken.setUsedAt(now);
        tokenRepository.save(resetToken);
    }

    private String generateToken() {

        byte[] tokenBytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(tokenBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return java.util.HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "L'algorithme SHA-256 est indisponible.", ex);
        }
    }
}
