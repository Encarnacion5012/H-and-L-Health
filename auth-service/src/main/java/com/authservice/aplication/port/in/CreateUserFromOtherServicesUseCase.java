package com.authservice.aplication.port.in;

import com.authservice.aplication.dto.commands.CreateUserCommand;
import com.authservice.aplication.dto.results.UserResult;

public interface CreateUserFromOtherServicesUseCase {
    UserResult executeCreateUserFromOtherServices(CreateUserCommand command);
}
