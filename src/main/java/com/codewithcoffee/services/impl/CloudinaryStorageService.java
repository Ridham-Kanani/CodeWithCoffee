package com.codewithcoffee.services.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.codewithcoffee.exceptions.FileUploadException;
import com.codewithcoffee.services.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class CloudinaryStorageService implements FileStorageService {

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public String uploadFile(MultipartFile file, String folderName, String fileName) {
        try {
            // read the data
            byte[] data = new byte[file.getInputStream().available()];
            file.getInputStream().read(data);

            // upload image to Cloudinary Cloud Bucket
            return cloudinary.uploader()
                    .upload(data, ObjectUtils.asMap("folder", "code_with_coffee/" + folderName, "public_id", fileName, "resource_type", "auto"))
                    .get("secure_url").toString();
        } catch (Exception e) {
            throw new FileUploadException("Failed to upload image, Try again later");
        }
    }

    @Override
    @Async("taskExecutor")
    public void deleteFile(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


}
