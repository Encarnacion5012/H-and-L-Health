package com.authservice.infrastructure.adapters.in.kafka;

import com.authservice.aplication.dto.commands.CreateUserWithNoPasswordCommand;
import com.authservice.aplication.port.in.CreateUserWithNoPasswordUseCase;
import com.authservice.aplication.port.in.DesactivateUserUseCase;
import com.authservice.aplication.port.in.kafka.ConsumeDesactivateUserEventPort;
import com.authservice.aplication.port.out.kafka.SendSagaUserCreationFailedEventPort;
import com.google.protobuf.InvalidProtocolBufferException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import user_events.UserEvent;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class KafkaConsumer implements ConsumeDesactivateUserEventPort {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);

    // Límites defensivos y patrones de seguridad
    private static final int MAX_EVENT_SIZE_BYTES = 64 * 1024; // 64 KB
    private static final Pattern SAFE_EVENT_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9\\-_]{1,64}$");
    private static final Pattern SAFE_USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._\\-]{3,50}$");

    private final CreateUserWithNoPasswordUseCase createUserWithNoPasswordUseCase;
    private final SendSagaUserCreationFailedEventPort sendSagaUserCreationFailedEventPort;
    private final DesactivateUserUseCase desactivateUserUseCase;

    /**
     * Listener unificado para "user-topic".
     * Evita que dos listeners con el mismo groupId compitan por las particiones y descarten eventos cruzados.
     */
    @KafkaListener(topics = "user-topic", groupId = "auth-service")
    public void onUserTopicEvent(
            @Payload(required = false) byte[] event,
            @Header(name = KafkaHeaders.RECEIVED_PARTITION, required = false) Integer partition,
            @Header(name = KafkaHeaders.OFFSET, required = false) Long offset) {

        UserEvent userEvent = parseAndValidateEnvelope(event, partition, offset);
        if (userEvent == null) {
            return;
        }

        if (userEvent.hasCreateUser()) {
            processUserCreationEvent(userEvent, partition, offset);
        } else if (userEvent.hasDeactivateUser()) {
            processDesactivateUserEvent(userEvent, partition, offset);
        } else {
            log.debug("Evento ignorado en user-topic: tipo no soportado [eventId={}, partition={}, offset={}]",
                    userEvent.getEventId(), partition, offset);
        }
    }

    @Override
    public void consumeDesactivateUserEvent(byte[] event, Integer partition, Long offset) {
        UserEvent userEvent = parseAndValidateEnvelope(event, partition, offset);
        if (userEvent != null && userEvent.hasDeactivateUser()) {
            processDesactivateUserEvent(userEvent, partition, offset);
        }
    }

    /**
     * Valida tamaño, nulidad, deserialización Protobuf y formato seguro del eventId.
     */
    private UserEvent parseAndValidateEnvelope(byte[] event, Integer partition, Long offset) {
        if (event == null || event.length == 0) {
            log.warn("Payload nulo o vacío recibido en user-topic [partition={}, offset={}]. Descartando.", partition, offset);
            return null;
        }

        if (event.length > MAX_EVENT_SIZE_BYTES) {
            log.error("Payload excede el tamaño máximo permitido ({} bytes) en user-topic [partition={}, offset={}]. Descartando.",
                    event.length, partition, offset);
            return null;
        }

        final UserEvent userEvent;
        try {
            userEvent = UserEvent.parseFrom(event);
        } catch (InvalidProtocolBufferException | RuntimeException ex) {
            log.error("Fallo al deserializar Protobuf en user-topic [partition={}, offset={}]. Descartando poison pill.",
                    partition, offset, ex);
            return null;
        }

        if (userEvent == null) {
            return null;
        }

        // Validación de eventId contra Log Injection (CWE-117)
        String rawEventId = userEvent.getEventId();
        if (rawEventId == null || !SAFE_EVENT_ID_PATTERN.matcher(rawEventId).matches()) {
            log.error("Evento descartado por eventId nulo o con caracteres no permitidos [partition={}, offset={}].",
                    partition, offset);
            return null;
        }

        return userEvent;
    }

    private void processUserCreationEvent(UserEvent userEvent, Integer partition, Long offset) {
        var payload = userEvent.getCreateUser();
        if (payload == null) {
            log.warn("Payload CreateUser nulo [eventId={}, partition={}, offset={}]", userEvent.getEventId(), partition, offset);
            return;
        }

        String eventId = userEvent.getEventId();
        UUID authUserId = parseUuidSafely(userEvent.getAuthUserId(), eventId, "CreateUser", partition, offset);
        if (authUserId == null) {
            return;
        }

        String username = payload.getUsername();
        String email = payload.getEmail();
        if (username == null || !SAFE_USERNAME_PATTERN.matcher(username).matches() || email == null || email.isBlank()) {
            log.warn("Datos inválidos (username/email) en CreateUser [eventId={}, authUserId={}]. Compensando Saga.",
                    eventId, authUserId);
            publishCompensationSafe(authUserId, "Invalid username or email format in event payload");
            return;
        }

        log.info("Procesando CreateUser [eventId={}, authUserId={}, username={}, roleId={}]",
                eventId, authUserId, username, payload.getRoleId());

        try {
            Objects.requireNonNull(createUserWithNoPasswordUseCase, "createUserWithNoPasswordUseCase no inicializado");

            String rawPhoto = payload.getProfilePhoto();
            String profilePhoto = (rawPhoto == null || rawPhoto.isBlank()) ? null : rawPhoto.trim();

            CreateUserWithNoPasswordCommand command = new CreateUserWithNoPasswordCommand(
                    username.trim(),
                    email.trim(),
                    Set.of(payload.getRoleId()),
                    profilePhoto
            );

            createUserWithNoPasswordUseCase.excuteCreateUserWithNoPassword(command);
            log.info("Usuario creado exitosamente desde evento Kafka [eventId={}, authUserId={}]", eventId, authUserId);

        } catch (IllegalArgumentException | EntityNotFoundException | DataIntegrityViolationException ex) {
            log.warn("Fallo de negocio/integridad creando usuario [eventId={}, authUserId={}]. Ejecutando compensación Saga. Causa: {}",
                    eventId, authUserId, ex.getMessage());
            publishCompensationSafe(authUserId, ex.getMessage());

        } catch (Exception ex) {
            log.error("Error transitorio procesando CreateUser [eventId={}, authUserId={}]. Delegando a reintentos.",
                    eventId, authUserId, ex);
            throw ex;
        }
    }

    private void processDesactivateUserEvent(UserEvent userEvent, Integer partition, Long offset) {
        var payload = userEvent.getDeactivateUser();
        if (payload == null) {
            log.warn("Payload DeactivateUser nulo [eventId={}, partition={}, offset={}]", userEvent.getEventId(), partition, offset);
            return;
        }

        String eventId = userEvent.getEventId();
        UUID authUserId = parseUuidSafely(payload.getAuthUserId(), eventId, "DeactivateUser", partition, offset);
        if (authUserId == null) {
            return;
        }

        try {
            Objects.requireNonNull(desactivateUserUseCase, "desactivateUserUseCase no inicializado");

            desactivateUserUseCase.executeDesactivateUser(authUserId);
            log.info("Usuario desactivado correctamente [eventId={}, authUserId={}]", eventId, authUserId);

        } catch (IllegalArgumentException | EntityNotFoundException | DataIntegrityViolationException ex) {
            // Errores de negocio no recuperables (ej. usuario no existe o UUID inválido en dominio): no reintentar
            log.warn("Error de negocio no recuperable al desactivar usuario [eventId={}, authUserId={}]: {}",
                    eventId, authUserId, ex.getMessage());

        } catch (Exception ex) {
            // Errores transitorios de infraestructura: relanzar para activar reintentos / DLT de Spring Kafka
            log.error("Error transitorio procesando DeactivateUser [eventId={}, authUserId={}]. Delegando a reintentos.",
                    eventId, authUserId, ex);
            throw ex;
        }
    }

    /**
     * Valida y parsea un UUID de forma segura sin exponer inputs maliciosos en los logs.
     */
    private UUID parseUuidSafely(String rawUuid, String eventId, String eventType, Integer partition, Long offset) {
        try {
            if (rawUuid == null || rawUuid.isBlank() || rawUuid.trim().length() != 36) {
                throw new IllegalArgumentException("Formato de UUID inválido");
            }
            return UUID.fromString(rawUuid.trim());
        } catch (IllegalArgumentException ex) {
            log.error("authUserId inválido en evento {} [eventId={}, partition={}, offset={}]. Descartando.",
                    eventType, eventId, partition, offset);
            return null;
        }
    }

    private void publishCompensationSafe(UUID authUserId, String reason) {
        if (authUserId == null) {
            return;
        }
        try {
            Objects.requireNonNull(sendSagaUserCreationFailedEventPort, "sendSagaUserCreationFailedEventPort no inicializado");
            String safeReason = (reason != null && !reason.isBlank()) ? reason : "Unknown domain error";
            sendSagaUserCreationFailedEventPort.sendUserCreationFailedEvent(authUserId.toString(), safeReason);
        } catch (Exception ex) {
            log.error("CRITICAL: Fallo al publicar evento de compensación Saga [authUserId={}]: {}",
                    authUserId, ex.getMessage(), ex);
        }
    }
}