package com.authservice.aplication.port.out.persistense.users;

import com.authservice.aplication.dto.commands.UpdateUserCommand;

import java.util.UUID;

public interface UpdateUserPort {
    void updateUser(String encryptedPassword,UUID authUserId, UpdateUserCommand command);
}
