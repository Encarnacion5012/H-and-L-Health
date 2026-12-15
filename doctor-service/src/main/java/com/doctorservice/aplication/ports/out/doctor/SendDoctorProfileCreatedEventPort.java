package com.doctorservice.aplication.ports.out.doctor;

import java.time.Instant;
import java.util.UUID;

public interface SendDoctorProfileCreatedEventPort {
    void SendDoctorProfileCreatedEvent(UUID doctorId ,String personal_id, String full_name, String email, String phoneNumber, Instant created_at);

}
