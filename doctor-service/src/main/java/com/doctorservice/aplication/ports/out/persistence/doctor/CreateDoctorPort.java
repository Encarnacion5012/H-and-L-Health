package com.doctorservice.aplication.ports.out.persistence.doctor;

import com.doctorservice.domain.model.Doctor;

public interface CreateDoctorPort {
    void createDoctor(Doctor doctor);
}
