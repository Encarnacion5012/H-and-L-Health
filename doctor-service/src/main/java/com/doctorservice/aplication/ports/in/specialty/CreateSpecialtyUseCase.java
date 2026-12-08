package com.doctorservice.aplication.ports.in.specialty;

import com.doctorservice.aplication.dto.commands.CreateSpecialtyCommand;

public interface CreateSpecialtyUseCase {
    void executeCreateSpecialty(CreateSpecialtyCommand command);
}
