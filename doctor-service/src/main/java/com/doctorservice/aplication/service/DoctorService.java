package com.doctorservice.aplication.service;

import com.doctorservice.aplication.dto.commands.CreateDoctorCommand;
import com.doctorservice.aplication.dto.commands.PageQueryCommand;
import com.doctorservice.aplication.dto.commands.ValidateDoctorScheduleCommand;
import com.doctorservice.aplication.dto.results.*;
import com.doctorservice.aplication.mapper.DoctorAplicationMapper;
import com.doctorservice.aplication.ports.in.doctor.*;
import com.doctorservice.aplication.ports.out.FindUserEmailByAuthUserIdPort;
import com.doctorservice.aplication.ports.out.doctor.*;
import com.doctorservice.aplication.ports.out.user.CreateAuthUserPort;
import com.doctorservice.aplication.ports.out.user.SendCompensationCreateProfileEvent;
import com.doctorservice.aplication.validator.validateSchedule.IValidateDoctorSchedule;
import com.doctorservice.domain.model.Doctor;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorService implements
        CreateDoctorUseCase,
        DeleteDoctorByIdUseCase,
        DesactivateDoctorUseCase,
        FindAllDoctorsUseCase,
        FindDoctorByIdUseCase,
        FindDoctorsBySpecialtyIdUseCase,
        FindDoctorsBySpecialtyNameUseCase,
        ValidateScheduleUseCase
{


    private final CreateDoctorPort createDoctorPort;
    private final LicenseNumberExistsPort licenseNumberExistsPort;
    private final FindDoctorByIdPort findDoctorByIdPort;
    private final FindAllDoctorsPort findAllDoctorsPort;
    private final FindDoctorsBySpecialtyIdPort findDoctorsBySpecialtyIdPort;
    private final FindDoctorBySpecialtyNamePort findDoctorBySpecialtyNamePort;
    private final SendDesactivateUserEventPort sendDesactivateUserEventPort;
    private final SendDoctorProfileCreatedEventPort sendDoctorProfileCreatedEventPort;
    private final CreateAuthUserPort createAuthUserPort;
    private final SendCompensationCreateProfileEvent compensationCreateProfileEvent;
    private final DoctorAplicationMapper doctorAplicationMapper;
    private final FindByDoctorAndSpecialtyIdPort findByDoctorAndSpecialtyIdPort;
    private final IValidateDoctorSchedule validateDoctorSchedule;
    private final FindUserEmailByAuthUserIdPort findUserEmailByAuthUserIdPort;



    @Transactional
    @Override
    public void executeCreateDoctor(CreateDoctorCommand command) {
        command = requireNonNullArgument(command, "Create doctor command");
        String licenseNumber = requireNonNullArgument(command.licenseNumber(), "licenseNumber");
        if (licenseNumber.isBlank()) {
            throw new IllegalArgumentException("licenseNumber cannot be blank");
        }
        if (licenseNumberExistsPort.existsByLicenseNumber(licenseNumber)) {
            throw new IllegalArgumentException("A doctor with this licenseNumber is already registered");
        }

        String authUserIdValue = createAuthUserPort.createAuthUser(
                requireNonNullArgument(command.username(), "username"),
                requireNonNullArgument(command.email(), "email"),
                requireNonNullArgument(command.password(), "password"),
                List.of(3),
                command.profilePhoto()
        );
        UUID authUserId = null;
        try {
            authUserId = UUID.fromString(
                    requireNonNullArgument(authUserIdValue, "Auth service user identifier")
            );
            Doctor doctor = Objects.requireNonNull(
                    doctorAplicationMapper.toDoctorFromCreateDoctorCommand(command, authUserId),
                    "Doctor mapper returned null"
            );

            createDoctorPort.createDoctor(doctor);

            sendDoctorProfileCreatedEventPort.SendDoctorProfileCreatedEvent(
                    doctor.getDoctorId(),
                    doctor.getPersonalId(),
                    doctor.getName() + " " + doctor.getLastName(),
                    command.email(),
                    doctor.getPhoneNumber(),
                    Instant.now()
            );
        } catch (RuntimeException exception) {
            compensateAuthUser(authUserId, exception);
            throw exception;
        }
    }

    private static <T> T requireNonNullArgument(T value, String fieldName) {
        try {
            return Objects.requireNonNull(value, fieldName + " cannot be null");
        } catch (NullPointerException exception) {
            throw new IllegalArgumentException(exception.getMessage(), exception);
        }
    }

    private void compensateAuthUser(UUID authUserId, RuntimeException originalException) {
        if (authUserId == null) {
            log.error("Doctor creation failed before a valid auth user identifier was available", originalException);
            return;
        }
        try {
            compensationCreateProfileEvent.sendCompensationCreateProfileEvent(authUserId);
        } catch (RuntimeException compensationException) {
            originalException.addSuppressed(compensationException);
            log.error("Failed to publish auth user compensation event for authUserId={}", authUserId, compensationException);
        }
    }
    @Transactional
    @Override
    public void executeDeleteDoctorById(UUID doctorId) {

    }
    @Transactional
    @Override
    public void executeDesactivateUser(UUID authUserId) {

    }

    @Override
    public PageResult<DoctorResult> executeFindAllDoctors(PageQueryCommand pageQueryCommand) {
        return findAllDoctorsPort.findAllDoctor(pageQueryCommand);
    }

    @Override
    public DoctorResult executebFindDoctorById(UUID doctorId) {
       return findDoctorByIdPort.findDoctorById(doctorId);
    }

    @Override
    public PageResult<DoctorResult> executeFindBySpecialtyId(int specialtyId, PageQueryCommand pageQueryCommand) {
        return findDoctorsBySpecialtyIdPort.findDoctorBySpecialtyId(specialtyId, pageQueryCommand);
    }

    @Override
    public PageResult<DoctorResult> executeFindDoctorBySpecialtyName(String specialtyName, PageQueryCommand pageQueryCommand) {
        return findDoctorBySpecialtyNamePort.findDoctorBySpecialtyName(specialtyName, pageQueryCommand);
    }

    @Override
    public ValidateDoctorScheduleResult executeValidateScheduleUse(ValidateDoctorScheduleCommand command) {
        DoctorResult doctor = findByDoctorAndSpecialtyIdPort.findByDoctorIdAndSpecialtyId(command.doctorId(), command.specialtyId());

        SchedueleResult validatedSchedule = validateDoctorSchedule.validateDoctorSchedule(doctor.schedules(), command);
        SpecialtyResultForDoctorResult specialtyResult = doctor.specialties().stream()
                .filter(s -> Objects.equals(s.specialtyId(), command.specialtyId()))
                .findFirst()
                .orElseThrow(()-> new EntityNotFoundException("Specialty not found"));

        String email = findUserEmailByAuthUserIdPort.getEmailByAuthUserId(doctor.authUserId());

        return new ValidateDoctorScheduleResult(
                doctor.name() + " " + doctor.lastName(),
                specialtyResult.specialtyName(),
                specialtyResult.appointmentPrice(),
                validatedSchedule.appointment_duration(),
                email
        );
    }
}
