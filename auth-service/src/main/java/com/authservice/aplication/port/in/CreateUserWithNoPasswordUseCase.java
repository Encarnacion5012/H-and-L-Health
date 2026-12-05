package com.authservice.aplication.port.in;

import com.authservice.aplication.dto.commands.CreateUserWithNoPasswordCommand;

public interface CreateUserWithNoPasswordUseCase {
    void excuteCreateUserWithNoPassword(CreateUserWithNoPasswordCommand command);
}
