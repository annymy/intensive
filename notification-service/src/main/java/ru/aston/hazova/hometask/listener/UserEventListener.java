package ru.aston.hazova.hometask.listener;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.aston.hazova.hometask.event.UserEvent;
import ru.aston.hazova.hometask.service.EmailService;

@Component
public class UserEventListener {
    private final EmailService emailService;

    public UserEventListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void handleUserEvent(UserEvent event){
        if("CREATE".equals(event.getOperations())){
            emailService.sendAccCreated(event.getEmail());
        } else if ("DELETE".equals(event.getOperations())) {
            emailService.sendAccDeleted(event.getEmail());
        }
    }
}
