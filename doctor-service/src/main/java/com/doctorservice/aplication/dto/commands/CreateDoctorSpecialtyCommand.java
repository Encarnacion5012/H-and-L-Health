package com.doctorservice.aplication.dto.commands;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateDoctorSpecialtyCommand(
        @NotNull(message = "Specialty Id cannot be null")
        int specialtyId,

        @NotNull(message = "Appointment price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Appointment price must be greater than zero")
         BigDecimal appointmentPrice

) {
}
