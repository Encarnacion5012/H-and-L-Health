package com.doctorservice.infraestructure.adapter.in.grpc;

import com.doctorservice.aplication.dto.commands.ValidateDoctorScheduleCommand;
import com.doctorservice.aplication.dto.results.ValidateDoctorScheduleResult;
import com.doctorservice.aplication.ports.in.doctor.ValidateScheduleUseCase;
import com.doctorservice.domain.exception.ValidateScheduleException;
import doctor_service.DoctorServiceGrpc;
import doctor_service.ValidateDoctorBookingRequest;
import doctor_service.ValidateDoctorBookingResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.UUID;

@GrpcService
@Slf4j
@RequiredArgsConstructor
public class DoctorServerGrpc extends DoctorServiceGrpc.DoctorServiceImplBase {

    private static final String INTERNAL_ERROR_MESSAGE =
            "An unexpected error occurred while validating the doctor's schedule.";

    private final ValidateScheduleUseCase validateScheduleUseCase;

    @Override
    public void validateDoctorBooking(
            ValidateDoctorBookingRequest request,
            StreamObserver<ValidateDoctorBookingResponse> responseObserver
    ) {
        final ValidateDoctorBookingResponse response;
        try {
            ValidateDoctorScheduleCommand command = toCommand(request);
            ValidateDoctorScheduleResult result = Objects.requireNonNull(
                    validateScheduleUseCase.executeValidateScheduleUse(command),
                    "ValidateScheduleUseCase returned null"
            );
            response = toResponse(result);
        } catch (ValidateScheduleException ex) {
            log.warn("Doctor booking rejected by schedule validation: {}", ex.getMessage());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(messageOrFallback(ex.getMessage(), "The requested time is outside the doctor's schedule."))
                    .asRuntimeException());
            return;
        } catch (EntityNotFoundException ex) {
            log.warn("Doctor booking references a resource that was not found: {}", ex.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(messageOrFallback(ex.getMessage(), "The requested doctor or specialty was not found."))
                    .asRuntimeException());
            return;
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid doctor booking request: {}", ex.getMessage());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(messageOrFallback(ex.getMessage(), "The booking request is invalid."))
                    .asRuntimeException());
            return;
        } catch (CallNotPermittedException ex) {
            log.warn("Doctor booking rejected because auth-service circuit breaker is open");
            responseObserver.onError(Status.UNAVAILABLE
                    .withDescription("The authentication service is temporarily unavailable.")
                    .asRuntimeException());
            return;
        } catch (StatusRuntimeException ex) {
            sendDownstreamError(responseObserver, ex);
            return;
        } catch (Exception ex) {
            log.error("Unexpected error while validating doctor booking", ex);
            responseObserver.onError(Status.INTERNAL
                    .withDescription(INTERNAL_ERROR_MESSAGE)
                    .asRuntimeException());
            return;
        }

        responseObserver.onNext(response);
        responseObserver.onCompleted();
        log.info("Doctor booking schedule validated successfully");
    }

    private static ValidateDoctorScheduleCommand toCommand(ValidateDoctorBookingRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request payload cannot be null.");
        }

        String rawDoctorId = request.getDoctorId();
        if (rawDoctorId == null || rawDoctorId.isBlank()) {
            throw new IllegalArgumentException("doctor_id is required.");
        }

        UUID doctorId;
        try {
            doctorId = UUID.fromString(rawDoctorId);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("doctor_id must be a valid UUID.", ex);
        }
        if (!doctorId.toString().equalsIgnoreCase(rawDoctorId)) {
            throw new IllegalArgumentException("doctor_id must be a valid UUID.");
        }

        if (request.getSpecialtyId() <= 0) {
            throw new IllegalArgumentException("specialty_id must be greater than zero.");
        }

        String rawDateTime = request.getDateTime();
        if (rawDateTime == null || rawDateTime.isBlank()) {
            throw new IllegalArgumentException("date_time is required.");
        }
        LocalDateTime dateTime;
        try {
            dateTime = LocalDateTime.parse(rawDateTime);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("date_time must be a valid ISO-8601 local date-time.", ex);
        }

        return new ValidateDoctorScheduleCommand(doctorId, request.getSpecialtyId(), dateTime);
    }

    private static ValidateDoctorBookingResponse toResponse(ValidateDoctorScheduleResult result) {
        return ValidateDoctorBookingResponse.newBuilder()
                .setDoctorFullName(Objects.requireNonNull(result.doctorFullName(), "doctorFullName is null"))
                .setSpecialtyName(Objects.requireNonNull(result.specialtyName(), "specialtyName is null"))
                .setAppointmentPrice(Objects.requireNonNull(result.appointmentPrice(), "appointmentPrice is null").toPlainString())
                .setAppointmentDuration(result.appointmentDuration())
                .setDoctorEmail(Objects.requireNonNull(result.email(), "email is null"))
                .build();
    }

    private static void sendDownstreamError(
            StreamObserver<ValidateDoctorBookingResponse> responseObserver,
            StatusRuntimeException exception
    ) {
        Status status = exception.getStatus();
        Status.Code code = status.getCode();
        String description;
        if (code == Status.Code.INTERNAL || code == Status.Code.UNKNOWN) {
            description = INTERNAL_ERROR_MESSAGE;
            log.error("Auth service gRPC call failed with status {}", code, exception);
        } else {
            description = messageOrFallback(
                    status.getDescription(),
                    "The authentication service could not process the request."
            );
            log.warn("Auth service gRPC call failed with status {}", code);
        }
        responseObserver.onError(Status.fromCode(code)
                .withDescription(description)
                .asRuntimeException());
    }

    private static String messageOrFallback(String message, String fallback) {
        return message == null || message.isBlank() ? fallback : message;
    }
}
