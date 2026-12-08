package com.doctorservice.infraestructure.adapter.out.persistence.entity;

import com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty.DoctorSpecialtyEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor


@Entity
@Table(name = "doctors")
public class DoctorEntity {
    @Id
    @Column(name = "doctor_id")
    private UUID doctorId;

    @Column(name = "auth_user_id")
    private UUID authUserId;

    @Column(name = "personal_id")
    private String personalId;

    private String name;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "phone_number")
    private String phoneNumber;

    @OneToMany(mappedBy = "doctor", fetch = FetchType.LAZY)
    private List<DoctorSpecialtyEntity> doctorSpecialties;


    @OneToMany(mappedBy = "doctor", fetch = FetchType.LAZY)
    private List<DoctorScheduleEntity> doctorSchedules;

    private boolean active;


    public void addSpecialityHelper(SpecialtyEntity specialty, BigDecimal appointmentPrice){
        DoctorSpecialtyEntity doctorSpecialtyEntity = new DoctorSpecialtyEntity();
        doctorSpecialtyEntity.setDoctor(this);
        doctorSpecialtyEntity.setSpecialty(specialty);
        doctorSpecialtyEntity.setAppointmentPrice(appointmentPrice);

        doctorSpecialties.add(doctorSpecialtyEntity);

    }

    public void addScheduleHelper(DoctorScheduleEntity schedule){
        schedule.setDoctor(this);
        doctorSchedules.add(schedule);

    }

}
