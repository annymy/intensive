package ru.aston.hazova.hometask.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.aston.hazova.hometask.event.EmailRequest;
import ru.aston.hazova.hometask.service.EmailService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(@RequestBody EmailRequest request){
        if("CREATE".equals(request.getOperations())){
            emailService.sendAccCreated(request.getEmail());
        } else if("DELETE".equals(request.getOperations())){
            emailService.sendAccDeleted(request.getEmail());
        }

        return ResponseEntity.ok("Email sent");
    }

}
