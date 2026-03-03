package com.prestano.prova.controllers;

import com.prestano.prova.dtos.SignInDTO;
import com.prestano.prova.dtos.SignUpDTO;
import com.prestano.prova.dtos.UserDTO;
import com.prestano.prova.entities.UserEntity;
import com.prestano.prova.repositories.UserRepository;
import com.prestano.prova.services.JWTService;
import com.prestano.prova.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserService userService;
    private final JWTService jwtService;

    public AuthController (UserService userService, JWTService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    // POST: Sign Up
    // ** to update
    @PostMapping("/sign-up")
    public ResponseEntity<UserDTO> signUp(@Valid @RequestBody SignUpDTO signUpDTO) {
        UserDTO newUser = userService.signUp(signUpDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(newUser);
    }

    // POST: Sign In
    @PostMapping("/sign-in")
    public ResponseEntity<?> signIn(@Valid @RequestBody SignInDTO signInDTO, HttpServletResponse response) {
        try {
            // User to send to the Front-End/client
            UserDTO user = userService.signIn(signInDTO);

            // Generating the token and setting it to the cookies
            String token = jwtService.generateToken(user);
            jwtService.setTokenToCookies(response, token);

            return ResponseEntity.status(HttpStatus.OK).body(user);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // POST: Sign Out / Logout
    @PostMapping("/sign-out")
    public ResponseEntity<String> signOut(HttpServletResponse response) {
        jwtService.removeTokenFromCookies(response);
        return ResponseEntity.status(HttpStatus.OK).body("User signed out successfully.");
    }
}
