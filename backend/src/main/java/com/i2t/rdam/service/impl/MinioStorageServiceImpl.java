package com.i2t.rdam.service.impl;

import com.i2t.rdam.service.StorageService;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "storage.provider", havingValue = "minio")
public class MinioStorageServiceImpl implements StorageService {

    @Value("${storage.minio.endpoint}")
    private String endpoint;

    @Value("${storage.minio.access-key}")
    private String accessKey;

    @Value("${storage.minio.secret-key}")
    private String secretKey;

    @Value("${storage.minio.bucket}")
    private String bucket;

    @Value("${storage.signed-url-expiration:1}")
    private int urlExpirationHours;

    private MinioClient minioClient;

    @PostConstruct
    public void init() {
        this.minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();

        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("Bucket de MinIO creado: {}", bucket);
            } else {
                log.info("Conectado al bucket de MinIO: {}", bucket);
            }
        } catch (Exception e) {
            log.error("Error al inicializar cliente MinIO", e);
            throw new RuntimeException("No se pudo conectar con MinIO", e);
        }
    }

    @Override
    public String store(MultipartFile file, String subpath) {
        try {
            return uploadStream(file.getInputStream(), file.getOriginalFilename(), file.getSize(),
                    file.getContentType(), subpath);
        } catch (Exception e) {
            throw new RuntimeException("Error al leer MultipartFile para MinIO", e);
        }
    }

    @Override
    public String store(byte[] fileContent, String filename, String subpath) {
        ByteArrayInputStream bais = new ByteArrayInputStream(fileContent);
        return uploadStream(bais, filename, fileContent.length, "application/pdf", subpath);
    }

    private String uploadStream(InputStream inputStream, String originalFilename, long size, String contentType,
            String subpath) {
        try {
            String filename = UUID.randomUUID() + "_" + sanitize(originalFilename);
            String storageKey = subpath.isEmpty() ? filename : subpath + "/" + filename;

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .stream(inputStream, size, -1)
                            .contentType(contentType)
                            .build());

            log.debug("Archivo subido a MinIO en: {}", storageKey);
            return storageKey;
        } catch (Exception e) {
            throw new RuntimeException("Falló la subida a MinIO", e);
        }
    }

    @Override
    public String getUrl(String storageKey) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucket)
                            .object(storageKey)
                            .expiry(urlExpirationHours, TimeUnit.HOURS)
                            .build());
        } catch (Exception e) {
            log.error("No se pudo generar Presigned URL para: {}", storageKey, e);
            throw new RuntimeException("No se pudo generar enlace de descarga", e);
        }
    }

    @Override
    public void delete(String storageKey) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(storageKey)
                            .build());
            log.debug("Objeto de MinIO eliminado: {}", storageKey);
        } catch (Exception e) {
            log.error("Fallo quitando el objeto en MinIO: {}", storageKey, e);
        }
    }

    private String sanitize(String filename) {
        if (filename == null)
            return "archivo";
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
