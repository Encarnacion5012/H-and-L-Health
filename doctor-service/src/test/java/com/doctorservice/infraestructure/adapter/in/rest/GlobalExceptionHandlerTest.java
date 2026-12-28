package com.doctorservice.infraestructure.adapter.in.rest;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import jakarta.persistence.EntityNotFoundException;
import com.doctorservice.domain.exception.ValidateScheduleException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler =
            new GlobalExceptionHandler(new ObjectMapper());

    @Test
    void mapsGrpcConflictErrorsToStandardJavaListWithoutDuplicatingField() throws ReflectiveOperationException {
        StatusRuntimeException exception = Status.ALREADY_EXISTS
                .withDescription("""
                        {"message":"Resource already exists","errors":[{"field":"email","message":"email already exists"}]}
                        """)
                .asRuntimeException();

        ProblemDetail problem = exceptionHandler.handleGrpcFailure(exception);

        assertEquals(HttpStatus.CONFLICT.value(), problem.getStatus());
        assertEquals("Resource already exists", problem.getDetail());
        assertFalse(problem.getProperties().containsKey("field"));

        List<?> errors = assertInstanceOf(List.class, problem.getProperties().get("errors"));
        assertEquals(1, errors.size());
        Object error = errors.getFirst();
        var fieldAccessor = error.getClass().getDeclaredMethod("field");
        var messageAccessor = error.getClass().getDeclaredMethod("message");
        fieldAccessor.setAccessible(true);
        messageAccessor.setAccessible(true);
        assertEquals("email", fieldAccessor.invoke(error));
        assertEquals("email already exists", messageAccessor.invoke(error));
        assertEquals(
                "[{\"field\":\"email\",\"message\":\"email already exists\"}]",
                new ObjectMapper().writeValueAsString(errors)
        );
    }

    @Test
    void mapsGrpcValidationErrorsToBadRequest() {
        StatusRuntimeException exception = Status.INVALID_ARGUMENT
                .withDescription("""
                        {"message":"Request validation failed","errors":[{"field":"password","message":"Password is too weak"}]}
                        """)
                .asRuntimeException();

        ProblemDetail problem = exceptionHandler.handleGrpcFailure(exception);

        assertEquals(HttpStatus.BAD_REQUEST.value(), problem.getStatus());
        assertEquals("Request validation failed", problem.getDetail());
        assertInstanceOf(List.class, problem.getProperties().get("errors"));
    }

    @Test
    void doesNotAddErrorsPropertyForPlainTextDescription() {
        StatusRuntimeException exception = Status.ALREADY_EXISTS
                .withDescription("email already exists")
                .asRuntimeException();

        ProblemDetail problem = exceptionHandler.handleGrpcFailure(exception);

        assertEquals("email already exists", problem.getDetail());
        assertFalse(problem.getProperties().containsKey("errors"));
    }

    @Test
    void mapsEntityNotFoundToNotFound() {
        ProblemDetail problem = exceptionHandler.handleEntityNotFound(
                new EntityNotFoundException("Doctor with id 123 not found")
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), problem.getStatus());
        assertEquals("Resource not found", problem.getTitle());
        assertEquals("Doctor with id 123 not found", problem.getDetail());
    }

    @Test
    void mapsScheduleValidationExceptionToBadRequestProblemDetail() {
        ProblemDetail problem = exceptionHandler.handleValidateSchedule(
                new ValidateScheduleException("Doctor does not have schedule for this day")
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), problem.getStatus());
        assertEquals("Invalid doctor schedule", problem.getTitle());
        assertEquals("Doctor does not have schedule for this day", problem.getDetail());
    }

    @Test
    void mapsGrpcNotFoundToNotFoundProblemDetail() {
        StatusRuntimeException exception = Status.NOT_FOUND
                .withDescription("User not found for the supplied auth_user_id")
                .asRuntimeException();

        ProblemDetail problem = exceptionHandler.handleGrpcFailure(exception);

        assertEquals(HttpStatus.NOT_FOUND.value(), problem.getStatus());
        assertEquals("Auth service request failed", problem.getTitle());
        assertEquals("User not found for the supplied auth_user_id", problem.getDetail());
    }
}
