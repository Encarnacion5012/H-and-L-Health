package com.authservice.aplication.port.out.persistense.users;

public interface ExistUserByUsernamePort {
    boolean existByUsername(String username);
}
