package com.authservice.aplication.port.in;


import com.authservice.aplication.dto.commands.UpdateUserCommand;

import java.util.UUID;

public interface UpdateUserUseCase {
    void executeUpdateUser(UUID authUserId, UpdateUserCommand command);
}
