package com.authservice.infrastructure.adapters.out.persistence.mapper;

import com.authservice.aplication.dto.commands.UpdateUserCommand;
import com.authservice.aplication.dto.results.UserResult;
import com.authservice.domain.model.User;
import com.authservice.infrastructure.adapters.out.persistence.entity.RoleEntity;
import com.authservice.infrastructure.adapters.out.persistence.entity.UserEntity;
import org.mapstruct.*;


@Mapper(componentModel = "spring")
public interface UserPersistenceMapper {


    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "password", source = "encryptedPassword")
    UserEntity fromUserDomainToUserEntity(User user,  String encryptedPassword);

    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "password", ignore = true)
    UserEntity fromUserDomainWithNoPasswordToUserEntity(User user);


    @Mapping(target = "profile_photo", source = "userEntity.profilePhoto")
    UserResult fromUserEntityToUserResult(UserEntity userEntity);




    @Mapping(target = "activatedAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "authUserId",  ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "desactivatedAt",  ignore = true)
    @Mapping(target = "profilePhoto", ignore = true)
    @Mapping(target = "roles",  ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "password",  source = "encryptedPassword")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserFromUpdateCommand(UpdateUserCommand command,String encryptedPassword, @MappingTarget UserEntity userEntity);



    default String roleToRolName(RoleEntity role) {
        if (role == null || role.getRoleName() == null) {
            return null;
        }
        return role.getRoleName().name();
    }



}
