package com.doctorservice.aplication.ports.in.doctor;

import java.util.UUID;

public interface DesactivateDoctorUseCase {

    void executeDesactivateUser(UUID authUserId);
}
