package com.authservice.infrastructure.adapters.in.kafka;

import com.authservice.aplication.port.in.CompensationDeleteUserUseCase;
import com.google.protobuf.InvalidProtocolBufferException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import user_events.ProfileCreationFailedEvent;
import user_events.UserEvent;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KafkaConsumer {
    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);
    private final CompensationDeleteUserUseCase compensationDeleteUserUseCase;

    @KafkaListener(topics = "user-topic", groupId = "auth-service")
    public void consumeProfileCreationFailedEvent(byte[] event) {
        try {
            UserEvent userEvent = UserEvent.parseFrom(event);

            if (!userEvent.hasProfileCreationFailed()) {
                return;
            }

            if (userEvent.getAuthUserId().isBlank()) {
                log.error("ProfileCreationFailed event received without authUserId. eventId={}", userEvent.getEventId());
                return;
            }

            ProfileCreationFailedEvent failedEvent = userEvent.getProfileCreationFailed();
            UUID authUserId = UUID.fromString(userEvent.getAuthUserId());

            log.warn("Rollback received from {} for authUserId={}",
                    failedEvent.getSourceService(), authUserId);

            compensationDeleteUserUseCase.deleteUser(authUserId);

        } catch (InvalidProtocolBufferException | IllegalArgumentException e) {
            log.error("Invalid message in user-topic, discarding event: {}", e.getMessage());
        }
    }
}
