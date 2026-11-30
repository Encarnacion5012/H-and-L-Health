package com.doctorservice.aplication.dto.commands;

import java.util.List;
import java.util.UUID;

public record CreateDoctorCommand(

        UUID authUserId,
        String personalId,
        String name,
        String lastName,
        String phoneNumber,
        String licenseNumber,
        List<CreateDoctorSpecialtyCommand> doctorSpecialtys,
        List<CreateDoctorScheduleCommand> doctorSchedules
) {
}
