package com.authservice.aplication.port.out.persistense.users;

import com.authservice.aplication.dto.results.UserResult;

import java.time.Instant;

public interface SendUserRegisteredEventPort {
    void sendUserRegisteredEvent(UserResult userResult, Instant createdAt);
}
