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

    boolean existsByLicenseNumber(String licenseNumber);

    @Query(value = """
        SELECT DISTINCT d FROM DoctorEntity d
                LEFT JOIN FETCH d.doctorSpecialties ds
                LEFT JOIN FETCH ds.specialty
                where d.doctorId =:doctorId           
        """)
    Optional<DoctorEntity> findWithSpecialtiesByDoctorId(@Param("doctorId") UUID doctorId);

    @Query(value = """
    SELECT DISTINCT d FROM DoctorEntity d
        LEFT JOIN FETCH d.doctorSpecialties ds
        LEFT JOIN FETCH ds.specialty
        LEFT JOIN FETCH d.doctorSchedules 
    """)
    Page<DoctorEntity> findWithSpeciealtiesAndSchedulesAll(Pageable pageable);

    @Query(value = """
    SELECT DISTINCT d FROM DoctorEntity d
        LEFT JOIN FETCH d.doctorSpecialties ds
        LEFT JOIN FETCH ds.specialty
        LEFT JOIN FETCH d.doctorSchedules 
    """)
    Page<DoctorEntity>findAll(Pageable pageable);

    @Query(value = """
    SELECT DISTINCT d FROM DoctorEntity d
        LEFT JOIN FETCH d.doctorSpecialties ds
        LEFT JOIN FETCH ds.specialty s
        LEFT JOIN FETCH d.doctorSchedules 
        WHERE s.specialtyName =:specialtyName  
            
    """)
    Page<DoctorEntity>findWithSpeciealtiesAndSchedulesByDoctorSpecialties_Specialty_specialtyName(@Param("specialtyName") String specialtyName, Pageable pageable);

    @Query(value = """
    SELECT DISTINCT d FROM DoctorEntity d
        LEFT JOIN FETCH d.doctorSpecialties ds
        LEFT JOIN FETCH ds.specialty s
        LEFT JOIN FETCH d.doctorSchedules 
        WHERE s.specialtyId =:specialtyId  
            
    """)
    Page<DoctorEntity>findfindWithSpeciealtiesAndSchedulesByDoctorSpecialties_Specialty_specialtyId(@Param("specialtyId") Integer specialtyId, Pageable pageable);
}
