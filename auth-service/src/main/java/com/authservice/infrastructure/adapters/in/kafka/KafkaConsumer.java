package com.authservice.infrastructure.adapters.in.kafka;

import com.authservice.aplication.port.in.CompensationDeleteUserUseCase;
import com.google.protobuf.InvalidProtocolBufferException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import user_events.UserEvent;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaConsumer {

    private final CompensationDeleteUserUseCase compensationDeleteUserUseCase;

    @KafkaListener(topics = "user-topic", groupId = "auth-service")
    public void consumehasCompensationCreateProfile(byte[] event) {
        if (event == null || event.length == 0) {
            log.warn("Ignoring empty Kafka event");
            return;
        }

        final UserEvent userEvent;
        try {
            userEvent = UserEvent.parseFrom(event);
        } catch (InvalidProtocolBufferException exception) {
            log.warn("Ignoring malformed Kafka event: {}", exception.getMessage());
            return;
        }

        if (!userEvent.hasCompensationCreateProfile()) {
            return;
        }

        String authUserIdValue = userEvent.getAuthUserId();
        String compensationAuthUserIdValue = userEvent.getCompensationCreateProfile().getAuthUserId();
        if (!isCanonicalUuid(authUserIdValue) || !isCanonicalUuid(compensationAuthUserIdValue)) {
            log.warn("Ignoring compensation event with invalid auth user identifiers; eventId={}",
                    userEvent.getEventId());
            return;
        }

        UUID authUserId = UUID.fromString(authUserIdValue);
        UUID compensationAuthUserId = UUID.fromString(compensationAuthUserIdValue);
        if (!authUserId.equals(compensationAuthUserId)) {
            log.warn("Ignoring compensation event with inconsistent auth user identifiers; eventId={}",
                    userEvent.getEventId());
            return;
        }

        try {
            compensationDeleteUserUseCase.deleteUser(authUserId);
        } catch (EntityNotFoundException exception) {
            log.info("Compensation event already applied; eventId={}", userEvent.getEventId());
        }
    }

    private boolean isCanonicalUuid(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }

        try {
            return UUID.fromString(value).toString().equalsIgnoreCase(value);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
