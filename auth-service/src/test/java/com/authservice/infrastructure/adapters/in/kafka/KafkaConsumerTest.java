package com.authservice.infrastructure.adapters.in.kafka;

import com.authservice.aplication.port.in.CompensationDeleteUserUseCase;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import user_events.CompensationCreateProfileEvent;
import user_events.UserEvent;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class KafkaConsumerTest {

    private static final UUID AUTH_USER_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    private CompensationDeleteUserUseCase compensationDeleteUserUseCase;
    private KafkaConsumer kafkaConsumer;

    @BeforeEach
    void setUp() {
        compensationDeleteUserUseCase = mock(CompensationDeleteUserUseCase.class);
        kafkaConsumer = new KafkaConsumer(compensationDeleteUserUseCase);
    }

    @Test
    void deletesUserForValidCompensationEvent() {
        byte[] event = compensationEvent(AUTH_USER_ID.toString()).toByteArray();

        kafkaConsumer.consumehasCompensationCreateProfile(event);

        verify(compensationDeleteUserUseCase).deleteUser(AUTH_USER_ID);
    }

    @Test
    void ignoresEventWhenEnvelopeAndPayloadIdentifiersDoNotMatch() {
        byte[] event = compensationEvent(UUID.randomUUID().toString()).toByteArray();

        kafkaConsumer.consumehasCompensationCreateProfile(event);

        verifyNoInteractions(compensationDeleteUserUseCase);
    }

    @Test
    void ignoresEmptyAndMalformedMessages() {
        kafkaConsumer.consumehasCompensationCreateProfile(null);
        kafkaConsumer.consumehasCompensationCreateProfile(new byte[0]);
        kafkaConsumer.consumehasCompensationCreateProfile(new byte[]{(byte) 0x80});

        verifyNoInteractions(compensationDeleteUserUseCase);
    }

    @Test
    void treatsRepeatedCompensationAsAlreadyApplied() {
        whenDeleteUserThrowsNotFound();

        kafkaConsumer.consumehasCompensationCreateProfile(compensationEvent(AUTH_USER_ID.toString()).toByteArray());

        verify(compensationDeleteUserUseCase).deleteUser(AUTH_USER_ID);
    }

    private UserEvent compensationEvent(String payloadAuthUserId) {
        return UserEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setAuthUserId(AUTH_USER_ID.toString())
                .setCompensationCreateProfile(CompensationCreateProfileEvent.newBuilder()
                        .setAuthUserId(payloadAuthUserId)
                        .build())
                .build();
    }

    private void whenDeleteUserThrowsNotFound() {
        doThrow(new EntityNotFoundException())
                .when(compensationDeleteUserUseCase)
                .deleteUser(AUTH_USER_ID);
    }
}
