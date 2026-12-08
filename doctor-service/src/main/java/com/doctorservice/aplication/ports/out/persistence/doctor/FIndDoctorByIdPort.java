package com.doctorservice.aplication.ports.out.persistence.doctor;

import com.doctorservice.aplication.dto.results.DoctorResult;

import java.util.UUID;

public interface FIndDoctorByIdPort {
    DoctorResult findDoctorById (UUID doctorId);
}
