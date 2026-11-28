package com.authservice.aplication.port.out.persistense.users;

import java.util.UUID;

public interface ActivateUserPort {
    void activate(UUID userId);
}
