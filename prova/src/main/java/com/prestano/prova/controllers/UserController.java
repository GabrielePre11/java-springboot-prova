package com.prestano.prova.controllers;

import com.prestano.prova.dtos.NameRequestDTO;
import com.prestano.prova.dtos.ResponseDTOs;
import com.prestano.prova.dtos.UserDTO;
import com.prestano.prova.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    public UserController (UserService userService) {
        this.userService = userService;
    }

    // GET: All Users
    @GetMapping("/")
    public ResponseEntity<ResponseDTOs.AllUsersResponse> getAllUsers() {
        try {
            List<UserDTO> users = userService.findAllUsers();

            /*
             * Differently from JS and TS (Express), where we can create dynamic objects,
             * in Java we need to create a new object and instantiate it,
             * and we can't return an array and an integer in the same response.
             * We can do that by creating a normal class or a record.
             *
             * A Record is a concise class that is used to store data, it is immutable,
             * creates automatically the constr()., getters and setters, and it is used to return multiple values.
             */

            ResponseDTOs.AllUsersResponse response = new ResponseDTOs.AllUsersResponse(users, users.size());
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    // GET: Single User by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id) {
        UserDTO user = userService.getUser(id);
        return ResponseEntity.status(HttpStatus.OK).body(user);
    }

    // POST: Change Name
    @PutMapping("/change-name/{id}")
    public ResponseEntity<?> changeName(@PathVariable Long id, @Valid @RequestBody NameRequestDTO nameRequestDTO) {
        try {
            UserDTO user = userService.changeName(id, nameRequestDTO);

            ResponseDTOs.ResponseWithMessage<UserDTO> response = new ResponseDTOs.ResponseWithMessage<>(
                    user, "Name of the user " + user.id() + " changed successfully.");

            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            // Return the body with the error to the client
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}