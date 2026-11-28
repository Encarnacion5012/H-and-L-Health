package com.authservice.aplication.port.out.persistense.users;


import java.util.UUID;

public interface DesactivateUserPort {
    void desactivate(UUID userId);
}
