package com.authservice.aplication.port.in;


import java.util.UUID;

public interface CompensationDeleteUserUseCase {
     void deleteUser(UUID authUserId);
}
