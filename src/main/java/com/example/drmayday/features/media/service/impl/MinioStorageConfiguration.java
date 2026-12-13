package com.example.drmayday.features.media.service.impl;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "app.storage", name = "provider", havingValue = "minio")
public class MinioStorageConfiguration {

    @Bean
    MinioClient minioClient(
            @Value("${app.storage.minio.endpoint}") String endpoint,
            @Value("${app.storage.minio.access-key}") String accessKey,
            @Value("${app.storage.minio.secret-key}") String secretKey) {
        requireCredentials(accessKey, secretKey);
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }

    /**
     * Client used only to sign download URLs. A presigned URL is bound to the host it was signed for, so it must
     * use the endpoint API clients reach (e.g. localhost:9000), not the in-Docker one (minio:9000). A fixed region
     * lets signing happen locally without a network call.
     */
    @Bean
    MinioUrlSigner minioUrlSigner(
            @Value("${app.storage.minio.public-endpoint:${app.storage.minio.endpoint}}") String publicEndpoint,
            @Value("${app.storage.minio.region:us-east-1}") String region,
            @Value("${app.storage.minio.access-key}") String accessKey,
            @Value("${app.storage.minio.secret-key}") String secretKey) {
        requireCredentials(accessKey, secretKey);
        return new MinioUrlSigner(MinioClient.builder()
                .endpoint(publicEndpoint)
                .region(region)
                .credentials(accessKey, secretKey)
                .build());
    }

    private static void requireCredentials(String accessKey, String secretKey) {
        if (accessKey.isBlank() || secretKey.isBlank()) {
            throw new IllegalStateException("MINIO_ACCESS_KEY and MINIO_SECRET_KEY must be configured");
        }
    }

    /** Wrapper so the signing client is not a second {@link MinioClient} bean competing for injection. */
    public record MinioUrlSigner(MinioClient client) {
    }
}
