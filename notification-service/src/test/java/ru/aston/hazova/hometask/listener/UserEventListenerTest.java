package ru.aston.hazova.hometask.listener;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.hazova.hometask.event.UserEvent;
import ru.aston.hazova.hometask.service.EmailService;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class UserEventListenerTest {
    private final String email = "test@example.com";
    @Mock
    private EmailService emailService;

    @InjectMocks
    private UserEventListener userEventListener;

    @Test
    @DisplayName("CREATE вызывает sendAccCreated")
    void handleUserEvent_create_callsSendAccCreated(){
        UserEvent event = new UserEvent("CREATE", email);

        userEventListener.handleUserEvent(event);

        verify(emailService).sendAccCreated(email);
        verify(emailService, never()).sendAccDeleted(anyString());
    }

    @Test
    @DisplayName("DELETE вызывает sendAccCreated")
    void handleUserEvent_delete_callsSendAccDeleted(){
        UserEvent event = new UserEvent("DELETE", email);

        userEventListener.handleUserEvent(event);

        verify(emailService).sendAccDeleted(email);
        verify(emailService, never()).sendAccCreated(anyString());
    }

    @Test
    @DisplayName("Неизвестная команда ничего не вызывает")
    void handleUserEvent_unknown_doesNothing(){
        UserEvent event = new UserEvent("UPDATE", email);

        userEventListener.handleUserEvent(event);

        verify(emailService, never()).sendAccDeleted(anyString());
        verify(emailService, never()).sendAccCreated(anyString());
    }
}
