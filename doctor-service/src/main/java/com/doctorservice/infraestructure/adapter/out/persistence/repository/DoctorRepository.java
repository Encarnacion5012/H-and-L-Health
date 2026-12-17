package com.doctorservice.infraestructure.adapter.out.persistence.repository;

import com.doctorservice.infraestructure.adapter.out.persistence.entity.DoctorEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface DoctorRepository extends JpaRepository<DoctorEntity, UUID> {

    @EntityGraph(attributePaths = {"doctorSpecialties","doctorSpecialties.specialty"})
    Optional<DoctorEntity> findWithSpecialtiesByDoctorId(@Param("doctorId") UUID doctorId);

    Page<DoctorEntity> findWithSpeciealtiesAndSchedulesAll(Pageable pageable);

    @EntityGraph(attributePaths = {"doctorSpecialties","doctorSpecialties.specialty", "doctorSchedules"})
    Page<DoctorEntity>findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"doctorSpecialties","doctorSpecialties.specialty", "doctorSchedules"})
    Page<DoctorEntity>findWithSpeciealtiesAndSchedulesByDoctorSpecialties_Specialty_specialtyName(String specialtyName, Pageable pageable);

    @EntityGraph(attributePaths = {"doctorSpecialties","doctorSpecialties.specialty", "doctorSchedules"})
    Page<DoctorEntity>findfindWithSpeciealtiesAndSchedulesByDoctorSpecialties_Specialty_specialtyId(Integer specialtyId, Pageable pageable);
}
