package com.doctorservice.aplication.mapper;

import com.doctorservice.aplication.dto.commands.CreateDoctorCommand;
import com.doctorservice.aplication.dto.commands.CreateDoctorScheduleCommand;
import com.doctorservice.aplication.dto.commands.CreateDoctorSpecialtyCommand;
import com.doctorservice.domain.model.Doctor;
import com.doctorservice.domain.model.DoctorSchedule;
import com.doctorservice.domain.model.DoctorsSpecialty;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface DoctorAplicationMapper {
    DoctorSchedule toDoctorScheduleFromCreateDoctorScheduleCommand(CreateDoctorScheduleCommand command);

    DoctorsSpecialty toDoctorsSpecialtyFromCreateDoctorSpecialtyCommand(CreateDoctorSpecialtyCommand command);

    @Mapping(target = "authUserId", source = "authUserId")
    Doctor toDoctorFromCreateDoctorCommand(CreateDoctorCommand command, UUID authUserId);
}
