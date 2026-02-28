package com.athari.raqami.service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3Service {

    private final AmazonS3 amazonS3;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public String uploadFile(MultipartFile file, Long userId) {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";

        String key = "certificates/" + userId + "/" + UUID.randomUUID() + extension;

        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(file.getSize());

            PutObjectRequest putRequest = new PutObjectRequest(
                    bucketName, key, file.getInputStream(), metadata);
            amazonS3.putObject(putRequest);

            return amazonS3.getUrl(bucketName, key).toExternalForm();

        } catch (IOException e) {
            throw new RuntimeException("فشل رفع الملف: " + e.getMessage());
        }
    }

    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank())
            return;
        try {
            String key = fileUrl.substring(fileUrl.indexOf("certificates/"));
            amazonS3.deleteObject(bucketName, key);
        } catch (Exception ignored) {
            // Log and continue
        }
    }
}
