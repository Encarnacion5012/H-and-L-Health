package com.doctorservice.aplication.ports.out.persistence.doctor;

import java.util.UUID;

public interface DeleteDoctorByIdPort {
    void createDoctorById(UUID doctorId);
}
