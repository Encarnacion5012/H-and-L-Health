package com.authservice.aplication.port.out.persistense.users;

import java.util.Optional;
import java.util.UUID;

public interface FindUserEmailByAuthUserIdPort {
    Optional<String> findEmailByAuthUserId(UUID authUserId);
}
