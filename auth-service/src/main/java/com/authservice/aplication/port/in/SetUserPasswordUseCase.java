package com.authservice.aplication.port.in;

import java.util.UUID;

public interface SetUserPasswordUseCase {
    void executeSetUserPasswordUseCase(UUID authUserId, String password);
}
