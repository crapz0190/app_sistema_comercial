# Sistema de Gestión Comercial — Backend (Spring Boot)

API RESTful y servidor de aplicación para la gestión integral de un comercio minorista (polirubro). Permite administrar un catálogo polimórfico de productos (unitarios, pesables y promocionales), inventario con alertas de reposición, compras a proveedores con cálculo impositivo, ventas con múltiples medios de pago, cuentas corrientes (fiados), devoluciones, reportes fiscales/financieros y autenticación basada en JWT con cookies `HttpOnly`.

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
```

### Características principales
* **Herencia polimórfica de productos (`SINGLE_TABLE`):** Soporta `UNITARIO`, `PESABLE` y `PROMOCIONAL` (combos compuestos por una receta de otros productos que descuenta stock de sus componentes al venderse).
* **Gestión fiscal de compras y ventas:** Desglose automático de IVA incluido en ventas y soporte para `FACTURA_A`, `FACTURA_B`, `FACTURA_C` y `FACTURA_M` en compras (incluyendo impuestos internos, percepciones de IIBB e IVA).
* **Consolidación de compras con temporizador:** Las compras nacen en estado `PENDIENTE` (editables) y pueden consolidarse manualmente o de forma automática tras 5 minutos mediante `CompraScheduler`, impactando stock y actualizando el precio de costo.
* **Cuentas corrientes (fiados):** Control de límite de crédito, saldo de deuda, saldo a favor, historial de movimientos y envío asíncrono de comprobante digital por correo.
* **Autenticación y roles:** Registro restringido a `ADMIN`, verificación de email por token con expiración, recuperación de contraseña y cierre de sesión con invalidación de token en memoria.

---

## 📸 Capturas de Pantalla

| Inicio de Sesión | Panel de Control |
| :---: | :---: |
| ![Login](docs/images/01-login.png) | ![Dashboard](docs/images/02-dashboard.png) |

| Punto de Venta | Historial de Ventas |
| :---: | :---: |
| ![Ventas](docs/images/03-ventas.png) | ![Historial de Ventas](docs/images/04-historial_ventas.png) |

| Ranking de Productos del Mes | Listado de Facturas (Compras) |
| :---: | :---: |
| ![Productos del Mes](docs/images/05-productos_del_mes.png) | ![Facturas de Compras](docs/images/06-compras_facturas.png) |

| Carga de Compras (Factura A) | Inventario Activo de Productos |
| :---: | :---: |
| ![Formulario de Compras](docs/images/07-compras_formulario_carga.png) | ![Lista de Productos](docs/images/08-lista_productos.png) |

| Alta de Producto Unitario / Pesable | Alta de Combo Promocional |
| :---: | :---: |
| ![Carga de Productos](docs/images/09-carga_productos.png) | ![Carga de Promociones](docs/images/10-carga_promociones.png) |

| Control de Inventario | Listado de Proveedores |
| :---: | :---: |
| ![Control de Inventario](docs/images/11-control_inventario.png) | ![Lista de Proveedores](docs/images/12-lista_proveedores.png) |

| Alta de Proveedores | Alta de Clientes |
| :---: | :---: |
| ![Alta de Proveedores](docs/images/13-alta_proveedores.png) | ![Alta de Clientes](docs/images/14-alta_clientes.png) |

---

## ⚙️ Requisitos y Configuración Local

### Prerrequisitos
* Java 17 (JDK)
* Maven 3.9+ (o usar `./mvnw`)
* PostgreSQL 14+ en ejecución

### Instalación

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/crapz0190/app_sistema_comercial.git
   cd app_sistema_comercial
   ```

2. Crear la base de datos en PostgreSQL:
   ```sql
   CREATE DATABASE appcomercial_db;
   ```

3. Configurar las propiedades de entorno:
   Copia la plantilla incluida en `src/main/resources/`:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```
   Edita `src/main/resources/application.properties` con tus credenciales locales (este archivo está ignorado en `.gitignore`):
   * Conexión a PostgreSQL (`spring.datasource.url`, `username`, `password`)
   * Correo SMTP (`spring.mail.username`, `password`) y nombre de remitente (`app.mail.sender-name`)
   * Clave secreta JWT (`app.security.jwt.secret`)
   * Orígenes permitidos de CORS (`app.cors.allowed-origins`)

4. Compilar y ejecutar:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(Al iniciar, Flyway ejecutará automáticamente `V1__create-table-initial.sql` y Hibernate validará el esquema con `ddl-auto=validate`).*

---

## 📚 Documentación Adicional

* [`docs/api_endpoints.md`](docs/api_endpoints.md) — Resumen de todos los endpoints REST disponibles.
