package com.ticket.app.infraestructure.s3;

import java.io.InputStream;
import java.util.List;

public interface IS3Service {

    String createBucket(String bucketName);

    String checkIfBucketExists(String bucketName);

    List<String> listBuckets();

    Boolean uploadFile( String fileName,
                        InputStream inputStream,
                        long contentLength,
                        String contentType,
                        String bucketName);

}
