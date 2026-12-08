package com.doctorservice.aplication.ports.in.doctor;

import java.util.UUID;

public interface DesactivateUserUseCase {

    void executeDesactivateUser(UUID authUserId);
}
