package com.authservice.aplication.port.in.kafka;

public interface ConsumeDesactivateUserEventPort {
    void consumeDesactivateUserEvent(byte[] event, Integer partition, Long offset);
}
