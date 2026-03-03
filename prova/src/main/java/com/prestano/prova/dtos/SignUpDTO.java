package com.prestano.prova.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignUpDTO(
        @NotBlank(message = "Email is required.")
        @Email(message = "Email format not valid.")
        String email,

        String name,

        @NotBlank(message = "Password is required.")
        @Size(min = 6)
        String password
) {}
