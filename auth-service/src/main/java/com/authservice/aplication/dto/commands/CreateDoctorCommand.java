package com.authservice.aplication.dto.commands;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;


public record CreateDoctorCommand (
CreateGeneralUserWithNoRoleCommand generalUserData,
String personalId,
String name,
String lastName,
String phoneNumber,
List<Integer> specialtyIds,
BigDecimal appointment_price,
List<DoctorScheduleCommand> schedules
) {
}

