# RDAM Backend — Setup Guide

## Sistema de Gestión de Solicitudes y Certificados Digitales
**Stack**: Java 21 · Spring Boot 3.2 · MySQL 8 · Flyway · JWT · MinIO · Redis

---

## ⚙️ Requisitos Previos

| Herramienta | Versión mínima |
|-------------|---------------|
| JDK         | 21+           |
| Maven       | 3.9+          |
| Docker      | 24+           |
| Docker Compose | 2.x        |

---

## 🚀 Inicio Rápido

### 1. Clonar y configurar variables de entorno

```bash
git clone https://github.com/tu-org/rdam.git
cd rdam/backend

# Copiar y editar variables de entorno
cp .env.example .env
# Editar .env con tus valores (ver sección Variables de Entorno)
```

### 2. Levantar infraestructura con Docker

```bash
# Desde la raíz del proyecto (rdam/)
docker compose up -d

# Verificar que los servicios están corriendo
docker compose ps
```

Servicios disponibles:

| Servicio  | URL                         | Credenciales         |
|-----------|-----------------------------|----------------------|
| MySQL     | `localhost:3306`            | rdam_user / rdam_pass |
| MinIO API | `http://localhost:9000`     | minioadmin / minioadmin |
| MinIO UI  | `http://localhost:9001`     | minioadmin / minioadmin |
| Redis     | `localhost:6379`            | —                    |
| Adminer   | `http://localhost:8090`     | —                    |

### 3. Ejecutar el backend

```bash
# Con Maven Wrapper
./mvnw spring-boot:run

# Con Maven instalado
mvn spring-boot:run

# Con variables de entorno desde .env (PowerShell en Windows)
Get-Content .env | ForEach-Object {
    if ($_ -match '^([^#][^=]*)=(.*)$') { [System.Environment]::SetEnvironmentVariable($matches[1], $matches[2]) }
}
mvn spring-boot:run
```

El backend estará disponible en: **`http://localhost:8080/api`**

### 4. Verificar que funciona

```bash
# Health check
curl http://localhost:8080/api/actuator/health

# Swagger UI
# Abrir en navegador: http://localhost:8080/api/docs
```

---

## 🏗️ Estructura del Proyecto

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/i2t/rdam/
│   │   │   ├── RdamBackendApplication.java   # Punto de entrada
│   │   │   ├── config/                        # Configuraciones Spring
│   │   │   │   ├── SecurityConfig.java        # Spring Security + JWT
│   │   │   │   ├── CorsConfig.java            # CORS
│   │   │   │   └── SwaggerConfig.java         # OpenAPI 3.0
│   │   │   ├── security/                      # Capa de seguridad
│   │   │   │   ├── JwtService.java            # Generación/validación JWT
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── UserDetailsServiceImpl.java
│   │   │   ├── controller/                    # @RestController
│   │   │   ├── service/                       # Lógica de negocio
│   │   │   ├── repository/                    # Spring Data JPA
│   │   │   ├── model/                         # Entidades JPA
│   │   │   │   └── Usuario.java
│   │   │   ├── dto/                           # Request/Response DTOs
│   │   │   ├── mapper/                        # MapStruct mappers
│   │   │   └── exception/                     # Manejo de errores
│   │   │       ├── GlobalExceptionHandler.java
│   │   │       ├── ResourceNotFoundException.java
│   │   │       └── BusinessException.java
│   │   └── resources/
│   │       ├── application.yml                # Config principal (dev)
│   │       ├── application-prod.yml           # Config producción
│   │       ├── db/migration/                  # Migraciones Flyway
│   │       │   ├── V1__init_schema.sql        # Schema inicial
│   │       │   └── V2__seed_data.sql          # Datos de prueba
│   │       └── templates/                     # Templates Thymeleaf (emails)
│   └── test/
│       └── java/com/i2t/rdam/               # Tests unitarios e integración
├── .env.example                               # Variables de entorno (plantilla)
└── pom.xml                                    # Dependencias Maven
```

---

## 🔐 Variables de Entorno

Copiar `.env.example` a `.env` y completar:

| Variable | Descripción | Ejemplo |
|----------|-------------|---------|
| `DB_URL` | JDBC URL de MySQL | `jdbc:mysql://localhost:3306/rdam_dev` |
| `DB_USERNAME` | Usuario de BD | `rdam_user` |
| `DB_PASSWORD` | Password de BD | `rdam_pass` |
| `JWT_SECRET` | Secret de 64+ chars | `openssl rand -hex 64` |
| `MINIO_ENDPOINT` | URL de MinIO | `http://localhost:9000` |
| `PASARELA_SECRET` | Secret webhook pago | Compartido con la pasarela |
| `MAIL_USERNAME` | Email para envíos | `tu@gmail.com` |

---

## 🧪 Tests

```bash
# Unitarios
mvn test

# Con reporte de cobertura (JaCoCo)
mvn verify

# Tests de integración específicos
mvn test -Dtest=AuthControllerTest
```

---

## 🐳 Docker (Producción)

```bash
# Build de imagen
mvn package -DskipTests
docker build -t rdam-backend:latest .

# Con perfil de producción
docker run -e SPRING_PROFILES_ACTIVE=prod \
           -e DB_URL=... \
           -e JWT_SECRET=... \
           -p 8080:8080 rdam-backend:latest
```

---

## 📋 Endpoints Principales

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/auth/login` | Login → JWT | No |
| POST | `/auth/registro-ciudadano` | Registro | No |
| GET | `/auth/me` | Usuario actual | JWT |
| GET | `/solicitudes/mis-solicitudes` | Mis solicitudes | CIUDADANO |
| POST | `/solicitudes` | Crear solicitud | CIUDADANO |
| GET | `/solicitudes/dashboard` | Dashboard interno | REVISOR/ADMIN |
| POST | `/webhooks/pago-confirmado` | Callback pago | No (firmado) |

Documentación completa: `http://localhost:8080/api/docs`

---

*i2T Software Factory | Campus de Verano 2026*
