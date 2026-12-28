package com.doctorservice.infraestructure.config;

import com.doctorservice.aplication.validator.validateSchedule.ValidateDoctorSchedule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ValidatorsConfig {
    //Validations for doctor schdule

    @Bean
    public ValidateDoctorSchedule validateDoctorSchedule(){
        return new ValidateDoctorSchedule();
    }
}
