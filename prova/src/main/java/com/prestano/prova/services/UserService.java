package com.prestano.prova.services;

import com.prestano.prova.dtos.NameRequestDTO;
import com.prestano.prova.dtos.SignInDTO;
import com.prestano.prova.dtos.SignUpDTO;
import com.prestano.prova.dtos.UserDTO;
import com.prestano.prova.entities.UserEntity;
import com.prestano.prova.mappers.UserMapper;
import com.prestano.prova.repositories.UserRepository;
import jakarta.validation.Valid;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public List<UserDTO> findAllUsers() {
        return userRepository.findAll().stream().map(userMapper::toDTO).toList();
    }

    public UserDTO signUp(@RequestBody SignUpDTO signUpDTO) {
        UserEntity newUser = new UserEntity();

        // Checking if a user with the same email exists
        userRepository.findByEmail(signUpDTO.email()).ifPresent(user -> {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An account with this email already exists.");
        });

        // Encrypting the password
        String password = BCrypt.hashpw(signUpDTO.password(), BCrypt.gensalt(10));

        // If the user doesn't insert a name, a part of his email will be taken
        String name = signUpDTO.name() == null || signUpDTO.name().isBlank() ? signUpDTO.email().split("@")[0] : signUpDTO.name().trim();

        // Converting the DTO to an Entity
        newUser.setEmail(signUpDTO.email());

        // Substring might be considered as the equivalent of "slice" in JavaScript
        newUser.setName(name.substring(0, 1).toUpperCase() + name.substring(1));
        newUser.setPassword(password);

        // Saving into the repository
        UserEntity savedUser = userRepository.save(newUser);

        // Converting to a DTO again to send the response to the Front-End/client
        return userMapper.toDTO(savedUser);
    }

    public UserDTO signIn(@RequestBody SignInDTO signInDTO) {
        // Checking if a user with the email provided by the client exists
        UserEntity user = userRepository.findByEmail(signInDTO.email()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid credentials."));

        // Checking the password
        if (!BCrypt.checkpw(signInDTO.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid credentials.");
        }

        // Converting to DTO
        return userMapper.toDTO(user);
    }

    public UserDTO getUser(@PathVariable Long id) {
        UserEntity user = userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User was not found."));
        return userMapper.toDTO(user);
    }

    public UserDTO changeName(@PathVariable Long id, @Valid @RequestBody NameRequestDTO nameRequestDTO) {
        UserEntity user = userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User was not found."));

        if(user.getId() != id) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to change this user's name.");
        }

        // Checking if the name is valid
        if(nameRequestDTO.name() == null || nameRequestDTO.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid name.");
        }

        // Updating the name with the new one
        String newName = nameRequestDTO.name().trim();
        user.setName(newName);

        return userMapper.toDTO(user);
    }
}
