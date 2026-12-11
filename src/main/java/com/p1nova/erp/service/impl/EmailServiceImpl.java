package com.p1nova.erp.service.impl;

import com.p1nova.erp.service.EmailService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final String fromEmail;
    private final String frontendBaseUrl;

    public EmailServiceImpl(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String fromEmail,
            @Value("${app.frontend.base-url}") String frontendBaseUrl) {

        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @Override
    public void sendPasswordResetEmail(
            String toEmail,
            String resetToken) {

        if (toEmail == null || toEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Recipient email cannot be empty");
        }

        if (resetToken == null || resetToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Password reset token cannot be empty");
        }

        String baseUrl = frontendBaseUrl.replaceAll("/+$", "");

        String resetLink = UriComponentsBuilder
                .fromUriString(baseUrl)
                .path("/reset-password")
                .queryParam("token", resetToken)
                .build()
                .encode()
                .toUriString();

        String subject = "P1NOVA ERP - Password Reset Request";

        String plainText = """
                Hello,

                We received a request to reset your P1NOVA ERP password.

                Use the following link to reset your password:

                %s

                This link is valid for 15 minutes.

                If you did not request this password reset,
                please ignore this email.

                Regards,
                P1NOVA ERP Team
                """.formatted(resetLink);

        String htmlContent = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:30px;
                    font-family:Arial,sans-serif;
                    background-color:#f4f6f9;">

                    <div style="max-width:560px;margin:auto;
                        background:#ffffff;padding:35px;
                        border-radius:10px;">

                        <h2 style="color:#173b72;">
                            P1NOVA ERP
                        </h2>

                        <h3>Password Reset Request</h3>

                        <p>Hello,</p>

                        <p>
                            We received a request to reset
                            your P1NOVA ERP account password.
                        </p>

                        <p>
                            Click the button below to reset
                            your password.
                        </p>

                        <div style="margin:30px 0;">
                            <a href="%s"
                               style="background:#173b72;
                               color:#ffffff;
                               padding:13px 25px;
                               text-decoration:none;
                               border-radius:6px;
                               display:inline-block;">
                                Reset Password
                            </a>
                        </div>

                        <p>
                            This link is valid for
                            <strong>15 minutes</strong>.
                        </p>

                        <p>
                            If you did not request this,
                            please ignore this email.
                        </p>

                        <hr style="border:none;
                            border-top:1px solid #eeeeee;">

                        <p style="color:#777777;font-size:12px;">
                            Regards,<br>
                            P1NOVA ERP Team
                        </p>

                    </div>
                </body>
                </html>
                """.formatted(resetLink);

        MimeMessage message = mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    true,
                    StandardCharsets.UTF_8.name()
            );

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(plainText, htmlContent);

            mailSender.send(message);

        } catch (MessagingException exception) {

            throw new IllegalStateException(
                    "Unable to prepare P1NOVA password reset email",
                    exception
            );
        }
    }
}