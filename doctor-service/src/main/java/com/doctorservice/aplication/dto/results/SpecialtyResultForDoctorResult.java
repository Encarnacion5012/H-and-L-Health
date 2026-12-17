package com.doctorservice.aplication.dto.results;

import java.math.BigDecimal;

public record SpecialtyResultForDoctorResult(
        int specialtyId,
        String specialtyName,
        BigDecimal appointmentPrice
) {
}
