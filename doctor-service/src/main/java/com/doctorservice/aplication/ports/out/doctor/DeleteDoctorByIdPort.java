package com.doctorservice.aplication.ports.out.doctor;

import java.util.UUID;

public interface DeleteDoctorByIdPort {
    void deleteDoctorById(UUID doctorId);
}
