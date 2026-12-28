package com.authservice.aplication.port.in;

import java.util.UUID;

public interface FindUserEmailByAuthUserIdUseCase {
    String executeFindUserEmailByAuthUserId(UUID authUserId);
}
