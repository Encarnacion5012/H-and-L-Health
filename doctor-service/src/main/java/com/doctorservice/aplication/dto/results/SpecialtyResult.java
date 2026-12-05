package com.doctorservice.aplication.dto.results;

import java.math.BigDecimal;

public record SpecialtyResult(
        int specialtyId,
        String specialtyName,
        BigDecimal appointmentPrice
) {
}
