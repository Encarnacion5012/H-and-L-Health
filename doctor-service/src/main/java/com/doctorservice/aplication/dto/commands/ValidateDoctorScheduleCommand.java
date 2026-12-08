package com.doctorservice.aplication.dto.commands;

import com.google.type.DateTime;

import java.util.UUID;

public record ValidateDoctorScheduleCommand(
        UUID doctorId,
        int specialtyId,
        DateTime dateTime
) {
}
