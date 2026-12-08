package com.doctorservice.aplication.ports.out.persistence.doctor;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.DoctorResult;
import com.doctorservice.aplication.dto.results.PageResult;

public interface FindAllDoctorsPort {
    PageResult<DoctorResult> findAllDoctor(PageQueryCommand pageQueryCommand);
}
