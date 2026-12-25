package ru.aston.hazova.hometask.event;

public class EmailRequest {
    private String operations;
    private String email;

    public EmailRequest() {}

    public EmailRequest(String operations, String email) {
        this.operations = operations;
        this.email = email;
    }

    public String getOperations() {
        return operations;
    }

    public void setOperations(String operations) {
        this.operations = operations;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
