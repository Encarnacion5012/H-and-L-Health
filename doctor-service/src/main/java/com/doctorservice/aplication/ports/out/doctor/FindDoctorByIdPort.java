package com.doctorservice.aplication.ports.out.doctor;

import com.doctorservice.aplication.dto.results.DoctorResult;

import java.util.UUID;

public interface FindDoctorByIdPort {
    DoctorResult findDoctorById (UUID doctorId);
}
