package com.doctorservice.infraestructure.adapter.out.grpc;

import auth_service.AuthServiceGrpc;
import auth_service.CreateUserRequest;
import auth_service.CreateUserResponse;
import auth_service.GetUserEmailByAuthUserIdRequest;
import auth_service.GetUserEmailByAuthUserIdResponse;
import com.doctorservice.aplication.ports.out.FindUserEmailByAuthUserIdPort;
import com.doctorservice.aplication.ports.out.user.CreateAuthUserPort;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceGrpcClient implements CreateAuthUserPort, FindUserEmailByAuthUserIdPort {

    private final AuthServiceGrpc.AuthServiceBlockingStub authServiceBlockingStub;
    private final CircuitBreaker circuitBreaker;

    @Value("${app.auth-service.grpc.timeout-seconds:3}")
    private int timeoutSeconds;

    @Override
    public String createAuthUser(String username, String email, String password, List<Integer> roleIds, String profilePhoto) {
        requireText(username, "username");
        requireText(email, "email");
        requireText(password, "password");

        CreateUserRequest.Builder requestBuilder = CreateUserRequest.newBuilder()
                .setUsername(username)
                .setEmail(email)
                .setPassword(password)
                .addAllRoleIds(roleIds != null ? roleIds : List.of());
        if (profilePhoto != null && !profilePhoto.isBlank()) {
            requestBuilder.setProfilePhoto(profilePhoto);
        }
        CreateUserRequest request = requestBuilder.build();

        log.info("Creating auth user through gRPC");
        try {
            return circuitBreaker.executeSupplier(() -> {
                CreateUserResponse response = authServiceBlockingStub
                        .withDeadlineAfter(timeoutSeconds, TimeUnit.SECONDS)
                        .createUser(request);
                if (response == null || response.getAuthUserId() == null || response.getAuthUserId().isBlank()) {
                    throw new IllegalStateException("Auth service returned an empty user identifier");
                }
                return response.getAuthUserId();
            });
        } catch (CallNotPermittedException ex) {
            log.warn("Auth service circuit breaker is open; gRPC request was rejected");
            throw ex;
        } catch (StatusRuntimeException ex) {
            log.error("Auth service gRPC request failed with status {}", ex.getStatus().getCode());
            throw ex;
        } catch (RuntimeException ex) {
            log.error("Auth service gRPC request failed with {}", ex.getClass().getSimpleName());
            throw ex;
        }
    }

    @Override
    public String getEmailByAuthUserId(UUID authUserId) {
        if (authUserId == null) {
            throw new IllegalArgumentException("authUserId must not be null");
        }

        GetUserEmailByAuthUserIdRequest request = GetUserEmailByAuthUserIdRequest.newBuilder()
                .setAuthUserId(authUserId.toString())
                .build();

        log.info("Retrieving user email from auth service");
        try {
            return circuitBreaker.executeSupplier(() -> {
                GetUserEmailByAuthUserIdResponse response = authServiceBlockingStub
                        .withDeadlineAfter(timeoutSeconds, TimeUnit.SECONDS)
                        .getUserEmailByAuthUserId(request);
                if (response == null || response.getEmail() == null || response.getEmail().isBlank()) {
                    throw new IllegalStateException("Auth service returned an empty user email");
                }
                return response.getEmail();
            });
        } catch (CallNotPermittedException ex) {
            log.warn("Auth service circuit breaker is open; email lookup was rejected");
            throw ex;
        } catch (StatusRuntimeException ex) {
            log.error("Auth service email lookup failed with status {}", ex.getStatus().getCode());
            throw ex;
        } catch (RuntimeException ex) {
            log.error("Auth service email lookup failed with {}", ex.getClass().getSimpleName());
            throw ex;
        }
    }

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            log.warn("Auth user creation request is missing required field {}", fieldName);
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
    }
}
