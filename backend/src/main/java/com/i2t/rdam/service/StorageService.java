package com.i2t.rdam.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Abstracción del storage de archivos.
 * En dev usa LocalStorageServiceImpl (carpeta uploads/).
 * En producción se puede cambiar a S3/MinIO sin tocar el resto del código.
 */
public interface StorageService {

    /**
     * Guarda un archivo y retorna el path/clave de almacenamiento.
     * 
     * @param file    archivo a guardar
     * @param subpath subdirectorio relativo (ej: "solicitudes/42")
     * @return clave única del archivo guardado
     */
    String store(MultipartFile file, String subpath);

    /**
     * Guarda contenido en bytes y retorna el path/clave de almacenamiento.
     *
     * @param fileContent contenido del archivo
     * @param filename    nombre deseado del archivo
     * @param subpath     subdirectorio relativo
     * @return clave única del archivo guardado
     */
    String store(byte[] fileContent, String filename, String subpath);

    /**
     * Retorna la URL de descarga para un archivo guardado.
     * 
     * @param storageKey clave retornada por store()
     * @return URL o path accesible para descargar el archivo
     */
    String getUrl(String storageKey);

    /**
     * Elimina un archivo del storage.
     * 
     * @param storageKey clave retornada por store()
     */
    void delete(String storageKey);
}
