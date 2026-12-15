package com.authservice.aplication.port.in;

import com.authservice.aplication.dto.commands.CreateUserCommand;
import com.authservice.aplication.dto.results.UserResult;

public interface CreateUserUseCase {
    UserResult executeCreateUserUseCase(CreateUserCommand command);
}
