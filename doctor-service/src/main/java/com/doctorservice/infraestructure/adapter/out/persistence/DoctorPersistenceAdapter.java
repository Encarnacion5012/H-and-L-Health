package com.doctorservice.infraestructure.adapter.out.persistence;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DoctorPersistenceAdapter {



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
