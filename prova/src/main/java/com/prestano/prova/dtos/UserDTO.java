package com.prestano.prova.dtos;

import com.prestano.prova.entities.Role;

public record UserDTO(Long id, String email, String name, Role role) {}
