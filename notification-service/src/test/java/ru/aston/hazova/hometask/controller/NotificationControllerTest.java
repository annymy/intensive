package ru.aston.hazova.hometask.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.hazova.hometask.event.EmailRequest;
import ru.aston.hazova.hometask.service.EmailService;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class NotificationControllerTest {
    private final String email = "test@example.com";
    @Mock
    private EmailService emailService;

    @InjectMocks
    private NotificationController notificationController;

    @Test
    @DisplayName("CREATE вызывает sendAccCreated")
    void sendEmail_created_callsSendAccCreated(){
        EmailRequest request = new EmailRequest("CREATE", email);

        notificationController.sendEmail(request);

        verify(emailService).sendAccCreated(email);
        verify(emailService, never()).sendAccDeleted(anyString());
    }

    @Test
    @DisplayName("DELETE вызывает sendAccDeleted")
    void sendEmail_delete_callsSendAccDeleted(){
        EmailRequest request = new EmailRequest("DELETE", email);

        notificationController.sendEmail(request);

        verify(emailService).sendAccDeleted(email);
        verify(emailService, never()).sendAccCreated(anyString());
    }

    @Test
    @DisplayName("Неизвестная команда ничего не вызывает")
    void sendEmail_unknown_doesNothing(){
        EmailRequest request = new EmailRequest("UPDATE", email);

        notificationController.sendEmail(request);

        verify(emailService, never()).sendAccDeleted(anyString());
        verify(emailService, never()).sendAccCreated(anyString());
    }
}
