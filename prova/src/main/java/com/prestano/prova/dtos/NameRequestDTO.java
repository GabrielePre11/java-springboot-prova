package com.prestano.prova.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NameRequestDTO(
        @NotBlank(message = "Please insert a valid name.")
        @Size(min = 3, max = 10, message = "Name's length must be between 3 and 10.")
        String name
)
{}
