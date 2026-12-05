package com.authservice.infrastructure.adapters.out.kafka;

import com.authservice.aplication.dto.commands.CreateGenralUserWithRoleCommand;
import com.authservice.aplication.port.out.kafka.SendSagaUserCreationFailedEventPort;
import com.authservice.aplication.port.out.kafka.SendUserRegisteredEventPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import user_events.*;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducer implements  SendUserRegisteredEventPort, SendSagaUserCreationFailedEventPort {
    private final KafkaTemplate<String, byte[]> kafkaTemplate;


    @Override
    public void sendUserRegisteredEvent(UUID auth_user_id, Instant created_At, CreateGenralUserWithRoleCommand command) {

        UserRegisteredEvent userRegisteredEvent = UserRegisteredEvent.newBuilder()
                .setUsername(command.username())
                .setEmail(command.email())
                .setCreatedAt(created_At.toString())
                .build();

        UserEvent userEvent = UserEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now().toString())
                .setAuthUserId(auth_user_id.toString())
                .setUserRegistered(userRegisteredEvent)
                .build();

        try {
            kafkaTemplate.send("user-topic", userEvent.toByteArray());

        }catch (Exception e){
            log.error("Error sending UserRegistered event: {} ",userEvent);
        }
    }

    @Override
    public void sendUserCreationFailedEvent(String authUserId, String reason) {

        UserCreationFailedEvent userCreationFailedEvent = UserCreationFailedEvent.newBuilder()
                .setReason(reason)
                .build();
        UserEvent userEvent = UserEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now().toString())
                .setAuthUserId(authUserId)
                .setUserCreationFailed(userCreationFailedEvent)
                .build();

        try {
            kafkaTemplate.send("user-topic", userEvent.toByteArray());

        }catch (Exception e){
            log.error("Error sending UserRegistered event: {} ",userEvent);
        }
    }
}
