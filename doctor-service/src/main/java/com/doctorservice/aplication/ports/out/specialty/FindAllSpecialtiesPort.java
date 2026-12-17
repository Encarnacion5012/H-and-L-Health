package com.doctorservice.aplication.ports.out.specialty;

import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.results.PageResult;
import com.doctorservice.aplication.dto.results.SpecialtyResult;

public interface FindAllSpecialtiesPort {
    PageResult<SpecialtyResult> findAllSpecialties(PageQueryCommand pageQueryCommand);
}
