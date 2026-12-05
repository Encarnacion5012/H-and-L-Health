package com.authservice.aplication.port.out.persistense.users;

import java.util.UUID;

public interface SetUserPasswordPort {
    void setUserPassword (UUID authUserId,  String password);
}
