package com.example.flowmanager.service;


import io.minio.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioStorageService {

    private final MinioClient minioClient;

    @Value("${minio.input-bucket}")
    private String inputBucket;

    @PostConstruct
    public void ensureInputBucketExists() {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder()
                            .bucket(inputBucket)
                            .build()
            );
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(inputBucket).build());
                log.info("Создан входной бакет в MinIO: {}", inputBucket);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Ошибка проверки/создания бакета в MinIO: " + inputBucket, e);
        }
    }

    public String uploadInputFile(MultipartFile file) {
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String objectKey = UUID.randomUUID() + "_" + originalName;

        try(InputStream is = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(inputBucket)
                            .object(objectKey)
                            .stream(is, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            log.info("Файл загружен в MinIO: {}/{}", inputBucket, objectKey);
            return objectKey;
        } catch (Exception e) {
            throw new RuntimeException("Не удалось загрузить файл в MinIO: " + originalName, e);
        }
    }

    public byte[] downloadFile(String bucket, String objectKey) {
        try(InputStream is = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectKey)
                        .build()
        )) {
            return is.readAllBytes();
        } catch (Exception e) {
            throw new RuntimeException("Не удалось скачать файл из MinIO: " + bucket + "/" + objectKey, e);
        }
    }

    public String getInputBucket() {
        return inputBucket;
    }

}
