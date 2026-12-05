package com.authservice.infrastructure.adapters.in.grpc;

import auth_service.AuthServiceGrpc;
import auth_service.SetUserPasswordRequest;
import com.authservice.aplication.port.in.SetUserPasswordUseCase;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;

import java.util.UUID;

@GrpcService
@Slf4j
@RequiredArgsConstructor
public class AuthGrpcServer extends AuthServiceGrpc.AuthServiceImplBase {

    private final SetUserPasswordUseCase setUserPasswordUseCase;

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
}