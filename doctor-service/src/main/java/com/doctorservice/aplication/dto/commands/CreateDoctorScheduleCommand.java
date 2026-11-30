package com.doctorservice.aplication.dto.commands;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record CreateDoctorScheduleCommand(
        @NotNull(message = "Day of week cannot be null")
        DayOfWeek dayOfWeek,
        @NotNull(message = "Start time cannot be null")
        LocalTime startTime,
        @NotNull(message = "End time cannot be null")
        LocalTime endTime,

        @NotNull(message = "Appointment duration cannot be null")
        @Positive(message = "Appointment duration must be greater than 0")
        int appointment_duration
) {
}
