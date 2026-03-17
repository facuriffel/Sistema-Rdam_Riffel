package com.i2t.rdam.service.impl;

import com.i2t.rdam.service.StorageService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Implementación de StorageService que guarda los archivos en disco local.
 * Útil para desarrollo. En producción reemplazar con S3ServiceImpl.
 *
 * Los archivos se guardan en: ./uploads/{subpath}/{uuid}_{nombreOriginal}
 * La URL de descarga apunta a: /api/storage/{storageKey}
 */
@Slf4j
@Service
public class LocalStorageServiceImpl implements StorageService {

    @Value("${storage.local.path:uploads}")
    private String uploadPath;

    @Value("${app.url.backend}")
    private String backendUrl;

    private Path baseDir;

    @PostConstruct
    public void init() {
        baseDir = Paths.get(uploadPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(baseDir);
            log.info("Storage local inicializado en: {}", baseDir);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de uploads: " + baseDir, e);
        }
    }

    @Override
    public String store(MultipartFile file, String subpath) {
        try {
            return saveToFileSystem(file.getBytes(), file.getOriginalFilename(), subpath);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo: " + file.getOriginalFilename(), e);
        }
    }

    @Override
    public String store(byte[] fileContent, String filename, String subpath) {
        return saveToFileSystem(fileContent, filename, subpath);
    }

    private String saveToFileSystem(byte[] content, String originalFilename, String subpath) {
        try {
            String filename = UUID.randomUUID() + "_" + sanitize(originalFilename);
            String storageKey = subpath + "/" + filename;

            Path destDir = baseDir.resolve(subpath);
            Files.createDirectories(destDir);

            Path dest = destDir.resolve(filename);
            Files.write(dest, content);

            log.debug("Archivo guardado: {}", storageKey);
            return storageKey;
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo: " + originalFilename, e);
        }
    }

    @Override
    public String getUrl(String storageKey) {
        // En dev retorna URL pública al endpoint /storage/{key}
        return backendUrl + "/api/storage/" + storageKey;
    }

    @Override
    public void delete(String storageKey) {
        try {
            Path file = baseDir.resolve(storageKey);
            Files.deleteIfExists(file);
            log.debug("Archivo eliminado: {}", storageKey);
        } catch (IOException e) {
            log.warn("No se pudo eliminar el archivo: {}", storageKey);
        }
    }

    private String sanitize(String filename) {
        if (filename == null)
            return "archivo";
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
