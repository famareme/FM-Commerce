
package com.fmtech.fmcommerce.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailService emailService;

    private static final String SENDER = "noreply@fmcommerce.com";
    private static final String RECIPIENT = "fatou@example.com";
    private static final String RESET_LINK =
            "http://localhost:4200/reset-password?token=abc123";

    @BeforeEach
    void setUp() {
        emailService = new EmailService(mailSender, SENDER);
    }

    @Test
    void sendPasswordResetEmailShouldSendCorrectMessage() {

        emailService.sendPasswordResetEmail(
                RECIPIENT,
                RESET_LINK
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertEquals(SENDER, message.getFrom());
        assertArrayEquals(
                new String[] { RECIPIENT },
                message.getTo()
        );

        assertEquals(
                "FM-Commerce - Réinitialisation de votre mot de passe",
                message.getSubject()
        );

        assertNotNull(message.getText());

        assertTrue(message.getText().contains(
                "Vous avez demandé la réinitialisation de votre mot de passe FM-Commerce."
        ));

        assertTrue(message.getText().contains(RESET_LINK));

        assertTrue(message.getText().contains(
                "Ce lien est valable pendant 30 minutes"
        ));

        assertTrue(message.getText().contains(
                "ne peut être utilisé qu'une seule fois"
        ));

        assertTrue(message.getText().contains(
                "Si vous n'avez pas effectué cette demande, ignorez ce courriel."
        ));

        assertTrue(message.getText().contains(
                "L'équipe FM-Commerce"
        ));
    }

    @Test
    void sendPasswordResetEmailShouldPropagateMailException() {

        doThrow(new org.springframework.mail.MailSendException(
                "SMTP unavailable"
        )).when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(
                org.springframework.mail.MailSendException.class,
                () -> emailService.sendPasswordResetEmail(
                        RECIPIENT,
                        RESET_LINK
                )
        );

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
