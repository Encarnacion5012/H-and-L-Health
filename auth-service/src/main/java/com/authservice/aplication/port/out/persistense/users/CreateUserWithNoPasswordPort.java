package com.authservice.aplication.port.out.persistense.users;

import com.authservice.domain.model.User;

public interface CreateUserWithNoPasswordPort {
    void createUserWithNoPassword(User user);
}
