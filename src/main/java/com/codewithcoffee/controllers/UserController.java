package com.codewithcoffee.controllers;

import com.codewithcoffee.entities.User;
import com.codewithcoffee.exceptions.payload.ApiPayload;
import com.codewithcoffee.helper.UserMapper;
import com.codewithcoffee.services.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/user")
@Tag(name = "User APIs", description = "User profile related APIs")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentLoggedInUser() {
        User user = userService.currentUser();
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @PostMapping("/me/upload-profile-image")
    public ResponseEntity<?> uploadProfileImage(@RequestParam MultipartFile multipartFile) throws IOException {
        User user = userService.uploadProfileImage(multipartFile);
        ApiPayload<?> response = ApiPayload.builder()
                .message("Image uploaded successfully")
                .status(200)
                .data(userMapper.toDto(user))
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.ok(response);
    }
}
