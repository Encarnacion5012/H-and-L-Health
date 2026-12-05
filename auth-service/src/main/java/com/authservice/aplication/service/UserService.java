package com.authservice.aplication.service;

import com.authservice.aplication.dto.commands.*;
import com.authservice.aplication.dto.results.PageResult;
import com.authservice.aplication.dto.results.UserResult;
import com.authservice.aplication.mapper.UserAplicationMapper;
import com.authservice.aplication.port.in.*;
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
        CreateGeneralUserUseCase,
        DesactivateUserUseCase,
        FindUserByIdUseCase,
        FindAllActivatedUsersUseCase,
        FindAllUsersUseCase,
        UpdateUserUseCase,
        CompensationDeleteUserUseCase,
        CreateUserWithNoPasswordUseCase,
        SetUserPasswordUseCase

{

    private final UserAplicationMapper userAplicationMapper;
    private final EncryptPasswordPort encryptPasswordPort;
    private final ActivateUserPort activateUserPort;
    private final CreateUserGeneralPort createUserGeneralPort;
    private final DesactivateUserPort desactivateUserPort;
    private final FindUserByIdPort findUserByIdPort;
    private final SendUserRegisteredEventPort sendUserRegisteredEventPort;
    private final List<ValidateFieldsExistence> validateFieldsExistences;
    private final FindAllActivedUsersPort findAllActivedUsersPort;
    private final FindAllUsersPort findAllUsersPort;
    private final UpdateUserPort updateUserPort;
    private final DeleteUserPort deleteUserPort;
    private final CreateUserWithNoPasswordPort createUserWithNoPasswordPort;
    private final SetUserPasswordPort setUserPasswordPort;

    @Override
    @Transactional
    public void executeActivateUser(UUID userId) {
        activateUserPort.activate(userId);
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
    public void excuteCreateUserWithNoPassword(CreateUserWithNoPasswordCommand command) {
        validateFieldsExistences.forEach(v-> v.validateFieldsExistence(
                command.email(),
                command.username()
        ));

        User user = userAplicationMapper.createUserFromCreateUserWhithNoPassword(command);

        createUserWithNoPasswordPort.createUserWithNoPassword(user);

    }

    @Override
    @Transactional
    public void executeSetUserPasswordUseCase(UUID authUserId,String password) {
        String encryptedPassword = encryptPasswordPort.encryptPassword(password);

        setUserPasswordPort.setUserPassword(authUserId, encryptedPassword);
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
