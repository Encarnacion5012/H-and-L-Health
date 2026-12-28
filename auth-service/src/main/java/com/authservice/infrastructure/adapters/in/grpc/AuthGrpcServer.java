package com.authservice.infrastructure.adapters.in.grpc;

import auth_service.AuthServiceGrpc;
import auth_service.CreateUserRequest;
import auth_service.CreateUserResponse;
import auth_service.GetUserEmailByAuthUserIdRequest;
import auth_service.GetUserEmailByAuthUserIdResponse;
import auth_service.SetUserPasswordRequest;
import com.authservice.aplication.dto.commands.CreateUserCommand;
import com.authservice.aplication.dto.results.UserResult;
import com.authservice.aplication.port.in.CreateUserFromOtherServicesUseCase;
import com.authservice.aplication.port.in.FindUserEmailByAuthUserIdUseCase;
import com.authservice.aplication.port.in.SetUserPasswordUseCase;
import com.authservice.domain.exception.DuplicatedResourceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.grpc.server.service.GrpcService;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

@GrpcService
@Slf4j
@RequiredArgsConstructor
public class AuthGrpcServer extends AuthServiceGrpc.AuthServiceImplBase {

    private final SetUserPasswordUseCase setUserPasswordUseCase;
    private final CreateUserFromOtherServicesUseCase createUserFromOtherServicesUseCase;
    private final FindUserEmailByAuthUserIdUseCase findUserEmailByAuthUserIdUseCase;
    private final Validator validator;
    private  final ObjectMapper objectMapper;

    @Override
    public void setUserPassword(SetUserPasswordRequest request, StreamObserver<Empty> responseObserver) {
        if (request == null) {
            log.warn("Received null SetUserPasswordRequest");
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Request payload cannot be null")
                    .asRuntimeException());
            return;
        }

        String rawUserId = request.getAuthUserId();
        String password = request.getPassword();

        log.info("gRPC request received to set password for authUserId={}", rawUserId);

        if (rawUserId.isBlank() || password.isBlank()) {
            log.warn("Invalid SetUserPasswordRequest: authUserId or password is blank");
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("auth_user_id and password are required")
                    .asRuntimeException());
            return;
        }

        final UUID authUserId;
        try {
            authUserId = UUID.fromString(rawUserId);
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid UUID format received in setUserPassword: authUserId={}", rawUserId);
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid auth_user_id UUID format")
                    .withCause(ex)
                    .asRuntimeException());
            return;
        }

        try {
            setUserPasswordUseCase.executeSetUserPasswordUseCase(authUserId, password);

            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();

            log.info("Password successfully updated via gRPC for authUserId={}", authUserId);

        } catch (EntityNotFoundException ex) {
            log.warn("User not found while setting password via gRPC for authUserId={}: {}", authUserId, ex.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(ex.getMessage())
                    .withCause(ex)
                    .asRuntimeException());

        } catch (IllegalArgumentException ex) {
            log.warn("Domain validation failed while setting password for authUserId={}: {}", authUserId, ex.getMessage());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(ex.getMessage())
                    .withCause(ex)
                    .asRuntimeException());

        } catch (IllegalStateException ex) {
            log.warn("Invalid user state while setting password for authUserId={}: {}", authUserId, ex.getMessage());
            responseObserver.onError(Status.FAILED_PRECONDITION
                    .withDescription(ex.getMessage())
                    .withCause(ex)
                    .asRuntimeException());

        } catch (Exception ex) {
            log.error("Unexpected internal error setting password via gRPC for authUserId={}", authUserId, ex);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("An unexpected internal error occurred while updating password")
                    .asRuntimeException());
        }
    }

    @Override
    public void createUser(CreateUserRequest request, StreamObserver<CreateUserResponse> responseObserver) {
        if (request == null) {
            log.warn("Received null CreateUserRequest");
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Request payload cannot be null")
                    .asRuntimeException());
            return;
        }

        String username = request.getUsername();
        String email = request.getEmail();
        String password = request.getPassword();
        List<Integer> roleIds = request.getRoleIdsList();

        log.info("gRPC request received to create user: username={}, email={}, roleIds={}",
                username, email, roleIds);

        try {
            String profilePhoto = request.getProfilePhoto().isBlank() ? null : request.getProfilePhoto();

            CreateUserCommand createUserCommand = new CreateUserCommand(
                    username,
                    email,
                    password,
                    new HashSet<>(roleIds),
                    profilePhoto
            );

            Set<ValidationError> validationErrors = toValidationErrors(validator.validate(createUserCommand));
            if (!validationErrors.isEmpty()) {
                sendInvalidArgument(responseObserver, validationErrors);
                return;
            }

            UserResult createUserResult = createUserFromOtherServicesUseCase.executeCreateUserFromOtherServices(createUserCommand);

            if (createUserResult == null || createUserResult.authUserId() == null) {
                log.error("CreateUserUseCase returned null result or authUserId for username={}", username);
                responseObserver.onError(Status.INTERNAL
                        .withDescription("User creation completed without a valid identifier")
                        .asRuntimeException());
                return;
            }

            CreateUserResponse response = CreateUserResponse.newBuilder()
                    .setAuthUserId(createUserResult.authUserId().toString())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("User successfully created via gRPC: authUserId={}, username={}",
                    createUserResult.authUserId(), username);

        } catch (DuplicatedResourceException ex) {
            log.warn("Duplicate {} rejected while creating auth user", ex.getField());
            sendStructuredError(
                    responseObserver,
                    Status.ALREADY_EXISTS,
                    "Resource already exists",
                    Set.of(new ValidationError(ex.getField(), ex.getMessage()))
            );

        } catch (DataIntegrityViolationException ex) {
            log.warn("Duplicate user or constraint violation via gRPC for username={}, email={}: {}",
                    username, email, ex.getMessage());
            sendStructuredError(
                    responseObserver,
                    Status.ALREADY_EXISTS,
                    "Username or email is already registered",
                    Set.of(new ValidationError("request", "Username or email is already registered"))
            );

        } catch (EntityNotFoundException ex) {
            log.warn("Referenced resource not found while creating user via gRPC for username={}: {}",
                    username, ex.getMessage());
            sendInvalidArgument(responseObserver, Set.of(new ValidationError(
                    "roleIds",
                    "One or more supplied role IDs do not exist"
            )));

        } catch (ConstraintViolationException ex) {
            sendInvalidArgument(responseObserver, toValidationErrors(ex.getConstraintViolations()));

        } catch (IllegalArgumentException ex) {
            log.warn("Validation failed while creating user via gRPC: {}", ex.getMessage());
            sendInvalidArgument(responseObserver, Set.of(new ValidationError(
                    validationField(ex.getMessage()),
                    ex.getMessage()
            )));

        } catch (Exception ex) {
            log.error("Unexpected internal error creating user via gRPC for username={}, email={}",
                    username, email, ex);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("An unexpected internal error occurred while creating user")
                    .asRuntimeException());
        }
    }

    @Override
    public void getUserEmailByAuthUserId(
            GetUserEmailByAuthUserIdRequest request,
            StreamObserver<GetUserEmailByAuthUserIdResponse> responseObserver
    ) {
        if (request == null || request.getAuthUserId().isBlank()) {
            log.warn("Invalid GetUserEmailByAuthUserIdRequest: authUserId is blank");
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("auth_user_id is required")
                    .asRuntimeException());
            return;
        }

        String rawAuthUserId = request.getAuthUserId();
        final UUID authUserId;
        try {
            authUserId = UUID.fromString(rawAuthUserId);
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid UUID format in GetUserEmailByAuthUserIdRequest");
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("auth_user_id must be a valid UUID")
                    .asRuntimeException());
            return;
        }

        try {
            String email = findUserEmailByAuthUserIdUseCase.executeFindUserEmailByAuthUserId(authUserId);
            GetUserEmailByAuthUserIdResponse response = GetUserEmailByAuthUserIdResponse.newBuilder()
                    .setEmail(email)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("Successfully retrieved email for authUserId={}", authUserId);
        } catch (EntityNotFoundException ex) {
            log.warn("User not found while retrieving email for authUserId={}", authUserId);
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("User not found for the supplied auth_user_id")
                    .asRuntimeException());
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid auth_user_id while retrieving user email: {}", ex.getMessage());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(ex.getMessage())
                    .asRuntimeException());
        } catch (Exception ex) {
            log.error("Unexpected error retrieving email for authUserId={}", authUserId, ex);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("An unexpected internal error occurred while retrieving user email")
                    .asRuntimeException());
        }
    }

    private void sendInvalidArgument(
            StreamObserver<CreateUserResponse> responseObserver,
            Set<ValidationError> errors
    ) {
        sendStructuredError(responseObserver, Status.INVALID_ARGUMENT, "Request validation failed", errors);
    }

    private void sendStructuredError(
            StreamObserver<CreateUserResponse> responseObserver,
            Status status,
            String message,
            Set<ValidationError> errors
    ) {
        log.warn("gRPC request validation failed with errors={}", errors);
        try {
            List<Map<String, String>> serializedErrors = errors.stream()
                    .map(error -> Map.of(
                            "field", error.field(),
                            "message", error.message()
                    ))
                    .toList();

            String description = objectMapper.writeValueAsString(Map.of(
                    "code", status.getCode().name(),
                    "message", message,
                    "errors", serializedErrors
            ));
            responseObserver.onError(status
                    .withDescription(description)
                    .asRuntimeException());
        } catch (JsonProcessingException ex) {
            log.error("Could not serialize gRPC validation errors", ex);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Could not encode request validation errors")
                    .asRuntimeException());
        }
    }

    private static Set<ValidationError> toValidationErrors(
            Set<? extends ConstraintViolation<?>> violations
    ) {
        Set<ValidationError> errors = new TreeSet<>();
        violations.forEach(violation -> errors.add(new ValidationError(
                violation.getPropertyPath().toString(),
                violation.getMessage()
        )));
        return errors;
    }

    private static String validationField(String message) {
        if (message == null) {
            return "request";
        }
        String lowerCaseMessage = message.toLowerCase();
        if (lowerCaseMessage.contains("email")) {
            return "email";
        }
        if (lowerCaseMessage.contains("username")) {
            return "username";
        }
        if (lowerCaseMessage.contains("password")) {
            return "password";
        }
        if (lowerCaseMessage.contains("role")) {
            return "roleIds";
        }
        return "request";
    }

    private record ValidationError(String field, String message) implements Comparable<ValidationError> {
        private ValidationError {
            field = (field == null || field.isBlank()) ? "request" : field;
            message = (message == null || message.isBlank()) ? "Invalid value" : message;
        }

        @Override
        public int compareTo(ValidationError other) {
            int fieldComparison = field.compareTo(other.field);
            return fieldComparison != 0 ? fieldComparison : message.compareTo(other.message);
        }
    }
}