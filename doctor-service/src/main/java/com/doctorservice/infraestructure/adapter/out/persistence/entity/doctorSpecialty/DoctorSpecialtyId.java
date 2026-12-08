package com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Embeddable
public class DoctorSpecialtyId implements Serializable {
    private UUID doctorId;
    private Integer specialtyId;
}
