package com.doctorservice.infraestructure.adapter.out.persistence;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.DoctorResult;
import com.doctorservice.aplication.dto.results.PageResult;
import com.doctorservice.aplication.ports.out.doctor.*;
import com.doctorservice.domain.model.Doctor;
import com.doctorservice.domain.model.DoctorsSpecialty;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.DoctorEntity;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.DoctorScheduleEntity;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.SpecialtyEntity;
import com.doctorservice.infraestructure.adapter.out.persistence.repository.DoctorSpeciltyRepository;
import com.doctorservice.infraestructure.adapter.out.persistence.mapper.DoctorPersistenceMapper;
import com.doctorservice.infraestructure.adapter.out.persistence.repository.DoctorRepository;
import com.doctorservice.infraestructure.adapter.out.persistence.repository.DoctorScheduleRepository;
import com.doctorservice.infraestructure.adapter.out.persistence.repository.SpecialtyRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DoctorPersistenceAdapter implements
        CreateDoctorPort,
        DeleteDoctorByIdPort,
        FindAllDoctorsPort,
        FindDoctorByIdPort,
        FindDoctorBySpecialtyNamePort,
        FindDoctorsBySpecialtyIdPort,
        LicenseNumberExistsPort,
        FindByDoctorAndSpecialtyIdPort

{

    private final DoctorRepository doctorRepository;
    private final DoctorSpeciltyRepository doctorSpeciltyRepository;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final DoctorPersistenceMapper doctorPersistenceMapper;

    @Override
    public boolean existsByLicenseNumber(String licenseNumber) {
        return doctorRepository.existsByLicenseNumber(licenseNumber);
    }

    @Override

    public void createDoctor(Doctor doctor) {
// 1. Buscar todas las especialidades en 1 sola consulta SQL (evita N+1)
        Set<Integer> specialtyIds = doctor.getDoctorsSpecialties().stream()
                .map(DoctorsSpecialty::getSpecialtyId)
                .collect(Collectors.toSet());

        Map<Integer, SpecialtyEntity> specialtiesById = specialtyRepository.findAllById(specialtyIds).stream()
                .collect(Collectors.toMap(SpecialtyEntity::getSpecialtyId, Function.identity()));


        if (specialtiesById.size() != specialtyIds.size()) {
            Set<Integer> missingIds = new HashSet<>(specialtyIds);
            missingIds.removeAll(specialtiesById.keySet());
            throw new EntityNotFoundException("Specialties not found with IDs: " + missingIds);
        }


        DoctorEntity doctorEntity = doctorPersistenceMapper.toDoctorEntityFromDoctorDomain(doctor);
        DoctorEntity savedDoctor = doctorRepository.save(doctorEntity);


        doctor.getDoctorsSpecialties().forEach(ds -> {
            SpecialtyEntity specialtyEntity = specialtiesById.get(ds.getSpecialtyId());
            savedDoctor.addSpecialityHelper(specialtyEntity, ds.getAppointmentPrice());
        });
        doctorSpeciltyRepository.saveAll(savedDoctor.getDoctorSpecialties());

        if (doctor.getDoctorSchedules() != null && !doctor.getDoctorSchedules().isEmpty()) {
            List<DoctorScheduleEntity> scheduleEntities = doctor.getDoctorSchedules().stream()
                    .map(doctorPersistenceMapper::toDoctorScheduleEntityFromDoctorSchedule)
                    .peek(savedDoctor::addScheduleHelper)
                    .toList();

            doctorScheduleRepository.saveAll(scheduleEntities);
        }

    }

    @Override
    public void deleteDoctorById(UUID doctorId) {
        DoctorEntity doctorEntity = doctorRepository.findWithSpecialtiesByDoctorId(doctorId)
                .orElseThrow(()-> new EntityNotFoundException("Doctor with id" + doctorId + " not found"));
        doctorEntity.removeSpecialtyRelationship();

        doctorRepository.delete(doctorEntity);
    }

    @Override
    public PageResult<DoctorResult> findAllDoctor(PageQueryCommand pageQueryCommand) {

        Pageable pageable = buildPageable(pageQueryCommand);

        Page<DoctorEntity> doctorEntitiesPage = doctorRepository.findWithSpeciealtiesAndSchedulesAll(pageable);

        return buildPageHelper(doctorEntitiesPage);


    }

    @Override
    public DoctorResult findDoctorById(UUID doctorId) {
        DoctorEntity doctorEntity = doctorRepository.findWithSpecialtiesByDoctorId(doctorId)
                .orElseThrow(()-> new EntityNotFoundException("Doctor with id: " + doctorId + " not found"));
        return doctorPersistenceMapper.fromDoctorEntityToDoctorResult(doctorEntity);
    }

    @Override
    public PageResult<DoctorResult> findDoctorBySpecialtyName(String specialtyName, PageQueryCommand pageQueryCommand) {

        Pageable pageable = buildPageable(pageQueryCommand);

        Page<DoctorEntity> doctorEntitiesPage = doctorRepository.findWithSpeciealtiesAndSchedulesByDoctorSpecialtyName(specialtyName, pageable);

        return buildPageHelper(doctorEntitiesPage);

    }

    @Override
    public PageResult<DoctorResult> findDoctorBySpecialtyId(Integer specialtyId, PageQueryCommand pageQueryCommand) {

        Pageable pageable = buildPageable(pageQueryCommand);
        Page<DoctorEntity> doctorEntitiesPage = doctorRepository.findfindWithSpeciealtiesAndSchedulesByDoctorSpecialtyId(
              specialtyId, pageable
        );

        return buildPageHelper(doctorEntitiesPage);
    }

    @Override
    public DoctorResult findByDoctorIdAndSpecialtyId(UUID doctorId, Integer specialtyId) {
        DoctorEntity doctorEntity = doctorRepository.findfindWithSpeciealtiesAndSchedulesByDoctorAndSpecialtyId(specialtyId, doctorId)
                .orElseThrow(()-> new EntityNotFoundException("Doctor not found whit id: " + doctorId + " and specialty id: " + specialtyId));
        return doctorPersistenceMapper.fromDoctorEntityToDoctorResult(doctorEntity);
    }

    private PageResult<DoctorResult> buildPageHelper(Page<DoctorEntity> doctorEntitiesPage){
        return new PageResult<>(
                doctorEntitiesPage.map(doctorPersistenceMapper::fromDoctorEntityToDoctorResult).toList(),
                doctorEntitiesPage.getNumber(),
                doctorEntitiesPage.getSize(),
                doctorEntitiesPage.getTotalElements(),
                doctorEntitiesPage.getTotalPages()
        );
    }

    private Pageable buildPageable(PageQueryCommand query) {
        if (query.sortBy() == null || query.sortBy().isBlank()) {
            return PageRequest.of(query.page(), query.size());
        }


        Sort.Direction direction = (query.sortDirection() != null
                && query.sortDirection().name().startsWith("DESC"))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        return PageRequest.of(query.page(), query.size(), Sort.by(direction, query.sortBy()));
    }

}
