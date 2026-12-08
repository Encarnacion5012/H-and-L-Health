package com.doctorservice.infraestructure.adapter.out.persistence.repository;

import com.doctorservice.domain.model.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecialtyRepository extends JpaRepository<Specialty, Integer> {
}
