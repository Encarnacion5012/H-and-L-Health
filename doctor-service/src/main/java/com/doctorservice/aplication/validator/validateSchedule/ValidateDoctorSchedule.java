package com.doctorservice.aplication.validator.validateSchedule;

import com.doctorservice.aplication.dto.commands.ValidateDoctorScheduleCommand;
import com.doctorservice.aplication.dto.results.SchedueleResult;
import com.doctorservice.domain.exception.ValidateScheduleException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

public class ValidateDoctorSchedule implements IValidateDoctorSchedule {
    @Override
    public SchedueleResult validateDoctorSchedule(List<SchedueleResult> schedueles, ValidateDoctorScheduleCommand validateCommand) {
        DayOfWeek dayToValidate = validateCommand.dateTime().getDayOfWeek();
        LocalTime timeToValidate = validateCommand.dateTime().toLocalTime();

       SchedueleResult validDay = schedueles.stream()
               .filter(s-> s.dayOfWeek().equals(dayToValidate))
               .findFirst()
               .orElseThrow(()-> new ValidateScheduleException("Doctor does not have schedule for this day"));

       if (timeToValidate.isBefore(validDay.startTime())){
           throw new ValidateScheduleException("The time must be after: " + validDay.startTime());
       }

        if (timeToValidate.isAfter(validDay.endTime())){
            throw new ValidateScheduleException("The time must be before: " + validDay.endTime());
        }

        return validDay;


    }


}
