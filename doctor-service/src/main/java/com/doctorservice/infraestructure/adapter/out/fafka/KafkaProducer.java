package com.doctorservice.infraestructure.adapter.out.fafka;

import com.doctorservice.aplication.ports.out.doctor.SendDesactivateUserEventPort;
import com.doctorservice.aplication.ports.out.doctor.SendDoctorProfileCreatedEventPort;
import com.doctorservice.aplication.ports.out.user.SendCompensationCreateProfileEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import user_events.CompensationCreateProfileEvent;
import user_events.DesactivateUserEvent;
import user_events.DoctorProfileCreatedEvent;
import user_events.UserEvent;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaProducer implements SendDesactivateUserEventPort, SendDoctorProfileCreatedEventPort, SendCompensationCreateProfileEvent {
    private static final String USER_TOPIC = "user-topic";

    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    @Override
    public void sendDesactivateUserEvent(UUID authUserId) {
        Objects.requireNonNull(authUserId, "authUserId cannot be null");

        DesactivateUserEvent desactivateUserEvent = DesactivateUserEvent.newBuilder()
                .setAuthUserId(authUserId.toString())
                .build();

        UserEvent userEvent = UserEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now().toString())
                .setAuthUserId(authUserId.toString())
                .setDeactivateUser(desactivateUserEvent)
                .build();

        publish(authUserId.toString(), userEvent);
    }

    @Override
    public void SendDoctorProfileCreatedEvent(UUID doctorId, String personal_id, String full_name, String email, String phoneNumber, Instant created_at) {
        Objects.requireNonNull(doctorId, "doctorId cannot be null");
        Objects.requireNonNull(personal_id, "personal_id cannot be null");
        Objects.requireNonNull(full_name, "full_name cannot be null");
        Objects.requireNonNull(email, "email cannot be null");
        Objects.requireNonNull(phoneNumber, "phoneNumber cannot be null");
        Objects.requireNonNull(created_at, "created_at cannot be null");

        DoctorProfileCreatedEvent doctorProfileCreatedEvent = DoctorProfileCreatedEvent.newBuilder()
                .setDoctorId(doctorId.toString())
                .setPersonalId(personal_id)
                .setFullName(full_name)
                .setEmail(email)
                .setPhoneNumber(phoneNumber)
                .setCreatedAt(created_at.toString())
                .build();

        UserEvent userEvent = UserEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now().toString())
                .setAuthUserId(doctorId.toString())
                .setDoctorProfileCreated(doctorProfileCreatedEvent)
                .build();

        publish(doctorId.toString(), userEvent);
    }

    @Override
    public void sendCompensationCreateProfileEvent(UUID authUserId) {
        Objects.requireNonNull(authUserId, "authUserId cannot be null");

        CompensationCreateProfileEvent compensationCreateProfileEvent = CompensationCreateProfileEvent.newBuilder()
                .setAuthUserId(authUserId.toString())
                .build();

        UserEvent userEvent = UserEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now().toString())
                .setAuthUserId(authUserId.toString())
                .setCompensationCreateProfile(compensationCreateProfileEvent)
                .build();

        publish(authUserId.toString(), userEvent);
    }

    private void publish(String key, UserEvent event) {
        try {
            kafkaTemplate.send(USER_TOPIC, key, event.toByteArray()).get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Interrupted while publishing user event with eventId=" + event.getEventId(),
                    exception
            );
        } catch (ExecutionException exception) {
            log.error("Failed to publish user event with eventId={}", event.getEventId(), exception.getCause());
            throw new IllegalStateException(
                    "Failed to publish user event with eventId=" + event.getEventId(),
                    exception.getCause()
            );
        }
    }
}
