package com.codewithcoffee.controllers;

import com.codewithcoffee.dto.auth.AuthRequest;
import com.codewithcoffee.dto.auth.UserSignupRequest;
import com.codewithcoffee.exceptions.UserAlreadyExistsException;
import com.codewithcoffee.exceptions.payload.ApiPayload;
import com.codewithcoffee.services.AuthService;
import com.codewithcoffee.utils.JWTUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication APIs", description = "Registration and Login")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private DaoAuthenticationProvider authenticationProvider;

    @Autowired
    private JWTUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> signUp(@Valid @RequestBody UserSignupRequest request) throws UserAlreadyExistsException {

        ApiPayload<Object> response = ApiPayload.builder()
                .status(200).message("User created successfully")
                .data(authService.addUser(request))
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/sign-in")
    public ResponseEntity<?> authenticate(@RequestBody AuthRequest authRequest) {
        try {
            authenticationProvider.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));
            return ResponseEntity.ok(Map.of("jwt", jwtUtil.generateJwtToken(authRequest.getUsername())));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Bad credentials : " + e.getMessage()));
        }
    }
}
