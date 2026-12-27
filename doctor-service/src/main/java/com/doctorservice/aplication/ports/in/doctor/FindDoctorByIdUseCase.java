package com.doctorservice.aplication.ports.in.doctor;

import com.doctorservice.aplication.dto.results.DoctorResult;

import java.util.UUID;

public interface FindDoctorByIdUseCase {
    DoctorResult executebFindDoctorById(UUID doctorId);
}
