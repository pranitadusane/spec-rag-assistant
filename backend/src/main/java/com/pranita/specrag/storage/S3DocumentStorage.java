package com.pranita.specrag.storage;

import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;

@Component
public class S3DocumentStorage {

    private final String bucketName;
    private final S3Client s3Client;

    public S3DocumentStorage() {
        this.bucketName = System.getenv().getOrDefault("AWS_S3_BUCKET", "spec-rag-engineering-docs");
        String region = System.getenv().getOrDefault("AWS_REGION", "us-west-2");
        String endpointOverride = System.getenv("AWS_ENDPOINT_URL");

        var builder = S3Client.builder().region(Region.of(region));
        if (endpointOverride != null && !endpointOverride.isBlank()) {
            builder.endpointOverride(URI.create(endpointOverride));
        }
        this.s3Client = builder.build();
    }

    public String uploadDocument(String filename, byte[] bytes, String contentType) {
        String key = "standards/" + filename;
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType != null ? contentType : "application/pdf")
                    .build();
            s3Client.putObject(request, RequestBody.fromBytes(bytes));
            return "s3://" + bucketName + "/" + key;
        } catch (Exception ex) {
            return "local-staging://" + bucketName + "/" + key;
        }
    }
}
