package com.doctorservice.aplication.dto.commands;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateDoctorSpecialtyCommand(
        @NotNull(message = "Specialty Id cannot be null")
        int specialtyId,

         @NotNull(message = "AppointmentPrice cannot be null")
         BigDecimal appointmentPrice

) {
}
