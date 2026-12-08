package com.doctorservice.infraestructure.adapter.out.persistence.repository;

import com.doctorservice.domain.model.DoctorSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {
}
