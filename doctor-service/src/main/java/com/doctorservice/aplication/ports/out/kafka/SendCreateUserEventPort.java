package com.doctorservice.aplication.ports.out.kafka;

public interface SendCreateUserEventPort {
    void sendCreateUserEvent(  String username,  String email, String profilePhoto);
}
