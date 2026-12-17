package com.doctorservice.infraestructure.adapter.out.persistence.mapper;

import com.doctorservice.aplication.dto.results.DoctorResult;
import com.doctorservice.aplication.dto.results.SchedueleResult;
import com.doctorservice.aplication.dto.results.SpecialtyResult;
import com.doctorservice.aplication.dto.results.SpecialtyResultForDoctorResult;
import com.doctorservice.domain.model.Doctor;
import com.doctorservice.domain.model.DoctorSchedule;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.DoctorEntity;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.DoctorScheduleEntity;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty.DoctorSpecialtyEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DoctorPersistenceMapper {

    @Mapping(target = "doctorSpecialties", ignore = true)
    @Mapping(target = "doctorSchedules", ignore = true)
    DoctorEntity toDoctorEntityFromDoctorDomain(Doctor doctor);

    @Mapping(target = "scheduleId", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    DoctorScheduleEntity toDoctorScheduleEntityFromDoctorSchedule(DoctorSchedule doctorSchedule);


    @Mapping(target = "specialties", source = "doctorEntity.doctorSpecialties")
    @Mapping(target = "schedules", source = "doctorEntity.doctorSchedules")
    DoctorResult fromDoctorEntityToDoctorResult(DoctorEntity doctorEntity);

    default SpecialtyResultForDoctorResult doctorSpecialtyToSpecialtyResult(DoctorSpecialtyEntity doctorSpecialtyEntity){
        return new SpecialtyResultForDoctorResult(
                doctorSpecialtyEntity.getSpecialty().getSpecialtyId(),
                doctorSpecialtyEntity.getSpecialty().getSpecialtyName(),
                doctorSpecialtyEntity.getAppointmentPrice()


        );
    }

    default SchedueleResult scheduleEntityToScheduleResult(DoctorScheduleEntity doctorScheduleEntity){
        return new SchedueleResult(
                doctorScheduleEntity.getDayOfWeek(),
                doctorScheduleEntity.getStartTime(),
                doctorScheduleEntity.getEndTime(),
                doctorScheduleEntity.getAppointmentDuration()
        );
    }


}
