package com.doctorservice.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
public class Specialty {
    private String specialtyName;
    private String description;

    @Builder(toBuilder = true)
    public Specialty( String specialtyName, String description) {
        this.specialtyName = specialtyName;
        this.description = description;
    }

    private void validateSpecialtyName(String specialtyName) {
        if (specialtyName == null ||  specialtyName.isBlank()) {
            throw new IllegalArgumentException("specialtyName is null or blank");
        }
    }
}
