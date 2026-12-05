package com.authservice.aplication.dto.commands;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;


import java.util.Set;

public record CreateUserWithNoPasswordCommand (
        @NotBlank(message = "Username cannot be blank")
        String username,

        @NotBlank(message = "email cannot be blank")
        @Email(message = "Email has to be valid")
        String email,



        Set<Integer> idsRoles,

        String profile_photo
) {
}
