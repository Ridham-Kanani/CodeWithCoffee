package com.codewithcoffee.services.impl;

import com.codewithcoffee.dto.user.UserResponseDto;
import com.codewithcoffee.dto.auth.UserSignupRequest;
import com.codewithcoffee.entities.User;
import com.codewithcoffee.exceptions.UserAlreadyExistsException;
import com.codewithcoffee.helper.UserMapper;
import com.codewithcoffee.repositories.UserRepository;
import com.codewithcoffee.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;
    
    @Override
    public UserResponseDto addUser(UserSignupRequest request) throws UserAlreadyExistsException {

        boolean existsByUsername = existsByUsername(request.getUsername());
        boolean existsByEmail = existsByEmail(request.getEmail());

        if (existsByUsername) {
            throw new UserAlreadyExistsException(400,"Username already taken by someone, please try with another username");
        }

        if (existsByEmail) {
            throw new UserAlreadyExistsException(400,"User already exists with this email");
        }

        User user = userMapper.toEntity(request);
        return  userMapper.toDto(userRepository.save(user));
    }

    @Override
    public User updateUser(UserSignupRequest user) {
        return null;
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

}
