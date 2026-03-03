package com.prestano.prova.mappers;

import com.prestano.prova.dtos.UserDTO;
import com.prestano.prova.entities.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDTO toDTO(UserEntity userEntity);
}
