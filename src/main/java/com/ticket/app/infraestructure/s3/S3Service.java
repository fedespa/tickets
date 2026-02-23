package com.ticket.app.infraestructure.s3;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class S3Service implements IS3Service {

    private final S3Client s3Client;

    @Override
    public String createBucket(String bucketName) {

        CreateBucketResponse response = this.s3Client.createBucket(bucketBuilder -> bucketBuilder.bucket(bucketName));

        return "Bucket creado en la ubicación: " + response.location();
    }

    @Override
    public String checkIfBucketExists(String bucketName) {
        try {
            this.s3Client.headBucket(headBucket -> headBucket.bucket(bucketName));
            return "El bucket " + bucketName + " si existe";
        } catch (S3Exception ex){
            return "El bucket " + bucketName + " no existe";
        }
    }

    @Override
    public List<String> listBuckets() {
        ListBucketsResponse bucketsResponse = this.s3Client.listBuckets();

        if (bucketsResponse.hasBuckets()) {
            return bucketsResponse.buckets()
                    .stream()
                    .map(Bucket::name)
                    .toList();
        }

        return List.of();

    }

    @Override
    public Boolean uploadFile(
            String fileName,
            InputStream inputStream,
            long contentLength,
            String contentType,
            String bucketName
    ) {

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .contentType(contentType)
                .build();

        PutObjectResponse putObjectResponse = this.s3Client.putObject(
                putObjectRequest,
                RequestBody.fromInputStream(inputStream, contentLength)
        );

        return putObjectResponse.sdkHttpResponse().isSuccessful();
    }

}
