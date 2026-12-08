package com.doctorservice.aplication.dto.commands;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateDoctorCommand(

        @NotNull(message = "Auth user ID cannot be null")
        UUID authUserId,

        @NotBlank(message = "Personal ID is required")
        String personalId,

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters long")
        String password,

        String profilePhoto,

        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^\\+?[0-9. ()-]{7,25}$", message = "Invalid phone number format")
        String phoneNumber,

        @NotBlank(message = "License number is required")
        String licenseNumber,

        @Valid
        @NotEmpty(message = "At least one doctorSpecialty must be specified")
        List<CreateDoctorSpecialtyCommand> doctorsSpecialties,

        @Valid
        @NotEmpty(message = "At least one doctor schedule must be specified")
        List<CreateDoctorScheduleCommand> doctorSchedules,

        @NotNull(message = "Appointment price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Appointment price must be greater than zero")
        BigDecimal appointmentPrice
) {
}
