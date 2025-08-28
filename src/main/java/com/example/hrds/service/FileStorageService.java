package com.example.hrds.service;

import com.example.hrds.domain.entity.FileStorage;
import com.example.hrds.repository.FileStorageRepository;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.security.MessageDigest;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FileStorageService {

    private final FileStorageRepository fileStorageRepository;
    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    public FileStorage saveFile(byte[] content, String filename, String contentType) {
        try {
            createBucketIfNotExists();

            String path = generateFilePath(filename);

            String checksum = calculateChecksum(content);

            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(path)
                    .stream(new ByteArrayInputStream(content), content.length, -1)
                    .contentType(contentType)
                    .build()
            );

            FileStorage fileStorage = new FileStorage();
            fileStorage.setFilename(generateUniqueFilename(filename));
            fileStorage.setOriginalFilename(filename);
            fileStorage.setPath(path);
            fileStorage.setContentType(contentType);
            fileStorage.setSizeBytes((long) content.length);
            fileStorage.setChecksum(checksum);

            return fileStorageRepository.save(fileStorage);

        } catch (Exception e) {
            log.error("Failed to save file", e);
            throw new RuntimeException("Failed to save file", e);
        }
    }

    public FileStorage saveFile(MultipartFile file) {
        try {
            return saveFile(
                file.getBytes(),
                file.getOriginalFilename(),
                file.getContentType()
            );
        } catch (Exception e) {
            log.error("Failed to save multipart file", e);
            throw new RuntimeException("Failed to save file", e);
        }
    }

    public byte[] getFileContent(UUID fileId) {
        try {
            FileStorage fileStorage = fileStorageRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found"));

            GetObjectResponse response = minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileStorage.getPath())
                    .build()
            );

            return response.readAllBytes();

        } catch (Exception e) {
            log.error("Failed to get file content", e);
            throw new RuntimeException("Failed to get file content", e);
        }
    }

    public String getPresignedUrl(UUID fileId) {
        try {
            FileStorage fileStorage = fileStorageRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found"));

            return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucketName)
                    .object(fileStorage.getPath())
                    .expiry(3600)
                    .build()
            );

        } catch (Exception e) {
            log.error("Failed to generate presigned URL", e);
            throw new RuntimeException("Failed to generate presigned URL", e);
        }
    }

    private void createBucketIfNotExists() {
        try {
            boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build()
            );

            if (!exists) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(bucketName).build()
                );
                log.info("Created bucket: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("Failed to create bucket", e);
            throw new RuntimeException("Failed to create bucket", e);
        }
    }

    private String generateFilePath(String filename) {
        String extension = getFileExtension(filename);
        return String.format("documents/%s/%s%s",
            java.time.LocalDate.now().toString(),
            UUID.randomUUID().toString(),
            extension
        );
    }

    private String generateUniqueFilename(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        return UUID.randomUUID().toString() + extension;
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    private String calculateChecksum(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("Failed to calculate checksum", e);
            return null;
        }
    }
}
