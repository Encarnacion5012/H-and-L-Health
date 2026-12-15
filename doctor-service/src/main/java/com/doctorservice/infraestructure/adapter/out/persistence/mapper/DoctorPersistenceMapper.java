package com.doctorservice.infraestructure.adapter.out.persistence.mapper;

import com.doctorservice.domain.model.Doctor;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.DoctorEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DoctorPersistenceMapper {

    @Mapping(target = "doctorSpecialties", ignore = true)
    DoctorEntity toDoctorEntityFromDoctorDomain(Doctor doctor);
}
