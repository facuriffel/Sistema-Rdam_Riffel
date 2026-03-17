# 🐳 Guía de Ejecución con Docker - RDAM

Este proyecto está completamente "dockerizado", lo que permite levantar toda la infraestructura y los servicios (Frontend, Backend, Base de Datos, Almacenamiento, Emails y Pasarela de Pagos) con un solo comando.

---

## 🚀 Requisitos Previos

- Tener instalado **Docker** y **Docker Compose**.
- No es necesario tener instalado Java, Maven ni Node.js en la máquina host.

---

## 🛠️ Comandos de Control

Ejecutar estos comandos desde la carpeta raíz del proyecto:

### Levantar todo el sistema
```bash
docker compose up --build -d
```
> El flag `--build` asegura que se reconstruyan las imágenes con los últimos cambios del código. El flag `-d` corre los servicios en segundo plano.

### Ver el estado de los servicios
```bash
docker compose ps
```

### Ver logs en tiempo real (útil para debug)
```bash
docker compose logs -f
```

### Detener el sistema
```bash
docker compose down
```

### Limpieza total (Borrar contenedores y datos de la DB)
```bash
docker compose down -v
```

---

## 🌐 Direcciones de Acceso (Localhost)

Una vez que los contenedores estén corriendo, se puede acceder a los siguientes servicios desde tu navegador:

| Servicio | URL de Acceso | Descripción |
| :--- | :--- | :--- |
| **Página Web (Frontend)** | [http://localhost:5173](http://localhost:5173) | Interfaz de usuario principal. |
| **Backend API** | [http://localhost:8080/api](http://localhost:8080/api) | Base URL de la API REST. |
| **Documentación API** | [http://localhost:8080/api/docs](http://localhost:8080/api/docs) | Swagger UI interactivo. |
| **MailHog (Bandeja Email)** | [http://localhost:8025](http://localhost:8025) | Intercepta todos los correos enviados. |
| **Adminer (Gestor DB)** | [http://localhost:8090](http://localhost:8090) | Interfaz web para la base MySQL. |
| **MinIO (S3 Console)** | [http://localhost:9001](http://localhost:9001) | Gestión de archivos (`minioadmin` / `minioadmin`). |
| **PlusPagos Mock** | [http://localhost:3000](http://localhost:3000) | Simulador de pasarela de pagos. |

---

## 🏗️ Arquitectura del Despliegue

- **Frontend**: Servido mediante **Nginx** (puerto 5173).
- **Backend**: Aplicación **Spring Boot / Java 21** (puerto 8080).
- **Base de Datos**: **MySQL 8** (puerto interno 3306, mapeado al 3307 externo).
- **Almacenamiento**: **MinIO** para persistencia de documentos y certificados.
- **Red Interna**: Todos los componentes se comunican a través de una red privada de Docker llamada `rdam-network`.

---
**Desarrollado para el Campus de Verano 2026 - i2T Software Factory**
