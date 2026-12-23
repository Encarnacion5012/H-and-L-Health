package com.doctorservice.infraestructure.adapter.in.rest;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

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
            case UNAVAILABLE, DEADLINE_EXCEEDED -> HttpStatus.SERVICE_UNAVAILABLE;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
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

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("https://klhealth.do/errors/auth-service"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
