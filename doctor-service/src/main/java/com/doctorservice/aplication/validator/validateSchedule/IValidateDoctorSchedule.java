package com.doctorservice.aplication.validator.validateSchedule;

import com.doctorservice.aplication.dto.commands.ValidateDoctorScheduleCommand;
import com.doctorservice.aplication.dto.results.SchedueleResult;

import java.util.List;
import java.util.Set;

public interface IValidateDoctorSchedule {
    SchedueleResult validateDoctorSchedule(List<SchedueleResult> schedueles, ValidateDoctorScheduleCommand validateCommand);
}
