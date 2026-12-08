package com.doctorservice.aplication.ports.out.grpc;

import java.util.UUID;

public interface SetUserPasswordAuthServicePort {

    void setUserPassword(UUID authUserId, String password);
}
