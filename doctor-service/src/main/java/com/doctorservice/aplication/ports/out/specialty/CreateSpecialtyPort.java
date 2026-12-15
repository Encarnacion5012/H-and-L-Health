package com.doctorservice.aplication.ports.out.specialty;

import com.doctorservice.aplication.dto.commands.CreateSpecialtyCommand;

public interface CreateSpecialtyPort {
    void createSpecialty(CreateSpecialtyCommand createSpecialtyCommand);
}
