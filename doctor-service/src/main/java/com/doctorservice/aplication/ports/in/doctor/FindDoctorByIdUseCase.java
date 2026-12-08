package com.doctorservice.aplication.ports.in.doctor;

import java.util.UUID;

public interface FindDoctorByIdUseCase {
    void executebFindDoctorById(UUID doctorId);
}
