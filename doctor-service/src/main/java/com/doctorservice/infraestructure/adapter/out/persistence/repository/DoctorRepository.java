package com.doctorservice.infraestructure.adapter.out.persistence.repository;

import com.doctorservice.domain.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {
}
