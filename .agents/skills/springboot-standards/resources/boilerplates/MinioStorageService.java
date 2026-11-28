package com.company.project.service;

import com.company.project.common.MessageConstants;
import com.company.project.util.AESUtil;
import io.minio.*;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Enterprise MinIO Object Storage Service with transparent AES-256 binary encryption.
 * Encrypts files upon upload and decrypts them on download to ensure zero plaintext data on disk.
 */
@Service
public class MinioStorageService {

    private static final Logger logger = LoggerFactory.getLogger(MinioStorageService.class);
    private static final SecretKey SECRET_KEY;

    static {
        try {
            SECRET_KEY = AESUtil.getKeyFromPassword("EnterpriseStorageSecretKey2026", "minio-salt-2026-v1");
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Could not initialize AES SecretKey for MinIO: " + e.getMessage());
        }
    }

    @Autowired(required = false)
    private MinioClient minioClient;

    @Value("${minio.bucket-name:documents}")
    private String bucketName;

    public void ensureBucketExists() {
        if (minioClient == null) {
            logger.warn("MinioClient is not configured. Skipping bucket check.");
            return;
        }
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                logger.info("MinIO bucket '{}' does not exist. Creating bucket...", bucketName);
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }
        } catch (Exception e) {
            logger.error("Error verifying/creating MinIO bucket '{}': {}", bucketName, e.getMessage());
            throw new RuntimeException(String.format(MessageConstants.MINIO_CONNECT_FAILED, e.getMessage()), e);
        }
    }

    public void upload(String objectPath, InputStream inputStream, String contentType, long size) {
        ensureBucketExists();
        try {
            byte[] rawBytes = IOUtils.toByteArray(inputStream);
            byte[] encryptedBytes = AESUtil.encryptBytesWithIv(rawBytes, SECRET_KEY);
            logger.info("Uploading AES-encrypted object '{}' to MinIO (raw: {} bytes, encrypted: {} bytes)",
                    objectPath, rawBytes.length, encryptedBytes.length);

            try (ByteArrayInputStream encryptedStream = new ByteArrayInputStream(encryptedBytes)) {
                minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(bucketName)
                                .object(objectPath)
                                .stream(encryptedStream, encryptedBytes.length, -1)
                                .contentType(contentType != null ? contentType : "application/octet-stream")
                                .build()
                );
            }
        } catch (Exception e) {
            logger.error("Error uploading encrypted object '{}': {}", objectPath, e.getMessage());
            throw new RuntimeException(String.format(MessageConstants.MINIO_UPLOAD_FAILED, e.getMessage()), e);
        }
    }

    public byte[] download(String objectPath) {
        ensureBucketExists();
        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectPath)
                        .build())) {
            byte[] encryptedBytes = IOUtils.toByteArray(stream);
            logger.info("Downloading object '{}' from MinIO (encrypted size: {} bytes). Decrypting...",
                    objectPath, encryptedBytes.length);
            return AESUtil.decryptBytesWithIv(encryptedBytes, SECRET_KEY);
        } catch (Exception e) {
            logger.error("Error downloading object '{}': {}", objectPath, e.getMessage());
            throw new RuntimeException(String.format(MessageConstants.MINIO_DOWNLOAD_FAILED, e.getMessage()), e);
        }
    }

    public void remove(String objectPath) {
        ensureBucketExists();
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectPath)
                            .build()
            );
            logger.info("Removed object '{}' from MinIO bucket '{}'", objectPath, bucketName);
        } catch (Exception e) {
            logger.error("Error removing object '{}': {}", objectPath, e.getMessage());
            throw new RuntimeException(String.format(MessageConstants.MINIO_DELETE_FAILED, e.getMessage()), e);
        }
    }
}
