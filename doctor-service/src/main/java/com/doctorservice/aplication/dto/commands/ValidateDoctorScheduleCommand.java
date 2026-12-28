package com.doctorservice.aplication.dto.commands;

import com.google.type.DateTime;

import java.time.LocalDateTime;
import java.util.UUID;

public record ValidateDoctorScheduleCommand(
        UUID doctorId,
        int specialtyId,
        LocalDateTime dateTime
) {
}
