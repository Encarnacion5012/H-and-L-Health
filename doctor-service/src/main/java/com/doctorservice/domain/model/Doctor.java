package com.doctorservice.domain.model;

import com.github.f4b6a3.uuid.UuidCreator;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
public class Doctor {
    private UUID doctorId;
    private UUID authUserId;
    private String personalId;
    private String name;
    private String lastName;
    private String phoneNumber;
    private String licenseNumber;
    private boolean active;
    private List<DoctorsSpecialty>doctorsSpecialties;
    private List<DoctorSchedule> doctorSchedules;


    @Builder(toBuilder = true)
    public Doctor(UUID authUserId, String personalId, String name, String lastName, String phoneNumber, String licenseNumber,List<DoctorsSpecialty>doctorsSpecialties, List<DoctorSchedule> doctorSchedules) {
        this.doctorId = UuidCreator.getTimeOrderedEpoch();
        this.authUserId = validateAuthUserId(authUserId);
        this.personalId = validatePersonalId(personalId);
        this.name = validateName(name);
        this.lastName = validateLastName(lastName);
        this.phoneNumber = phoneNumber;
        this.licenseNumber = validateLicenseNumber(licenseNumber);
        this.doctorsSpecialties = validateDoctorsSpecialties(doctorsSpecialties);
        this.doctorSchedules = validateDoctorSchedules(doctorSchedules);
        this.active = true;
    }

    private UUID validateAuthUserId(UUID authUserId) {
        if (this.authUserId == null) {
            throw new IllegalArgumentException("authUserId cannot be null");
        }
        return authUserId;
    }

    private String validatePersonalId(String personalId) {
        if (personalId == null) {
            throw new IllegalArgumentException("personalId cannot be null");
        }

        if (personalId.isBlank()) {
            throw new IllegalArgumentException("personalId cannot be blank");
        }

        return personalId;
    }

    private String validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("name cannot be null");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("name cannot be blank");
        }
        return name;
    }

    private String validateLastName(String lastName) {
        if (lastName == null) {
            throw new IllegalArgumentException("lastName cannot be null");
        }

        if (lastName.isBlank()) {
            throw new IllegalArgumentException("lastName cannot be blank");
        }
        return lastName;
    }

    private List<DoctorSchedule> validateDoctorSchedules(List<DoctorSchedule> doctorSchedules) {
        if (doctorSchedules == null) {
            throw new IllegalArgumentException("doctorSchedules cannot be null");
        }
        if (doctorSchedules.isEmpty()) {
            throw new IllegalArgumentException("doctorSchedules cannot be empty");
        }
        return doctorSchedules;
    }

    private List<DoctorsSpecialty>validateDoctorsSpecialties(List<DoctorsSpecialty> doctorsSpecialties){
        if (doctorsSpecialties == null) {
            throw new IllegalArgumentException("doctorsSpecialties cannot be null");
        }
        if (doctorsSpecialties.isEmpty()) {
            throw new IllegalArgumentException("doctorsSpecialties cannot be empty");
        }
        return doctorsSpecialties;
    }

    private String validateLicenseNumber (String licenseNumber) {
        if (licenseNumber == null) {
            throw new IllegalArgumentException("licenseNumber cannot be null");
        }
        if (licenseNumber.isBlank()) {
            throw new IllegalArgumentException("licenseNumber cannot be blank");
        }

        return licenseNumber;
    }
}
