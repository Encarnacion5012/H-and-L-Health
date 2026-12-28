package com.doctorservice.infraestructure.adapter.out.persistence.entity;

import com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty.DoctorSpecialtyEntity;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty.DoctorSpecialtyId;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode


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

    @Column(name = "license_number")
    private String licenseNumber ;

    @OneToMany(mappedBy = "doctor", fetch = FetchType.LAZY)
    private Set<DoctorSpecialtyEntity> doctorSpecialties = new HashSet<>();


    @OneToMany(mappedBy = "doctor", fetch = FetchType.LAZY)
    private Set<DoctorScheduleEntity> doctorSchedules = new HashSet<>();

    private boolean active;


    public void addSpecialityHelper(SpecialtyEntity specialty, BigDecimal appointmentPrice) {
        Objects.requireNonNull(specialty, "specialty cannot be null");
        Objects.requireNonNull(appointmentPrice, "appointmentPrice cannot be null");

        if (appointmentPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("appointmentPrice cannot be negative");
        }

        if (doctorSpecialties == null) {
            doctorSpecialties = new HashSet<>();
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
        doctorSpecialtyEntity.setDoctorSpecialtyId(
                new DoctorSpecialtyId(doctorId, specialty.getSpecialtyId())
        );
        doctorSpecialtyEntity.setDoctor(this);
        doctorSpecialtyEntity.setSpecialty(specialty);
        doctorSpecialtyEntity.setAppointmentPrice(appointmentPrice);

        doctorSpecialties.add(doctorSpecialtyEntity);
    }

    public void addScheduleHelper(DoctorScheduleEntity schedule) {
        Objects.requireNonNull(schedule, "schedule cannot be null");

        if (doctorSchedules == null) {
            doctorSchedules = new HashSet<>();
        }

        schedule.setDoctor(this);

        if (!doctorSchedules.contains(schedule)) {
            doctorSchedules.add(schedule);
        }
    }

    public void removeSpecialtyRelationship(){
        this.doctorSpecialties.forEach(ds-> {
            if (ds.getSpecialty() != null) {
                ds.getSpecialty().getDoctorSpecialties().remove(ds);
            }
        });
    }

}
