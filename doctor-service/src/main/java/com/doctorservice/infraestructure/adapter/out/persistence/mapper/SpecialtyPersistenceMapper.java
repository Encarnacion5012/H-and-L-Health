package com.doctorservice.infraestructure.adapter.out.persistence.mapper;

import com.doctorservice.aplication.dto.results.SpecialtyResult;
import com.doctorservice.domain.model.Specialty;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.SpecialtyEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface SpecialtyPersistenceMapper {

    SpecialtyResult fromEnityToSpecialtyResult(SpecialtyEntity specialtyEntity);

    @Mapping(target = "specialtyId", ignore = true)
    @Mapping(target = "doctorSpecialties", ignore = true)
    SpecialtyEntity fromSpecialtyDomainToEntity(Specialty specialty);

}
