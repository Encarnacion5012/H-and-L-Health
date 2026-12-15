package com.authservice.infrastructure.adapters.in.grpc;

import auth_service.AuthServiceGrpc;
import auth_service.CreateUserRequest;
import auth_service.CreateUserResponse;
import auth_service.SetUserPasswordRequest;
import com.authservice.aplication.dto.commands.CreateUserCommand;
import com.authservice.aplication.dto.results.UserResult;
import com.authservice.aplication.port.in.CreateUserFromOtherServicesUseCase;
import com.authservice.aplication.port.in.SetUserPasswordUseCase;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.grpc.server.service.GrpcService;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@GrpcService
@Slf4j
@RequiredArgsConstructor
public class AuthGrpcServer extends AuthServiceGrpc.AuthServiceImplBase {

    private final SetUserPasswordUseCase setUserPasswordUseCase;
    private final CreateUserFromOtherServicesUseCase createUserFromOtherServicesUseCase;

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

        if (username.isBlank() || email.isBlank() || password.isBlank() || roleIds.isEmpty()) {
            log.warn("Invalid CreateUserRequest for username={}: missing required fields", username);
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("username, email, password, and at least one role_id are required")
                    .asRuntimeException());
            return;
        }

        try {
            String profilePhoto = request.getProfilePhoto().isBlank() ? null : request.getProfilePhoto();

            CreateUserCommand createUserCommand = new CreateUserCommand(
                    username,
                    email,
                    password,
                    new HashSet<>(roleIds),
                    profilePhoto
            );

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

        } catch (DataIntegrityViolationException ex) {
            log.warn("Duplicate user or constraint violation via gRPC for username={}, email={}: {}",
                    username, email, ex.getMessage());
            responseObserver.onError(Status.ALREADY_EXISTS
                    .withDescription("Username or email is already registered")
                    .withCause(ex)
                    .asRuntimeException());

        } catch (EntityNotFoundException ex) {
            log.warn("Referenced resource not found while creating user via gRPC for username={}: {}",
                    username, ex.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(ex.getMessage())
                    .withCause(ex)
                    .asRuntimeException());

        } catch (IllegalArgumentException | ConstraintViolationException ex) {
            log.warn("Validation failed while creating user via gRPC for username={}: {}",
                    username, ex.getMessage());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(ex.getMessage())
                    .withCause(ex)
                    .asRuntimeException());

        } catch (Exception ex) {
            log.error("Unexpected internal error creating user via gRPC for username={}, email={}",
                    username, email, ex);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("An unexpected internal error occurred while creating user")
                    .asRuntimeException());
        }
    }
}