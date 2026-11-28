package com.authservice.aplication.port.out.persistense.users;

import com.authservice.domain.model.User;

public interface CreatePatientPort {
    void createPatient(User user, String encryptedPassword);
}
