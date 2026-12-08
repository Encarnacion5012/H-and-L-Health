package com.doctorservice.aplication.ports.in.doctor;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.PageResult;
import com.doctorservice.aplication.dto.results.SpecialtyResult;

public interface FindDoctorsBySpecialtyIdUseCase {
    PageResult<SpecialtyResult> executeFindBySpecialtyId(int specialtyId, PageQueryCommand pageQueryCommand);
}
