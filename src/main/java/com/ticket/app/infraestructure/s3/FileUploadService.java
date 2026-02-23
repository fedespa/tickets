package com.ticket.app.infraestructure.s3;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final IS3Service s3Service;
    private final Set<String> allowedExtensions = Set.of("jpg", "jpeg", "png", "webp");

    @Value("${aws.region}")
    private String region;

    public String uploadFile(MultipartFile file, String bucketName) {

        if (file == null || file.isEmpty()) {
            return null;
        }

        try {
            String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            String extension = StringUtils.getFilenameExtension(originalFileName);

            if (extension == null) {
                throw new IllegalArgumentException("Archivo sin extensión");
            }

            if (!allowedExtensions.contains(extension.toLowerCase())) {
                throw new IllegalStateException("Extensión no permitida: " + extension);
            }

            long maxSize = 5 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                throw new IllegalStateException("El archivo es demasiado grande");
            }

            String fileName = UUID.randomUUID() + "." + extension;

            Boolean result = s3Service.uploadFile(
                    fileName,
                    file.getInputStream(),
                    file.getSize(),
                    file.getContentType(),
                    bucketName
            );

            if (!result) {
                throw new IllegalStateException("Error al cargar la imagen.");
            }

            return "https://" + bucketName + ".s3." + this.region + ".amazonaws.com/" + fileName;
        } catch (IOException ex) {
            throw new FileUploadServiceException("Error leyendo el archivo.");
        }

    }

}
