package com.authservice.aplication.validator.fieldExist;

import com.authservice.aplication.port.out.persistense.users.ExistUserByUsernamePort;
import com.authservice.domain.exception.DuplicatedResourceException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ValidateUsernameExist implements ValidateFieldsExistence {
    private final ExistUserByUsernamePort existUserByUsernamePort;

    @Override
    public void validateFieldsExistence(String email, String username) {
        if (existUserByUsernamePort.existByUsername(username)){
            throw new DuplicatedResourceException("username", "Username already exists");
        }

    }
}
