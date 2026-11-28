package com.authservice.aplication.dto.commands;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserCommand(
        @Size(min = 8, max = 50, message = "Username must be between 8 and 50 characters")
        String username,

        @Email(message = "Email has to be valid")
        String email,

        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character"
        )
        String password
) {
    public UpdateUserCommand {
        if (username != null && username.isBlank()) {
            username = null;
        }

        if (email != null && email.isBlank()) {
            email = null;
        }

        if (password != null && password.isBlank()) {
            password = null;
        }
    }
}