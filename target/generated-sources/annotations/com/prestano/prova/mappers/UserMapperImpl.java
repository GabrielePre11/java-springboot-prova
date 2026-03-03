package com.prestano.prova.mappers;

import com.prestano.prova.dtos.UserDTO;
import com.prestano.prova.entities.Role;
import com.prestano.prova.entities.UserEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-02-26T15:44:56+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 25 (Oracle Corporation)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserDTO toDTO(UserEntity userEntity) {
        if ( userEntity == null ) {
            return null;
        }

        Long id = null;
        String email = null;
        String name = null;
        Role role = null;

        id = userEntity.getId();
        email = userEntity.getEmail();
        name = userEntity.getName();
        role = userEntity.getRole();

        UserDTO userDTO = new UserDTO( id, email, name, role );

        return userDTO;
    }
}
