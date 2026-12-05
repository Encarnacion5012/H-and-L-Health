package com.authservice.aplication.port.out.kafka;

public interface SendSagaUserCreationFailedEventPort {
    void sendUserCreationFailedEvent(String authUserId, String reason);
}
