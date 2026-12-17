package com.doctorservice.infraestructure.adapter.out.persistence;

import com.doctorservice.aplication.dto.commands.CreateSpecialtyCommand;
import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.PageResult;
import com.doctorservice.aplication.dto.results.SpecialtyResult;
import com.doctorservice.aplication.dto.results.SpecialtyResultForDoctorResult;
import com.doctorservice.aplication.ports.out.specialty.CreateSpecialtyPort;
import com.doctorservice.aplication.ports.out.specialty.FindAllSpecialtiesPort;
import com.doctorservice.domain.model.Specialty;
import com.doctorservice.infraestructure.adapter.out.persistence.entity.SpecialtyEntity;
import com.doctorservice.infraestructure.adapter.out.persistence.mapper.SpecialtyPersistenceMapper;
import com.doctorservice.infraestructure.adapter.out.persistence.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SpecialtyPersistenceAdapter implements CreateSpecialtyPort, FindAllSpecialtiesPort {

    private final SpecialtyRepository specialtyRepository;
    private final SpecialtyPersistenceMapper specialtyPersistenceMapper;


    @Override
    public void createSpecialty(Specialty specialty) {
        SpecialtyEntity specialtyEntity = specialtyPersistenceMapper.fromSpecialtyDomainToEntity(specialty);
        specialtyRepository.save(specialtyEntity);
    }

    @Override
    public PageResult<SpecialtyResult> findAllSpecialties(PageQueryCommand pageQueryCommand) {
        Pageable pageable = buildPageable(pageQueryCommand);

        Page<SpecialtyEntity> specialtyEntities = specialtyRepository.findAll(pageable);

        Page<SpecialtyResult> specialties = specialtyEntities.map(specialtyPersistenceMapper::fromEnityToSpecialtyResult);



        return new PageResult<SpecialtyResult>(
                specialties.getContent(),
                specialties.getNumber(),
                specialties.getSize(),
                specialties.getTotalElements(),
                specialties.getTotalPages()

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
