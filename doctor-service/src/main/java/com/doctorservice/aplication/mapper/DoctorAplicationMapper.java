package com.doctorservice.aplication.mapper;

import com.doctorservice.aplication.dto.commands.CreateDoctorCommand;
import com.doctorservice.aplication.dto.commands.CreateDoctorScheduleCommand;
import com.doctorservice.aplication.dto.commands.CreateDoctorSpecialtyCommand;
import com.doctorservice.domain.model.Doctor;
import com.doctorservice.domain.model.DoctorSchedule;
import com.doctorservice.domain.model.DoctorsSpecialty;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DoctorAplicationMapper {
    DoctorSchedule toDoctorScheduleFromCreateDoctorScheduleCommand(CreateDoctorScheduleCommand command);

    DoctorsSpecialty toDoctorsSpecialtyFromCreateDoctorSpecialtyCommand(CreateDoctorSpecialtyCommand command);

    Doctor toDoctorFromCreateDoctorCommand(CreateDoctorCommand command);
}
