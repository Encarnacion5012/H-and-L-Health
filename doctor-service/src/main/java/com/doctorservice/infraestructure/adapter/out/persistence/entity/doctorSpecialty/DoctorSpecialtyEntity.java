package com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty;

import com.doctorservice.infraestructure.adapter.out.persistence.entity.DoctorEntity;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.SpecialtyEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name = "doctors_specialties")
public class DoctorSpecialtyEntity {

    @EmbeddedId
    private DoctorSpecialtyId doctorSpecialtyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("doctorId")
    @JoinColumn(name = "doctor_id")
    private DoctorEntity doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("specialtyId")
    @JoinColumn(name = "specialty_id")
    private SpecialtyEntity specialty;

    @Column(name = "appointment_price")
    private BigDecimal appointmentPrice;

}
