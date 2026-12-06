package com.doctorservice.aplication.dto.commands;

import org.hibernate.query.SortDirection;

public record PageQueryCommand(


        int page,
        int size,
        String sortBy,
        SortDirection sortDirection
) {

    public PageQueryCommand {
        if (page < 0) {
            throw new IllegalArgumentException("Page number must be greater than zero");
        }
    }
}
