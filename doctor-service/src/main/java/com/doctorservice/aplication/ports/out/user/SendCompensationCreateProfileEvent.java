package com.doctorservice.aplication.ports.out.user;

import java.util.UUID;

public interface SendCompensationCreateProfileEvent {
    void sendCompensationCreateProfileEvent(UUID authUserId);
}
