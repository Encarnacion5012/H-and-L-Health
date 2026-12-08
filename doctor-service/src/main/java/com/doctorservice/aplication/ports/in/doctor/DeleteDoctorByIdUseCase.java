package com.doctorservice.aplication.ports.in.doctor;

import java.util.UUID;

public interface DeleteDoctorByIdUseCase {
    void executeDeleteDoctorById(UUID doctorId);
}
