
package com.lms.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Send a simple email
    public void sendEmail(
            String to,
            String subject,
            String body) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    // Student welcome email
    public void sendWelcomeEmail(
            String name,
            String email) {

        String subject =
                "Welcome to English LMS";

        String body =
                "Hello " + name + ",\n\n" +
                "Welcome to English LMS!\n\n" +
                "Your student account has been created successfully.\n\n" +
                "You can now log in and start learning.\n\n" +
                "Regards,\nEnglish LMS Team";

        sendEmail(email, subject, body);
    }

    // Password change notification
    public void sendPasswordChangeEmail(
            String name,
            String email) {

        String subject =
                "Password Changed Successfully";

        String body =
                "Hello " + name + ",\n\n" +
                "Your LMS account password was changed successfully.\n\n" +
                "If you did not make this change, please contact the administrator immediately.\n\n" +
                "Regards,\nEnglish LMS Team";

        sendEmail(email, subject, body);
    }
}
