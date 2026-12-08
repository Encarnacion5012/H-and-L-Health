package com.doctorservice.aplication.mapper;

import com.doctorservice.aplication.dto.commands.CreateSpecialtyCommand;
import com.doctorservice.domain.model.Specialty;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SpecialtyAplicationMapper {

    Specialty toSpecialtyFromCreateSpecialtyCommand(CreateSpecialtyCommand command);
}
