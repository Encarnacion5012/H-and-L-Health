package com.authservice.aplication.dto.commands;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record DoctorScheduleCommand(
        DayOfWeek dayOfWeek,

        LocalTime startTime,

        LocalTime endTime,


        int appointment_duration
) {
}
