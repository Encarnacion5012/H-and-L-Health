package com.doctorservice.aplication.ports.in.doctor;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.DoctorResult;
import com.doctorservice.aplication.dto.results.PageResult;

public interface FindDoctorsBySpecialtyNameUseCase {
    PageResult<DoctorResult> executeFindDoctorBySpecialtyName(String specialtyName, PageQueryCommand pageQueryCommand);
}
