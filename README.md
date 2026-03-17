# 🏛️ RDAM - Registro de Deudores Alimentarios Morosos

¡Bienvenido al repositorio oficial del proyecto **RDAM**! Esta plataforma ha sido desarrollada para la gestión integral de solicitudes y emisión de certificados de libre deuda alimentaria, diseñada en el marco del Campus de Verano 2026 de i2T Software Factory.

---

## 🚀 Guía de Inicio Rápido

Para que el proyecto funcione de inmediato sin necesidad de configuraciones manuales, he preparado un entorno completo basado en **Docker**.

> [!IMPORTANTE]
> Para levantar el proyecto completo y ver las direcciones de acceso, por favor dirigirse a:
> ### 🔗 [INSTRUCCIONES DE DESPLIEGUE (DOCKER)](./INSTRUCCIONES_DOCKER.md)

---

## 🛠️ Stack Tecnológico

El sistema utiliza una arquitectura moderna y robusta:

- **Frontend**: React 18 + TypeScript + Vite + Tailwind CSS.
- **Backend**: Java 21 + Spring Boot + Spring Data JPA + Security (JWT).
- **Base de Datos**: MySQL 8.
- **Infraestructura**: Docker & Docker Compose (MySQL, MinIO, MailHog, Redis).
- **Pagos**: Integración con Mock de pasarela PlusPagos.

## 📂 Estructura del Proyecto

- `backend/`: Código fuente del servidor Spring Boot.
- `frontend/`: Código fuente de la interfaz de usuario React.
- `pasarela-campus-2026/`: Simulador de pasarela de pagos para pruebas locales.
- `docker-compose.yml`: Orquestación de toda la infraestructura.


---
**i2T Software Factory | Summer Campus 2026**
