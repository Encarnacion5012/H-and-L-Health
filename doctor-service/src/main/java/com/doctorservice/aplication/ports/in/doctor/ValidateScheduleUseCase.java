package com.doctorservice.aplication.ports.in.doctor;

import com.doctorservice.aplication.dto.commands.ValidateDoctorScheduleCommand;
import com.doctorservice.aplication.dto.results.ValidateDoctorScheduleResult;

public interface ValidateScheduleUseCase {
    ValidateDoctorScheduleResult executeValidateScheduleUse(ValidateDoctorScheduleCommand command);
}
