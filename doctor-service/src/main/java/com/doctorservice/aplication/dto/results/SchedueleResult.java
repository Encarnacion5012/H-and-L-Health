package com.doctorservice.aplication.dto.results;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record SchedueleResult    (

        DayOfWeek dayOfWeek,

        LocalTime startTime,

        LocalTime endTime,

        int appointment_duration
){
}
