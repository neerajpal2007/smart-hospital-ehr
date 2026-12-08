package com.hospital.clinical.file.service;

import com.hospital.clinical.file.config.MinioProperties;
import io.minio.*;
import io.minio.errors.ErrorResponseException;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Service
public class MinioStorageService {
    private final MinioClient client;
    private final MinioProperties properties;

    public MinioStorageService(MinioClient client, MinioProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    public void put(String objectKey, byte[] bytes, String contentType) throws Exception {
        try (InputStream input = new ByteArrayInputStream(bytes)) {
            client.putObject(PutObjectArgs.builder()
                .bucket(properties.bucket())
                .object(objectKey)
                .stream(input, bytes.length, -1)
                .contentType(contentType)
                .build());
        }
    }

    public byte[] get(String objectKey) throws Exception {
        try (InputStream input = client.getObject(GetObjectArgs.builder()
                .bucket(properties.bucket()).object(objectKey).build())) {
            return input.readAllBytes();
        }
    }

    public void deleteQuietly(String objectKey) {
        try {
            client.removeObject(RemoveObjectArgs.builder()
                .bucket(properties.bucket()).object(objectKey).build());
        } catch (Exception ignored) {
            // A cleanup failure must not hide the original persistence error.
        }
    }
}
