package com.doctorservice.aplication.ports.in.doctor;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.DoctorResult;
import com.doctorservice.aplication.dto.results.PageResult;
import com.doctorservice.aplication.dto.results.SpecialtyResultForDoctorResult;

public interface FindDoctorsBySpecialtyIdUseCase {
    PageResult<DoctorResult> executeFindBySpecialtyId(int specialtyId, PageQueryCommand pageQueryCommand);
}
