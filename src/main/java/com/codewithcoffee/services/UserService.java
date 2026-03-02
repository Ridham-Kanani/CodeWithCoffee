package com.codewithcoffee.services;

import com.codewithcoffee.entities.User;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public interface UserService {

    public User currentUser();

    public User uploadProfileImage(MultipartFile multipartFile) throws IOException;
}
