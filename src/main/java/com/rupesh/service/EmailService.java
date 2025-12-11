package com.rupesh.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    public void sendVerificationOtpEmail(String userEmail, String otp, String subject, String text) {

        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();

            // true = multipart support for HTML
            MimeMessageHelper mimeMessageHelper =
                    new MimeMessageHelper(mimeMessage, true, "UTF-8");

            mimeMessageHelper.setTo(userEmail);
            mimeMessageHelper.setSubject(subject);

            // IMPORTANT — send HTML content
            mimeMessageHelper.setText(text, true);

            javaMailSender.send(mimeMessage);

        } catch (MailException e) {
            throw new MailSendException("Failed to send email: " + e.getMessage());
        } catch (MessagingException e) {
            throw new RuntimeException("Error while preparing email: " + e.getMessage());
        }
    }
}
