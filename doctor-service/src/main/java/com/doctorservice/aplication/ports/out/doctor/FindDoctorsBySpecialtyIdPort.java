package com.doctorservice.aplication.ports.out.doctor;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.DoctorResult;
import com.doctorservice.aplication.dto.results.PageResult;

public interface FindDoctorsBySpecialtyIdPort {
    PageResult<DoctorResult> findDoctorBySpecialtyId (Integer specialtyId, PageQueryCommand pageQueryCommand);
}
