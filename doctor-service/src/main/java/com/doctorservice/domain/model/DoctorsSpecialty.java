package com.doctorservice.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class DoctorsSpecialty {
    private int specialtyId;
    private BigDecimal appointmentPrice;


    @Builder(toBuilder = true)
    public DoctorsSpecialty(int specialtyId, BigDecimal appointmentPrice) {
        this.specialtyId = specialtyId;
        this.appointmentPrice = verifyAppointmentPrice(appointmentPrice);
    }

    private BigDecimal verifyAppointmentPrice(BigDecimal appointmentPrice){

        if (appointmentPrice == null) {
            throw new IllegalArgumentException("appointmentPrice cannot be null");
        }

        if (appointmentPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("appointmentPrice cannot be negative");
        }

        return appointmentPrice;
    }
}
