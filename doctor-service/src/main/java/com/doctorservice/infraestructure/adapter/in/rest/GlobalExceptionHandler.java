package com.doctorservice.infraestructure.adapter.in.rest;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import com.doctorservice.domain.exception.ValidateScheduleException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.Instant;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @ExceptionHandler(CallNotPermittedException.class)
    public ProblemDetail handleCircuitBreakerOpen(CallNotPermittedException ex) {
        log.warn("Request rejected because the auth service circuit breaker is open");
        return problem(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Auth service unavailable",
                "The auth service is temporarily unavailable. Please try again later."
        );
    }

    @ExceptionHandler(StatusRuntimeException.class)
    public ProblemDetail handleGrpcFailure(StatusRuntimeException ex) {
        Status.Code code = ex.getStatus().getCode();
        HttpStatus status = switch (code) {
            case ALREADY_EXISTS, FAILED_PRECONDITION -> HttpStatus.CONFLICT;
            case INVALID_ARGUMENT -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
            case PERMISSION_DENIED -> HttpStatus.FORBIDDEN;
            case UNAVAILABLE, DEADLINE_EXCEEDED -> HttpStatus.SERVICE_UNAVAILABLE;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        if (status.is4xxClientError()) {
            return structuredGrpcError(ex, status, titleFor(code));
        }

        String detail = status.is5xxServerError()
                ? "An unexpected error occurred while communicating with the auth service."
                : "The auth service could not process the request.";

        if (status.is5xxServerError()) {
            log.error("Auth service gRPC request failed with status {}", code);
        } else {
            log.warn("Auth service gRPC request was rejected with status {}", code);
        }
        return problem(status, "Auth service request failed", detail);
    }

    private ProblemDetail structuredGrpcError(
            StatusRuntimeException exception,
            HttpStatus httpStatus,
            String title
    ) {
        String description = exception.getStatus().getDescription();
        String fallbackDetail = description == null || description.isBlank()
                ? "The auth service could not process the request."
                : description;
        if (description == null || description.isBlank()) {
            return problem(httpStatus, title, fallbackDetail);
        }
        try {
            GrpcErrorPayload payload = objectMapper.readValue(description, GrpcErrorPayload.class);
            String detail = payload.message() == null || payload.message().isBlank()
                    ? fallbackDetail
                    : payload.message();
            ProblemDetail problem = problem(httpStatus, title, detail);
            List<FieldError> errors = payload.errors() == null
                    ? List.of()
                    : payload.errors().stream()
                            .filter(error -> error != null
                                    && error.field() != null && !error.field().isBlank()
                                    && error.message() != null && !error.message().isBlank())
                            .toList();
            if (!errors.isEmpty()) {
                problem.setProperty("errors", errors);
            } else if (payload.field() != null && !payload.field().isBlank()) {
                problem.setProperty("field", payload.field());
            }
            return problem;
        } catch (JacksonException parseException) {
            log.warn("Auth service returned an unstructured {} response", exception.getStatus().getCode());
            return problem(httpStatus, title, fallbackDetail);
        }
    }

    private static String titleFor(Status.Code code) {
        return switch (code) {
            case ALREADY_EXISTS -> "Duplicated resource";
            case INVALID_ARGUMENT -> "Invalid auth user request";
            default -> "Auth service request failed";
        };
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleInvalidArgument(IllegalArgumentException ex) {
        log.warn("Invalid doctor request: {}", ex.getMessage());
        return problem(HttpStatus.BAD_REQUEST, "Invalid request", ex.getMessage());
    }

    @ExceptionHandler(ValidateScheduleException.class)
    public ProblemDetail handleValidateSchedule(ValidateScheduleException ex) {
        log.warn("Doctor schedule validation failed: {}", ex.getMessage());
        String detail = ex.getMessage() == null || ex.getMessage().isBlank()
                ? "The requested appointment time is outside the doctor's schedule."
                : ex.getMessage();
        return problem(HttpStatus.BAD_REQUEST, "Invalid doctor schedule", detail);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.warn("Doctor creation violated a database constraint", ex);
        return problem(HttpStatus.CONFLICT, "Duplicate doctor data", "A doctor with the supplied unique data already exists.");
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleEntityNotFound(EntityNotFoundException ex) {
        log.warn("Requested entity was not found: {}", ex.getMessage());
        String detail = ex.getMessage() == null || ex.getMessage().isBlank()
                ? "The requested resource was not found."
                : ex.getMessage();
        return problem(HttpStatus.NOT_FOUND, "Resource not found", detail);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {
        log.error("Unexpected error while processing request", ex);
        return problem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred."
        );
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("https://klhealth.do/errors/doctor-service"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    private record GrpcErrorPayload(String message, String field, List<FieldError> errors) {
    }

    private record FieldError(String field, String message) {
    }
}
