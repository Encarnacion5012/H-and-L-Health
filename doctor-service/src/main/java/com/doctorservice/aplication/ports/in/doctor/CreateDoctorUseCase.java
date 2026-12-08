package com.doctorservice.aplication.ports.in.doctor;

import com.doctorservice.aplication.dto.commands.CreateDoctorCommand;

public interface CreateDoctorUseCase {
    void executeCreateDoctor(CreateDoctorCommand command);
}
