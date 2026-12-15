package com.doctorservice.aplication.ports.out.doctor;

import com.doctorservice.domain.model.Doctor;

public interface CreateDoctorPort {
    void createDoctor(Doctor doctor);
}
