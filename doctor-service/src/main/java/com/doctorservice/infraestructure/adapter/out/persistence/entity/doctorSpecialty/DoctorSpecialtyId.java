package com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode

@Embeddable
public class DoctorSpecialtyId implements Serializable {
    private UUID doctorId;
    private Integer specialtyId;
}
