package com.hospital.clinical.file.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MinioProperties.class)
public class MinioConfig {

    @Bean
    MinioClient minioClient(MinioProperties properties) {
        return MinioClient.builder()
            .endpoint(properties.endpoint())
            .credentials(properties.accessKey(), properties.secretKey())
            .build();
    }

    @Bean
    @ConditionalOnProperty(
        prefix = "app.storage.minio",
        name = "initialize-bucket",
        havingValue = "true",
        matchIfMissing = true
    )
    ApplicationRunner initializeMedicalFilesBucket(
            MinioClient client, MinioProperties properties) {
        return args -> {
            boolean exists = client.bucketExists(
                BucketExistsArgs.builder().bucket(properties.bucket()).build());
            if (!exists) {
                client.makeBucket(
                    MakeBucketArgs.builder().bucket(properties.bucket()).build());
            }
        };
    }
}
