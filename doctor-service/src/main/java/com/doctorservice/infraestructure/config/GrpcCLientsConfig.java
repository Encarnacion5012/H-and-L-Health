package com.doctorservice.infraestructure.config;

import auth_service.AuthServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class GrpcCLientsConfig {

    @Bean
    public AuthServiceGrpc.AuthServiceBlockingStub authServiceBlockingStub(GrpcChannelFactory channelFactory){
        return AuthServiceGrpc.newBlockingStub(channelFactory.createChannel("auth-service")).withInterceptors(new BearerTokenPropagationInterceptor());

    }
}
