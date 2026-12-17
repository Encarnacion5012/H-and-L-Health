package com.doctorservice.aplication.ports.in.specialty;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.PageResult;
import com.doctorservice.aplication.dto.results.SpecialtyResult;

public interface FindAllSpecialtiesUseCase {
        PageResult<SpecialtyResult> executeFindAllSpecialties(PageQueryCommand pageQueryCommand);
}
