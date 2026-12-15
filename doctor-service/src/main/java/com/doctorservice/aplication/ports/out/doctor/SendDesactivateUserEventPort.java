package com.doctorservice.aplication.ports.out.doctor;


import java.util.UUID;

public interface SendDesactivateUserEventPort {
    void  sendDesactivateUserEvent(UUID authUserId);
}
