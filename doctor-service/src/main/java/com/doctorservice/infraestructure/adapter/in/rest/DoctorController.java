package com.doctorservice.infraestructure.adapter.in.rest;

import com.doctorservice.aplication.dto.commands.CreateDoctorCommand;
import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.commands.ValidateDoctorScheduleCommand;
import com.doctorservice.aplication.dto.results.DoctorResult;
import com.doctorservice.aplication.dto.results.PageResult;
import com.doctorservice.aplication.dto.results.ValidateDoctorScheduleResult;
import com.doctorservice.aplication.ports.in.doctor.CreateDoctorUseCase;
import com.doctorservice.aplication.ports.in.doctor.FindAllDoctorsUseCase;
import com.doctorservice.aplication.ports.in.doctor.FindDoctorByIdUseCase;
import com.doctorservice.aplication.ports.in.doctor.ValidateScheduleUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hibernate.query.SortDirection;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final CreateDoctorUseCase createDoctorUseCase;
    private final FindAllDoctorsUseCase findAllDoctorsUseCase;
    private final ValidateScheduleUseCase validateScheduleUseCase;
    private final FindDoctorByIdUseCase findDoctorByIdUseCase;

    @PostMapping("/create")
    public ResponseEntity<Void> createDoctor(@RequestBody @Valid CreateDoctorCommand command){
        createDoctorUseCase.executeCreateDoctor(command);
        return  ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/all")
    public ResponseEntity<PageResult<DoctorResult>> getAllDoctors(@RequestParam(defaultValue = "0") int page,
                                                                  @RequestParam(defaultValue = "10") int size,
                                                                  @RequestParam(defaultValue = "name") String sortBy,
                                                                  @RequestParam(defaultValue = "ASCENDING") SortDirection sortDirection){

        PageQueryCommand pageQueryCommand = new PageQueryCommand(page, size, sortBy, sortDirection);

        PageResult<DoctorResult> doctors = findAllDoctorsUseCase.executeFindAllDoctors(pageQueryCommand);

        return ResponseEntity.ok(doctors);

    }

    @PostMapping("/validadSchedule")
    public ResponseEntity<ValidateDoctorScheduleResult> validateDoctorSchedule(@RequestBody ValidateDoctorScheduleCommand command){
        ValidateDoctorScheduleResult validateDoctorScheduleResult = validateScheduleUseCase.executeValidateScheduleUse(command);
        return  ResponseEntity.ok(validateDoctorScheduleResult);
    }

    @GetMapping("/findById")
    public ResponseEntity<DoctorResult> findById(@RequestParam("doctorId") UUID doctorId){
        DoctorResult doctor = findDoctorByIdUseCase.executebFindDoctorById(doctorId);
        return ResponseEntity.ok(doctor);
    }

}
