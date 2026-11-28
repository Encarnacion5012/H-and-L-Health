package com.authservice.aplication.config;

import com.authservice.aplication.port.out.persistense.users.ExistUserByEmailPort;
import com.authservice.aplication.port.out.persistense.users.ExistUserByUsernamePort;
import com.authservice.aplication.validator.fieldExist.ValidateEmailExist;
import com.authservice.aplication.validator.fieldExist.ValidateUsernameExist;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ValidatorConfiguration {
    @Bean
    public ValidateEmailExist validateEmailExist(ExistUserByEmailPort existUserByEmailPort) {
        return new ValidateEmailExist(existUserByEmailPort);
    }

    @Bean
    public ValidateUsernameExist validateUsernameExist(ExistUserByUsernamePort existUserByUsernamePort) {
        return new ValidateUsernameExist(existUserByUsernamePort);
    }
}
