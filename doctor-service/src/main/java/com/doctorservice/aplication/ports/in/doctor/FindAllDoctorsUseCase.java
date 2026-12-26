package com.doctorservice.aplication.ports.in.doctor;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.DoctorResult;
import com.doctorservice.aplication.dto.results.PageResult;
import org.springframework.data.domain.PageRequest;

public interface FindAllDoctorsUseCase {
    PageResult<DoctorResult> executeFindAllDoctors(PageQueryCommand pageQueryCommand);
}
