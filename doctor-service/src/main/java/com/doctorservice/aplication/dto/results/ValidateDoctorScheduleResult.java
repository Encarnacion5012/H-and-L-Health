package com.doctorservice.aplication.dto.results;

import java.math.BigDecimal;

public record ValidateDoctorScheduleResult(
        String doctorFullName,
        String specialtyName,
        BigDecimal appointmentPrice,
        int appointmentDuration,
        String email
) {
}
