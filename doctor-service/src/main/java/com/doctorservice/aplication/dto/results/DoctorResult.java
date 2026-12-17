package com.doctorservice.aplication.dto.results;

import java.util.List;
import java.util.UUID;

public record DoctorResult (
        UUID authUserId,
        String personalId,
        String name,
        String lastName,
        String phoneNumber,
        String licenseNumber,
        List<SchedueleResult> schedules,
        List<SpecialtyResultForDoctorResult> specialties
){
}
