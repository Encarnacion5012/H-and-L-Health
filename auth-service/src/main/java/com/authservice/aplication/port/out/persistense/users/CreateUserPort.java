package com.authservice.aplication.port.out.persistense.users;

import com.authservice.aplication.dto.results.UserResult;
import com.authservice.domain.model.User;

public interface CreateUserPort {
    UserResult createUser(User user, String encryptedPassword);
}
