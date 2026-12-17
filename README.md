# Sistema de Gestión Comercial — Backend (Spring Boot)

API RESTful y servidor de aplicación para la gestión integral de un comercio minorista (polirubro). Permite administrar catálogo polimórfico de productos (unitarios, pesables y promocionales), inventario con alertas de reposición, compras a proveedores con cálculo impositivo, ventas con múltiples medios de pago, cuentas corrientes (fiados), devoluciones, reportes fiscales/financieros y autenticación basada en JWT con cookies `HttpOnly`.

> **Nota:** Este repositorio contiene exclusivamente la lógica del servidor y las migraciones de base de datos. Todas las credenciales, secretos JWT y nombres de negocio han sido abstraídos mediante propiedades de entorno (`application.properties`).

---

## 🛠️ Stack Tecnológico

* **Lenguaje:** Java 17
* **Framework:** Spring Boot 3.4.3 (Web, Data JPA, Security, Validation, Mail)
* **Base de Datos:** PostgreSQL
* **Migraciones:** Flyway (`flyway-core`, `flyway-database-postgresql`)
* **Seguridad:** Spring Security + JWT (`jjwt 0.12.5`) con soporte de cookies y lista negra de tokens (logout)
* **Plantillas de Correo:** Thymeleaf (`email-compra.html`, `verificacion-email.html`)
* **Automatización:** Spring Scheduling (`@Scheduled`) y ejecución asíncrona (`@Async`)
* **Utilidades:** Lombok, Jackson (`jackson-datatype-hibernate6`)
* **Build Tool:** Maven (integrado con `frontend-maven-plugin` para compilación conjunta opcional)

---

## 🏗️ Arquitectura y Módulos

El proyecto sigue una arquitectura en capas clásica:

```text
src/main/java/com/appcomercial/comercial/
├── config/          # Configuración de seguridad, CORS dinámico y utilidades JWT
├── controllers/     # Endpoints REST (/api/*) y redirección SPA
├── dtos/            # Records inmutables de entrada/salida con validaciones Jakarta
├── exceptions/      # Excepciones de negocio y manejador global (@ControllerAdvice)
├── models/          # Entidades JPA (catalogo, clientes, compras, inventario, movimientos, usuario, ventas)
├── repositories/    # Interfaces Spring Data JPA y consultas JPQL parametrizadas
├── services/        # Lógica de negocio transaccional, envío de correos y reportes
└── tasks/           # Tareas programadas (consolidación automática de compras pendientes)
