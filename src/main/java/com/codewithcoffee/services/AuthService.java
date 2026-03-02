package com.codewithcoffee.services;

import com.codewithcoffee.dto.user.UserResponseDto;
import com.codewithcoffee.dto.auth.UserSignupRequest;
import com.codewithcoffee.entities.User;
import com.codewithcoffee.exceptions.UserAlreadyExistsException;

public interface AuthService {

    public UserResponseDto addUser(UserSignupRequest user) throws UserAlreadyExistsException;

    public User updateUser(UserSignupRequest user);

    public boolean existsByUsername(String username);

    public boolean existsByEmail(String email);
}
