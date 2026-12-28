package com.doctorservice.infraestructure.adapter.in.grpc;

import com.doctorservice.aplication.dto.commands.ValidateDoctorScheduleCommand;
import com.doctorservice.aplication.dto.results.ValidateDoctorScheduleResult;
import com.doctorservice.aplication.ports.in.doctor.ValidateScheduleUseCase;
import com.doctorservice.domain.exception.ValidateScheduleException;
import doctor_service.ValidateDoctorBookingRequest;
import doctor_service.ValidateDoctorBookingResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DoctorServerGrpcTest {

    private static final UUID DOCTOR_ID = UUID.fromString("6f8b4e17-f1cb-4a60-b0be-a3646c9e9410");
    private static final String DATE_TIME = "2026-12-27T10:30:00";

    private ValidateScheduleUseCase validateScheduleUseCase;
    private DoctorServerGrpc server;
    private StreamObserver<ValidateDoctorBookingResponse> responseObserver;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        validateScheduleUseCase = mock(ValidateScheduleUseCase.class);
        server = new DoctorServerGrpc(validateScheduleUseCase);
        responseObserver = mock(StreamObserver.class);
    }

    @Test
    void returnsMappedResponseAndCompletesOnce() {
        ValidateDoctorScheduleResult result = new ValidateDoctorScheduleResult(
                "Dr. Ada Lovelace",
                "Cardiology",
                new BigDecimal("125.50"),
                30,
                "ada@example.com"
        );
        when(validateScheduleUseCase.executeValidateScheduleUse(any())).thenReturn(result);

        server.validateDoctorBooking(validRequest(), responseObserver);

        ArgumentCaptor<ValidateDoctorBookingResponse> responseCaptor =
                ArgumentCaptor.forClass(ValidateDoctorBookingResponse.class);
        verify(responseObserver).onNext(responseCaptor.capture());
        verify(responseObserver).onCompleted();
        verify(responseObserver, never()).onError(any());
        ValidateDoctorBookingResponse response = responseCaptor.getValue();
        assertEquals("Dr. Ada Lovelace", response.getDoctorFullName());
        assertEquals("Cardiology", response.getSpecialtyName());
        assertEquals("125.50", response.getAppointmentPrice());
        assertEquals(30, response.getAppointmentDuration());
        assertEquals("ada@example.com", response.getDoctorEmail());

        ArgumentCaptor<ValidateDoctorScheduleCommand> commandCaptor =
                ArgumentCaptor.forClass(ValidateDoctorScheduleCommand.class);
        verify(validateScheduleUseCase).executeValidateScheduleUse(commandCaptor.capture());
        assertEquals(DOCTOR_ID, commandCaptor.getValue().doctorId());
        assertEquals(4, commandCaptor.getValue().specialtyId());
        assertEquals(LocalDateTime.parse(DATE_TIME), commandCaptor.getValue().dateTime());
    }

    @Test
    void rejectsInvalidDoctorUuidBeforeCallingUseCase() {
        ValidateDoctorBookingRequest request = validRequest().toBuilder()
                .setDoctorId("not-a-uuid")
                .build();

        server.validateDoctorBooking(request, responseObserver);

        assertError(Status.Code.INVALID_ARGUMENT, "doctor_id must be a valid UUID.");
        verifyNoInteractions(validateScheduleUseCase);
    }

    @Test
    void rejectsOutOfRangeSpecialtyIdBeforeCallingUseCase() {
        ValidateDoctorBookingRequest request = validRequest().toBuilder()
                .setSpecialtyId(0)
                .build();

        server.validateDoctorBooking(request, responseObserver);

        assertError(Status.Code.INVALID_ARGUMENT, "specialty_id must be greater than zero.");
        verifyNoInteractions(validateScheduleUseCase);
    }

    @Test
    void mapsScheduleValidationExceptionToInvalidArgument() {
        when(validateScheduleUseCase.executeValidateScheduleUse(any()))
                .thenThrow(new ValidateScheduleException("Doctor does not have schedule for this day"));

        server.validateDoctorBooking(validRequest(), responseObserver);

        assertError(Status.Code.INVALID_ARGUMENT, "Doctor does not have schedule for this day");
    }

    @Test
    void mapsEntityNotFoundToNotFound() {
        when(validateScheduleUseCase.executeValidateScheduleUse(any()))
                .thenThrow(new EntityNotFoundException("Doctor was not found"));

        server.validateDoctorBooking(validRequest(), responseObserver);

        assertError(Status.Code.NOT_FOUND, "Doctor was not found");
    }

    @Test
    void mapsIllegalArgumentToInvalidArgument() {
        when(validateScheduleUseCase.executeValidateScheduleUse(any()))
                .thenThrow(new IllegalArgumentException("Invalid appointment request"));

        server.validateDoctorBooking(validRequest(), responseObserver);

        assertError(Status.Code.INVALID_ARGUMENT, "Invalid appointment request");
    }

    @Test
    void preservesNotFoundStatusFromAuthService() {
        when(validateScheduleUseCase.executeValidateScheduleUse(any()))
                .thenThrow(Status.NOT_FOUND.withDescription("User not found").asRuntimeException());

        server.validateDoctorBooking(validRequest(), responseObserver);

        assertError(Status.Code.NOT_FOUND, "User not found");
    }

    @Test
    void preservesUnavailableStatusFromAuthService() {
        when(validateScheduleUseCase.executeValidateScheduleUse(any()))
                .thenThrow(Status.UNAVAILABLE.withDescription("Auth service unavailable").asRuntimeException());

        server.validateDoctorBooking(validRequest(), responseObserver);

        assertError(Status.Code.UNAVAILABLE, "Auth service unavailable");
    }

    @Test
    void masksInternalStatusFromAuthService() {
        when(validateScheduleUseCase.executeValidateScheduleUse(any()))
                .thenThrow(Status.INTERNAL.withDescription("database credentials leaked").asRuntimeException());

        server.validateDoctorBooking(validRequest(), responseObserver);

        assertError(Status.Code.INTERNAL,
                "An unexpected error occurred while validating the doctor's schedule.");
    }

    @Test
    void mapsOpenAuthCircuitBreakerToUnavailable() {
        CallNotPermittedException exception =
                CallNotPermittedException.createCallNotPermittedException(CircuitBreaker.ofDefaults("auth-service"));
        when(validateScheduleUseCase.executeValidateScheduleUse(any())).thenThrow(exception);

        server.validateDoctorBooking(validRequest(), responseObserver);

        assertError(Status.Code.UNAVAILABLE, "The authentication service is temporarily unavailable.");
    }

    @Test
    void mapsUnexpectedExceptionToInternalWithoutLeakingMessage() {
        when(validateScheduleUseCase.executeValidateScheduleUse(any()))
                .thenThrow(new RuntimeException("secret SQL details"));

        server.validateDoctorBooking(validRequest(), responseObserver);

        assertError(Status.Code.INTERNAL,
                "An unexpected error occurred while validating the doctor's schedule.");
        ArgumentCaptor<Throwable> errorCaptor = ArgumentCaptor.forClass(Throwable.class);
        verify(responseObserver).onError(errorCaptor.capture());
        assertFalse(Status.fromThrowable(errorCaptor.getValue()).getDescription().contains("secret SQL details"));
    }

    private void assertError(Status.Code expectedCode, String expectedDescription) {
        ArgumentCaptor<Throwable> errorCaptor = ArgumentCaptor.forClass(Throwable.class);
        verify(responseObserver).onError(errorCaptor.capture());
        Status actualStatus = Status.fromThrowable(errorCaptor.getValue());
        assertEquals(expectedCode, actualStatus.getCode());
        assertEquals(expectedDescription, actualStatus.getDescription());
        verify(responseObserver, never()).onNext(any());
        verify(responseObserver, never()).onCompleted();
    }

    private static ValidateDoctorBookingRequest validRequest() {
        return ValidateDoctorBookingRequest.newBuilder()
                .setDoctorId(DOCTOR_ID.toString())
                .setSpecialtyId(4)
                .setDateTime(DATE_TIME)
                .build();
    }
}
