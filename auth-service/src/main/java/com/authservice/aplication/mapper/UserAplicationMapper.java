package com.authservice.aplication.mapper;


import com.authservice.aplication.dto.commands.CreateUserCommand;
import com.authservice.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserAplicationMapper {





    @Mapping(target = "authUserId", ignore = true)
    @Mapping(target = "username", source = "createUserCommand.username")
    @Mapping(target = "email", source = "createUserCommand.email")
    @Mapping(target = "profilePhoto", source = "createUserCommand.profile_photo")
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "desactivatedAt",  ignore = true)
    @Mapping(target = "activatedAt",  ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User createUserFromCreateUserCommandWithRole(CreateUserCommand createUserCommand);


}
