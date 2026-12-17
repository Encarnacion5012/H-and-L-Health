package com.doctorservice.infraestructure.adapter.out.persistence.repository;

import com.doctorservice.infraestructure.adapter.out.persistence.entity.SpecialtyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecialtyRepository extends JpaRepository<SpecialtyEntity, Integer> {
    Page<SpecialtyEntity> findAll(Pageable pageable);
}
