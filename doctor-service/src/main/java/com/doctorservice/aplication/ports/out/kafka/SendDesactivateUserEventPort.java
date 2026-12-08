package com.doctorservice.aplication.ports.out.kafka;


import java.util.UUID;

public interface SendDesactivateUserEventPort {
    void  sendDesactivateUserEvent(UUID authUserId);
}
