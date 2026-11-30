package com.doctorservice.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Getter
public class DoctorSchedule {
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private int appointmentDuration;

    @Builder(toBuilder = true)
    public DoctorSchedule(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, int appointmentDuration) {
        this.dayOfWeek = validateDayOfWeek(dayOfWeek);
        this.startTime = validateStartTime(startTime);
        this.endTime = validateEndTime(endTime);
        this.appointmentDuration = validateAppointmentDuration(appointmentDuration);
    }

    private DayOfWeek  validateDayOfWeek(DayOfWeek dayOfWeek) {
        if (dayOfWeek == null) {
            throw new IllegalArgumentException("dayOfWeek cannot be null");
        }

        return dayOfWeek;
    }

    private LocalTime validateStartTime(LocalTime startTime) {
        LocalTime limitStartTime = LocalTime.of(8,0);

        if (startTime.isBefore(limitStartTime)) {
            throw new IllegalArgumentException("Start time has to be after 8 Am");
        }

        return startTime;
    }

    private LocalTime validateEndTime(LocalTime endTime) {
        LocalTime limitEndTime = LocalTime.of(16,0);

        if (endTime.isAfter(limitEndTime)) {
            throw new IllegalArgumentException("End time has to be before 16 Am");
        }

        return endTime;
    }

    private int validateAppointmentDuration(int appointmentDuration) {
        if (appointmentDuration <= 0) {
            throw new IllegalArgumentException("appointmentDuration has to be positive");
        }

        if(appointmentDuration > 90) {
            throw new IllegalArgumentException("appointmentDuration has to be less than 90 minutes");
        }
        return appointmentDuration;
    }
}
