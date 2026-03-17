package com.i2t.rdam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Punto de entrada principal de la aplicación RDAM.
 * Sistema de Gestión de Solicitudes y Certificados Digitales.
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
@EnableAsync
public class RdamBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(RdamBackendApplication.class, args);
    }
}
