package com.authservice.infrastructure.adapters.out.persistence;

import com.authservice.aplication.dto.commands.PageQueryCommand;
import com.authservice.aplication.dto.commands.UpdateUserCommand;
import com.authservice.aplication.dto.results.PageResult;
import com.authservice.aplication.dto.results.UserResult;
import com.authservice.aplication.port.out.persistense.users.*;
import com.authservice.domain.model.User;
import com.authservice.infrastructure.adapters.out.persistence.entity.RoleEntity;
import com.authservice.infrastructure.adapters.out.persistence.entity.UserEntity;
import com.authservice.infrastructure.adapters.out.persistence.mapper.UserPersistenceMapper;
import com.authservice.infrastructure.adapters.out.persistence.repository.RoleRepository;
import com.authservice.infrastructure.adapters.out.persistence.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;


import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements
        CreateUserPort,
        DesactivateUserPort,
        FindUserByIdPort,
        FindUserEmailByAuthUserIdPort,
        ActivateUserPort,
        ExistUserByEmailPort,
        ExistUserByUsernamePort,
        FindAllUsersPort,
        FindAllActivedUsersPort,
        UpdateUserPort,
        DeleteUserPort,
        CreateUserWithNoPasswordPort,
        SetUserPasswordPort

{
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserPersistenceMapper userPersistenceMapper;

    @Override
    public UserResult createUser(User user, String encryptedPassword) {
        UserEntity userEntity = userPersistenceMapper.fromUserDomainToUserEntity(user, encryptedPassword);

        Set<RoleEntity> roles = roleRepository.findAllByRoleIdIn(user.getIdsRoles());

        userEntity.relationshipHelperUserRoleEntity(roles);

        userRepository.save(userEntity);

        return userPersistenceMapper.fromUserEntityToUserResult(userEntity);
    }

    @Override
    public void desactivate(UUID userId) {
        UserEntity userEntity = userRepository.findByAuthUserIdAndActiveTrue(userId)
                .orElseThrow(()-> new EntityNotFoundException("User not found with id: " + userId));

        userEntity.desactivateUser();

    }

    @Override
    public void createUserWithNoPassword(User user) {
        UserEntity userEntity = userPersistenceMapper.fromUserDomainWithNoPasswordToUserEntity(user);

        Set<RoleEntity> roles = roleRepository.findAllByRoleIdIn(user.getIdsRoles());

        userEntity.relationshipHelperUserRoleEntity(roles);

        userRepository.save(userEntity);
    }

    @Override
    public void setUserPassword(UUID authUserId, String password) {
        UserEntity user = userRepository.findByAuthUserIdAndActiveTrue(authUserId)
                .orElseThrow(()-> new EntityNotFoundException("User not found with id: " + authUserId));

        user.setPassword(password);
    }

    @Override
    public UserResult findById(UUID userId) {
        UserEntity userEntity = userRepository.findByAuthUserIdAndActiveTrue(userId)
                .orElseThrow(()-> new EntityNotFoundException("User not found with id: " + userId));


        return userPersistenceMapper.fromUserEntityToUserResult(userEntity);
    }

    @Override
    public Optional<String> findEmailByAuthUserId(UUID authUserId) {
        return userRepository.findEmailByAuthUserId(authUserId);
    }

    @Override
    public void activate(UUID userId) {
        UserEntity userEntity = userRepository.findByAuthUserIdAndActiveFalse(userId)
                .orElseThrow(()-> new EntityNotFoundException("Desactived user not found with id: " + userId));

        userEntity.activateUser();
    }

    @Override
    public void updateUser(String encryptedPassword, UUID authUserId, UpdateUserCommand command) {
        UserEntity userEntity = userRepository.findByAuthUserIdAndActiveTrue(authUserId)
                .orElseThrow(()-> new EntityNotFoundException("User not found with id: " + authUserId));

        userPersistenceMapper.updateUserFromUpdateCommand(command, encryptedPassword, userEntity);
    }

    @Override
    public boolean existByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public PageResult<UserResult> findAllActivedUsers(PageQueryCommand pageQueryCommand) {
        Pageable pageable = buildPageable(pageQueryCommand);
        Page<UserEntity> userEntities = userRepository.findAllByActiveTrue(pageable);


        return new PageResult<UserResult>(
                userEntities.getContent().stream().map(
                        userPersistenceMapper::fromUserEntityToUserResult
                ).toList(),
               userEntities.getNumber(),
                userEntities.getSize(),
                userEntities.getTotalElements(),
                userEntities.getTotalPages()
        );
    }

    @Override
    public PageResult<UserResult> findAllUsers(PageQueryCommand pageQueryCommand) {
        Pageable pageable = buildPageable(pageQueryCommand);
        Page<UserEntity> userEntities = userRepository.findAll(pageable);


        return new PageResult<UserResult>(
                userEntities.getContent().stream().map(
                        userPersistenceMapper::fromUserEntityToUserResult
                ).toList(),
                userEntities.getNumber(),
                userEntities.getSize(),
                userEntities.getTotalElements(),
                userEntities.getTotalPages()
        );
    }

    @Override
    public void executeDeleteUser(UUID authUserId) {
        UserEntity userEntity = userRepository.findById(authUserId)
                .orElseThrow(()-> new EntityNotFoundException("User not found with id: " + authUserId));

        userRepository.delete(userEntity);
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
