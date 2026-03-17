package com.i2t.rdam.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Controlador que sirve archivos subidos por los ciudadanos (documentos adjuntos).
 * Los archivos se guardan en disco local y se acceden via GET /storage/**
 *
 * Requiere autenticación JWT (por defecto — no está en PUBLIC_URLS).
 * La URL generada por LocalStorageServiceImpl es: /api/storage/{storageKey}
 */
@Slf4j
@RestController
@RequestMapping("/storage")
public class StorageController {

    @Value("${storage.local.path:uploads}")
    private String uploadPath;

    /**
     * Sirve cualquier archivo bajo /storage/**.
     * Ej: GET /api/storage/solicitudes/42/uuid_DNI_frente.jpg
     */
    @GetMapping("/**")
    public ResponseEntity<Resource> serveFile(HttpServletRequest request) {
        try {
            // Extraer la clave del storage quitando el prefijo /storage/
            String servletPath = request.getServletPath(); // /storage/solicitudes/42/file.pdf
            if (!servletPath.startsWith("/storage/")) {
                return ResponseEntity.badRequest().build();
            }
            String storageKey = URLDecoder.decode(
                    servletPath.substring("/storage/".length()),
                    StandardCharsets.UTF_8
            );

            // Seguridad: normalizar path y verificar que está dentro de uploadPath
            Path base = Paths.get(uploadPath).toAbsolutePath().normalize();
            Path filePath = base.resolve(storageKey).normalize();

            if (!filePath.startsWith(base)) {
                log.warn("Intento de path traversal detectado: {}", storageKey);
                return ResponseEntity.badRequest().build();
            }

            if (!Files.exists(filePath)) {
                log.debug("Archivo no encontrado: {}", filePath);
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(filePath);

            // Detectar MIME type
            String contentType;
            try {
                contentType = Files.probeContentType(filePath);
            } catch (Exception e) {
                contentType = null;
            }
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            String filename = filePath.getFileName().toString();
            // Quitar el prefijo UUID del nombre para la descarga
            String downloadName = filename.contains("_") ? filename.substring(filename.indexOf('_') + 1) : filename;

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + downloadName + "\"")
                    .body(resource);

        } catch (Exception e) {
            log.error("Error al servir archivo", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
