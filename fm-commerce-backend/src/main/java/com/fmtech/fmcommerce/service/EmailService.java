
package com.fmtech.fmcommerce.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String mailUsername;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String mailUsername) {
        this.mailSender = mailSender;
        this.mailUsername = mailUsername;
    }

    public void sendPasswordResetEmail(
            String recipientEmail,
            String resetLink) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(mailUsername);
        message.setTo(recipientEmail);
        message.setSubject("FM-Commerce - Réinitialisation de votre mot de passe");

        message.setText(
                "Bonjour,\n\n"
                + "Vous avez demandé la réinitialisation de votre mot de passe "
                + "FM-Commerce.\n\n"
                + "Pour choisir un nouveau mot de passe, cliquez sur le lien suivant :\n\n"
                + resetLink
                + "\n\n"
                + "Ce lien est valable pendant 30 minutes et ne peut être utilisé qu'une seule fois.\n\n"
                + "Si vous n'avez pas effectué cette demande, ignorez ce courriel.\n\n"
                + "L'équipe FM-Commerce"
        );

        mailSender.send(message);
    }
}
