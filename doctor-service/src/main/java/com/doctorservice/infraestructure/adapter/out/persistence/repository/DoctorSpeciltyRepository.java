package com.doctorservice.infraestructure.adapter.out.persistence.repository;

import com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty.DoctorSpecialtyEntity;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.doctorSpecialty.DoctorSpecialtyId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorSpeciltyRepository extends JpaRepository<DoctorSpecialtyEntity, DoctorSpecialtyId> {
}
