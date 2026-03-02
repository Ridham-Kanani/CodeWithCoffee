package com.codewithcoffee.helper;

import com.codewithcoffee.dto.user.UserResponseDto;
import com.codewithcoffee.dto.auth.UserSignupRequest;
import com.codewithcoffee.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserMapper {

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Map User Sign Up Request to User
    public User toEntity(UserSignupRequest request) {
        User.Role role = User.Role.valueOf(User.Role.ROLE_USER.name());

        return User.builder().userId(UUID.randomUUID().toString())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();
    }

    public UserResponseDto toDto(User user) {
        return UserResponseDto.builder()
                .userId(user.getUserId())
                .profileImageUrl(user.getProfileImageUrl())
                .email(user.getEmail())
                .username(user.getUsername())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
