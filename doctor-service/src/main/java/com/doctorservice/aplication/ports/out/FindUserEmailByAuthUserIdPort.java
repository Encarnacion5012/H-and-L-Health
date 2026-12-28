package com.doctorservice.aplication.ports.out;

import java.util.UUID;

public interface FindUserEmailByAuthUserIdPort {
    String getEmailByAuthUserId(UUID authUserId);
}
