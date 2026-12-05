package com.authservice.infrastructure.adapters.in.kafka;

import com.authservice.aplication.dto.commands.CreateUserWithNoPasswordCommand;
import com.authservice.aplication.port.in.CreateUserWithNoPasswordUseCase;
import com.authservice.aplication.port.out.kafka.SendSagaUserCreationFailedEventPort;
import com.google.protobuf.InvalidProtocolBufferException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import user_events.UserEvent;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KafkaConsumer {
    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);
    private final CreateUserWithNoPasswordUseCase createUserWithNoPasswordUseCase;
    private final SendSagaUserCreationFailedEventPort sendSagaUserCreationFailedEventPort;


    @KafkaListener(topics = "user-topic", groupId = "auth-service")
    public void consumeUserCreationEvent(byte[] event) {
        if (event == null || event.length == 0) {
            log.warn("Received null or empty payload in user-topic, discarding event");
            return;
        }

        final UserEvent userEvent;
        try {
            userEvent = UserEvent.parseFrom(event);
        } catch (InvalidProtocolBufferException ex) {
            log.error("Failed to parse Protobuf message in user-topic, discarding corrupted event: {}", ex.getMessage());
            return;
        }

        if (!userEvent.hasCreateUser()) {
            return;
        }

        var payload = userEvent.getCreateUser();
        String eventId = userEvent.getEventId();
        String rawAuthUserId = userEvent.getAuthUserId();

        log.info("Processing CreateUser event: eventId={}, authUserId={}, username={}, roleId={}",
                eventId, rawAuthUserId, payload.getUsername(), payload.getRoleId());

        final UUID authUserId;
        try {
            if (rawAuthUserId.isBlank()) {
                throw new IllegalArgumentException("auth_user_id cannot be blank");
            }
            authUserId = UUID.fromString(rawAuthUserId);
        } catch (IllegalArgumentException ex) {
            log.error("Invalid authUserId in CreateUser event (eventId={}): {}", eventId, ex.getMessage());
            return;
        }

        try {
            // In Protobuf, unset strings default to ""; normalize blank profilePhoto to null
            String profilePhoto = (payload.getProfilePhoto().isBlank()) ? null : payload.getProfilePhoto();

            CreateUserWithNoPasswordCommand command = new CreateUserWithNoPasswordCommand(
                    payload.getUsername(),
                    payload.getEmail(),
                    Set.of(payload.getRoleId()),
                    profilePhoto
            );

            createUserWithNoPasswordUseCase.excuteCreateUserWithNoPassword(command);
            log.info("User successfully created from Kafka event: eventId={}, authUserId={}", eventId, authUserId);

        } catch (IllegalArgumentException | EntityNotFoundException | DataIntegrityViolationException ex) {
            // Business or integrity failure (e.g., duplicate email/username, invalid role):
            // Do not retry; trigger Saga compensation so the originating service rolls back its profile
            log.warn("User creation failed for authUserId={} (eventId={}). Triggering Saga rollback. Reason: {}",
                    authUserId, eventId, ex.getMessage());

            publishCompensationSafe(authUserId, ex.getMessage());

        } catch (Exception ex) {
            // Unexpected/transient infrastructure failure (e.g., DB timeout):
            // Rethrow so Spring Kafka retries according to backoff policy / DLT
            log.error("Unexpected error processing CreateUser event (eventId={}, authUserId={}); will retry",
                    eventId, authUserId, ex);
            throw ex;
        }
    }

    private void publishCompensationSafe(UUID authUserId, String reason) {
        try {
            sendSagaUserCreationFailedEventPort.sendUserCreationFailedEvent(authUserId.toString(), reason);
        } catch (Exception ex) {
            log.error("CRITICAL: Failed to publish Saga compensation event for authUserId={}: {}",
                    authUserId, ex.getMessage(), ex);
        }
    }
}
