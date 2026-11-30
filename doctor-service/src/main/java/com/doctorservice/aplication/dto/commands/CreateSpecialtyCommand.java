package com.doctorservice.aplication.dto.commands;

import jakarta.validation.constraints.NotBlank;

public record CreateSpecialtyCommand(

        @NotBlank(message = "Specialty cannot be blank")
         String specialtyName,
         String description
) {
}
