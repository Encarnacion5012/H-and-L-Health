package com.authservice.aplication.port.out.persistense.users;

public interface ExistUserByEmailPort {
    boolean existByEmail(String email);
}
