package com.i2t.rdam.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de Swagger / OpenAPI 3.0
 * Acceder en: http://localhost:8080/api/docs
 */
@Configuration
public class SwaggerConfig {

        private static final String SECURITY_SCHEME_NAME = "bearerAuth";

        @Value("${app.url.backend:http://localhost:8080}")
        private String backendUrl;

        @Bean
        public OpenAPI rdamOpenAPI() {
                return new OpenAPI()
                                .info(new Info()
                                                .title("RDAM API")
                                                .description("""
                                                                Sistema de Gestión de Solicitudes y Certificados Digitales.

                                                                **i2T Software Factory | Campus de Verano 2026**

                                                                ### Flujo de autenticación
                                                                1. Usar `POST /auth/login` con email y contraseña
                                                                2. Copiar el `token` de la respuesta
                                                                3. Hacer click en **Authorize** e ingresar `Bearer <token>`

                                                                ### Roles del sistema
                                                                - **CIUDADANO**: Puede crear solicitudes, subir documentos y realizar pagos
                                                                - **REVISOR**: Puede tomar solicitudes, aprobar o rechazar, y emitir certificados
                                                                - **ADMIN**: Acceso completo + gestión de usuarios y tipos de certificado
                                                                """)
                                                .version("1.0.0")
                                                .contact(new Contact()
                                                                .name("i2T Software Factory")
                                                                .email("dev@i2t.com.ar")
                                                                .url("https://i2t.com.ar"))
                                                .license(new License()
                                                                .name("Uso interno — Campus 2026")
                                                                .url("https://i2t.com.ar")))
                                .servers(List.of(
                                                new Server().url(backendUrl + "/api")
                                                                .description("Servidor local (dev)"),
                                                new Server().url("https://api.rdam.gob.ar").description("Producción")))
                                // JWT global para todos los endpoints protegidos
                                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                                .components(new Components()
                                                .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                                                new SecurityScheme()
                                                                                .name(SECURITY_SCHEME_NAME)
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")
                                                                                .description("Ingresá el token JWT obtenido del endpoint /auth/login")));
        }
}
