package com.authservice.aplication.port.out.persistense.users;

import java.util.UUID;

public interface DeleteUserPort {
    void executeDeleteUser(UUID authUserId);
}
