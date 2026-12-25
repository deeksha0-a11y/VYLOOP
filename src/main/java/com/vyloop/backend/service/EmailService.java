
package com.vyloop.backend.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerificationEmail(
            String toEmail,
            String name,
            String verificationLink) throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(senderEmail);
        helper.setTo(toEmail);
        helper.setSubject("Verify Your VYLOOP Account");

        String html = """
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2>Welcome to VYLOOP, %s!</h2>
                    <p>Thank you for registering.</p>
                    <p>Please verify your email address by clicking below:</p>
                    <a href="%s"
                       style="background:#1F5C46;color:white;
                       padding:12px 20px;text-decoration:none;
                       border-radius:6px;">
                       Verify Email
                    </a>
                    <p>This verification link will expire.</p>
                    <p>If you did not create this account,
                    you can ignore this email.</p>
                    <p>Team VYLOOP</p>
                </body>
                </html>
                """.formatted(name, verificationLink);

        helper.setText(html, true);

        mailSender.send(message);
    }

    public void sendPasswordResetEmail(
            String toEmail,
            String name,
            String resetLink) throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(senderEmail);
        helper.setTo(toEmail);
        helper.setSubject("VYLOOP Password Reset");

        String html = """
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2>Hello %s,</h2>
                    <p>We received a request to reset your VYLOOP password.</p>
                    <a href="%s"
                       style="background:#1F5C46;color:white;
                       padding:12px 20px;text-decoration:none;
                       border-radius:6px;">
                       Reset Password
                    </a>
                    <p>This link will expire. If you did not request
                    a password reset, ignore this email.</p>
                    <p>Team VYLOOP</p>
                </body>
                </html>
                """.formatted(name, resetLink);

        helper.setText(html, true);

        mailSender.send(message);
    }
}
