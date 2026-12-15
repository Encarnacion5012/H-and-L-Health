package com.authservice.infrastructure.adapters.out.kafka;

import com.authservice.aplication.dto.results.UserResult;
import com.authservice.aplication.port.out.persistense.users.SendUserRegisteredEventPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import user_events.UserEvent;
import user_events.UserRegisteredEvent;

import java.time.Instant;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaProducer implements SendUserRegisteredEventPort {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    @Value("${kafka.topics.user-registered:user-topic}")
    private String userRegisteredTopic;

    @Override
    public void sendUserRegisteredEvent(UserResult userResult, Instant createdAt) {
        if (userResult == null || userResult.authUserId() == null) {
            log.error("Cannot publish UserRegisteredEvent: userResult or authUserId is null");
            return;
        }

        if (userResult.username() == null || userResult.username().isBlank()
                || userResult.email() == null || userResult.email().isBlank()) {
            log.error("Cannot publish UserRegisteredEvent for authUserId={}: username or email is missing",
                    userResult.authUserId());
            return;
        }

        String eventId = UUID.randomUUID().toString();
        String authUserId = userResult.authUserId().toString();
        Instant effectiveCreatedAt = (createdAt != null) ? createdAt : Instant.now();

        Set<String> safeRoles = (userResult.roles() != null)
                ? userResult.roles().stream().filter(Objects::nonNull).collect(Collectors.toSet())
                : Collections.emptySet();

        UserRegisteredEvent userRegisteredEvent = UserRegisteredEvent.newBuilder()
                .setUsername(userResult.username())
                .setEmail(userResult.email())
                .setCreatedAt(effectiveCreatedAt.toString())
                .addAllRoles(safeRoles)
                .build();

        UserEvent userEvent = UserEvent.newBuilder()
                .setEventId(eventId)
                .setAuthUserId(authUserId)
                .setOccurredAt(Instant.now().toString())
                .setUserRegistered(userRegisteredEvent)
                .build();

        log.info("Publishing UserRegisteredEvent: eventId={}, authUserId={}, topic={}",
                eventId, authUserId, userRegisteredTopic);

        try {
            kafkaTemplate.send(userRegisteredTopic, authUserId, userEvent.toByteArray())
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish UserRegisteredEvent asynchronously: eventId={}, authUserId={}, topic={}, error={}",
                                    eventId, authUserId, userRegisteredTopic, ex.getMessage(), ex);
                        } else if (result != null && result.getRecordMetadata() != null) {
                            log.info("UserRegisteredEvent delivered successfully: eventId={}, authUserId={}, topic={}, partition={}, offset={}",
                                    eventId,
                                    authUserId,
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception ex) {
            log.error("Synchronous error dispatching UserRegisteredEvent: eventId={}, authUserId={}, topic={}, error={}",
                    eventId, authUserId, userRegisteredTopic, ex.getMessage(), ex);
        }
    }
}