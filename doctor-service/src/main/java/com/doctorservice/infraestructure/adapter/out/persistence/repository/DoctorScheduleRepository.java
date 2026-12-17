package com.doctorservice.infraestructure.adapter.out.persistence.repository;

import com.doctorservice.infraestructure.adapter.out.persistence.entity.DoctorScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorScheduleRepository extends JpaRepository<DoctorScheduleEntity, Long> {
}
