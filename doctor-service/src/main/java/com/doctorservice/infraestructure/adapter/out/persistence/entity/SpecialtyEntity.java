package com.doctorservice.infraestructure.adapter.out.persistence.entity;

import com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty.DoctorSpecialtyEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name = "specialties")
public class SpecialtyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specialty_id")
    private Integer specialtyId;

    @Column(name = "specialty_name")
    private String specialtyName;

    private String description;

    @OneToMany(mappedBy = "specialty", fetch = FetchType.LAZY)
    private List<DoctorSpecialtyEntity> doctorSpecialties;

}
