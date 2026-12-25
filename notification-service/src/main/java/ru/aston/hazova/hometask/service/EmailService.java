package ru.aston.hazova.hometask.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendAccCreated(String to){
        sendEmail(to, "Аккаунт создан", "Здравствуйте! Ваш аккаунт на сайте был успешно создан.");
    }

    public void sendAccDeleted(String to){
        sendEmail(to, "Аккаунт удален", "Ваш аккаунт был удален.");
    }

    private void sendEmail(String to, String subject, String text){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}
