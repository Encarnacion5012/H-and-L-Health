package com.authservice.aplication.service;

import com.authservice.aplication.dto.commands.*;
import com.authservice.aplication.dto.results.PageResult;
import com.authservice.aplication.dto.results.UserResult;
import com.authservice.aplication.mapper.UserAplicationMapper;
import com.authservice.aplication.port.in.*;
import com.authservice.aplication.port.out.kafka.SendDoctorRegisterEventPort;
import com.authservice.aplication.port.out.kafka.SendPatientRegisteredEventPort;
import com.authservice.aplication.port.out.kafka.SendUserRegisteredEventPort;
import com.authservice.aplication.port.out.persistense.users.*;
import com.authservice.aplication.port.out.security.EncryptPasswordPort;
import com.authservice.aplication.validator.fieldExist.ValidateFieldsExistence;
import com.authservice.domain.model.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService implements
        ActivateUserUseCase,
        CreateDoctorUserUseCase,
        CreateGeneralUserUseCase,
        CreatePatientUserUseCase,
        DesactivateUserUseCase,
        FindUserByIdUseCase,
        FindAllActivatedUsersUseCase,
        FindAllUsersUseCase,
        UpdateUserUseCase,
        CompensationDeleteUserUseCase

{

    private final UserAplicationMapper userAplicationMapper;
    private final EncryptPasswordPort encryptPasswordPort;
    private final ActivateUserPort activateUserPort;
    private final CreateDoctorPort createDoctorPort;
    private final CreatePatientPort createPatientPort;
    private final CreateUserGeneralPort createUserGeneralPort;
    private final DesactivateUserPort desactivateUserPort;
    private final FindUserByIdPort findUserByIdPort;
    private final SendPatientRegisteredEventPort sendPatientRegisteredEventPort;
    private final SendDoctorRegisterEventPort sendDoctorRegisterEventPort;
    private final SendUserRegisteredEventPort sendUserRegisteredEventPort;
    private final List<ValidateFieldsExistence> validateFieldsExistences;
    private final FindAllActivedUsersPort findAllActivedUsersPort;
    private final FindAllUsersPort findAllUsersPort;
    private final UpdateUserPort updateUserPort;
    private final DeleteUserPort deleteUserPort;

    @Override
    @Transactional
    public void executeActivateUser(UUID userId) {
        activateUserPort.activate(userId);
    }

    @Override
    @Transactional
    public void executeCreateDoctor(CreateDoctorCommand createDoctorCommand) {
        validateFieldsExistences.forEach(v-> v.validateFieldsExistence(
                createDoctorCommand.generalUserData().email(),
                createDoctorCommand.generalUserData().username()
        ));



        User user = userAplicationMapper.createUserFromCreateDoctorCommand(createDoctorCommand);

        String encryptedPassword = encryptPasswordPort.encryptPassword(createDoctorCommand.generalUserData().password());



        //REcuerda cooregir los violate constraint exeption
        createDoctorPort.createDoctor(user, encryptedPassword);

        sendDoctorRegisterEventPort.sendDoctorRegisterEvent(user.getAuthUserId(),user.getCreatedAt(),  createDoctorCommand);


    }

    @Override
    @Transactional
    public void executeCreateGeneralUser(CreateGenralUserWithRoleCommand createGenralUserWithRoleCommand) {
        validateFieldsExistences.forEach(v-> v.validateFieldsExistence(
                createGenralUserWithRoleCommand.email(),
                createGenralUserWithRoleCommand.username()
        ));

        User user = userAplicationMapper.createUserFromCreateGeneralUserCommandWithRole(createGenralUserWithRoleCommand);
        String encryptedPassword = encryptPasswordPort.encryptPassword(createGenralUserWithRoleCommand.password());


        createUserGeneralPort.createUser(user, encryptedPassword);
        sendUserRegisteredEventPort.sendUserRegisteredEvent(UUID.randomUUID(), user.getCreatedAt(), createGenralUserWithRoleCommand);

    }
    @Transactional
    @Override
    public void executeCreatePatient(CreatePatientCommand createPatientCommand) {
        validateFieldsExistences.forEach(v-> v.validateFieldsExistence(
                createPatientCommand.generalUserData().email(),
                createPatientCommand.generalUserData().username()
        ));



        User user = userAplicationMapper.createUserFromCreatePatientCommand(createPatientCommand);
        String encryptedPassword = encryptPasswordPort.encryptPassword(createPatientCommand.generalUserData().password());


        sendPatientRegisteredEventPort.sendPatientRegisteredEvent(user.getAuthUserId(),user.getCreatedAt(), createPatientCommand);

        createPatientPort.createPatient(user, encryptedPassword);


    }

    @Override
    @Transactional
    public void executeUpdateUser(UUID authUserId, UpdateUserCommand command) {
        String encryptedPassword = null;
        if (command.password() != null && !command.password().isEmpty()) {
            encryptedPassword = encryptPasswordPort.encryptPassword(command.password());
        }

        updateUserPort.updateUser(encryptedPassword, authUserId, command);
    }

    @Override
    @Transactional
    public void deleteUser(UUID authUserId) {
        deleteUserPort.executeDeleteUser(authUserId);
    }

    @Override
    @Transactional
    public void executeDesactivateUser(UUID userId) {
        desactivateUserPort.desactivate(userId);
    }

    @Override
    public UserResult executeFindUserById(UUID id_user) {
        return findUserByIdPort.findById(id_user);
    }

    @Override
    public PageResult<UserResult> findAllActivatedUsers(PageQueryCommand pageQueryCommand) {
        return findAllActivedUsersPort.findAllActivedUsers(pageQueryCommand);
    }

    @Override
    public PageResult<UserResult> findAllUsers(PageQueryCommand pageQueryCommand) {
        return findAllUsersPort.findAllUsers(pageQueryCommand);
    }
}
