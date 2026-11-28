package com.authservice.aplication.validator.fieldExist;

import com.authservice.aplication.port.out.persistense.users.ExistUserByEmailPort;
import com.authservice.domain.exception.DuplicatedResourceException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ValidateEmailExist implements ValidateFieldsExistence {
    private final ExistUserByEmailPort existUserByEmailPort;

    @Override
    public void validateFieldsExistence(String email, String username) {
        if (existUserByEmailPort.existByEmail(email)){
            throw new DuplicatedResourceException("email", "email already exists");
        }
    }
}
