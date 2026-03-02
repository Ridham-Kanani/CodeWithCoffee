package com.codewithcoffee.services;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface FileStorageService {
    public String uploadFile(MultipartFile file, String folderName, String fileName);

    public void deleteFile(String publicId);
}
