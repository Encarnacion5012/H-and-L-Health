package com.doctorservice.aplication.ports.out.specialty;

import com.doctorservice.aplication.dto.commands.CreateSpecialtyCommand;
import com.doctorservice.domain.model.Specialty;

public interface CreateSpecialtyPort {
    void createSpecialty(Specialty specialty);
}
