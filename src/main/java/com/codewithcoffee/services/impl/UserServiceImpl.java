package com.codewithcoffee.services.impl;

import com.cloudinary.Cloudinary;
import com.codewithcoffee.entities.User;
import com.codewithcoffee.exceptions.FileUploadException;
import com.codewithcoffee.repositories.UserRepository;
import com.codewithcoffee.services.FileStorageService;
import com.codewithcoffee.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public User currentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();

        if (principal instanceof UserDetails userDetails) {
            return userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found in database"));
        }

        if (principal instanceof User user) {
            return user;
        }

        throw new IllegalStateException("Unsupported principal type: " + principal.getClass());

    }

    @Override
    public User uploadProfileImage(MultipartFile file) throws IOException {

        try {
            User user = currentUser();
            String profileImagePublicId = currentUser().getCloudinaryImagePublicId();
            if (profileImagePublicId!=null) {
                fileStorageService.deleteFile("code_with_coffee/users_profile_image/"+profileImagePublicId);
            }

            // generate random id
            String fileName = UUID.randomUUID().toString().substring(0, 8);
            String url = fileStorageService.uploadFile(file, "users_profile_image", fileName);

            // storing url in database
            user.setCloudinaryImagePublicId(fileName);
            user.setProfileImageUrl(url);
            userRepository.save(user);
            return user;
        } catch (Exception e) {
            throw new FileUploadException("Failed to upload profile image, Try again later");
        }

    }
}
