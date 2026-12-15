package com.doctorservice.infraestructure.adapter.out.persistence.entity;

import com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty.DoctorSpecialtyEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    private List<DoctorSpecialtyEntity> doctorSpecialties = new ArrayList<>();


    @OneToMany(mappedBy = "doctor", fetch = FetchType.LAZY)
    private List<DoctorScheduleEntity> doctorSchedules = new ArrayList<>();

    private boolean active;


    public void addSpecialityHelper(SpecialtyEntity specialty, BigDecimal appointmentPrice) {
        Objects.requireNonNull(specialty, "specialty cannot be null");
        Objects.requireNonNull(appointmentPrice, "appointmentPrice cannot be null");

        if (appointmentPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("appointmentPrice cannot be negative");
        }

        if (doctorSpecialties == null) {
            doctorSpecialties = new ArrayList<>();
        }

        boolean alreadyAdded = doctorSpecialties.stream()
                .filter(Objects::nonNull)
                .map(DoctorSpecialtyEntity::getSpecialty)
                .filter(Objects::nonNull)
                .anyMatch(existingSpecialty -> existingSpecialty == specialty
                        || (existingSpecialty.getSpecialtyId() != null
                        && existingSpecialty.getSpecialtyId().equals(specialty.getSpecialtyId())));

        if (alreadyAdded) {
            return;
        }

        DoctorSpecialtyEntity doctorSpecialtyEntity = new DoctorSpecialtyEntity();
        doctorSpecialtyEntity.setDoctor(this);
        doctorSpecialtyEntity.setSpecialty(specialty);
        doctorSpecialtyEntity.setAppointmentPrice(appointmentPrice);

        doctorSpecialties.add(doctorSpecialtyEntity);
    }

    public void addScheduleHelper(DoctorScheduleEntity schedule) {
        Objects.requireNonNull(schedule, "schedule cannot be null");

        if (doctorSchedules == null) {
            doctorSchedules = new ArrayList<>();
        }

        schedule.setDoctor(this);

        if (!doctorSchedules.contains(schedule)) {
            doctorSchedules.add(schedule);
        }
    }

}
