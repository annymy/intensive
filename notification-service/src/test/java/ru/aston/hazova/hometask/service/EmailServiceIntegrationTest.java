package ru.aston.hazova.hometask.service;

import ch.martinelli.oss.testcontainers.mailpit.MailpitClient;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.aston.hazova.hometask.TestcontainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class EmailServiceIntegrationTest {

    @Autowired
    private EmailService emailService;

    @Resource
    private MailpitClient mailpitClient;

    @BeforeEach
    void cleanMail(){
        mailpitClient.deleteAllMessages();
    }

    @Test
    void account_created_sendEmail(){
        emailService.sendAccCreated("test@example.com");

        var message = mailpitClient.getAllMessages();

        assertThat(message).hasSize(1);
        assertThat(message.get(0).subject()).isEqualTo("Аккаунт создан");
        assertThat(message.get(0).snippet()).contains("Здравствуйте! Ваш аккаунт на сайте был успешно создан.");
    }

    @Test
    void account_deleted_sendEmail(){
        emailService.sendAccDeleted("test@example.com");

        var message = mailpitClient.getAllMessages();

        assertThat(message).hasSize(1);
        assertThat(message.get(0).subject()).isEqualTo("Аккаунт удален");
        assertThat(message.get(0).snippet()).contains("Ваш аккаунт был удален.");
    }

}
