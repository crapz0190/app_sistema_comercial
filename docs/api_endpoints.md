# Referencia de Endpoints REST

Todas las rutas (excepto las públicas de autenticación y verificación) requieren sesión autenticada mediante cookie JWT.

## Autenticación (`/api/auth`)
| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `POST` | `/register` | Registra un nuevo usuario (solo `ADMIN`) |
| `POST` | `/login` | Inicia sesión y emite cookie JWT |
| `POST` | `/logout` | Invalida el token y limpia la cookie |
| `GET` | `/status` | Devuelve el estado actual de la sesión |
| `GET` | `/verify-email?token=...` | Activa la cuenta mediante token |
| `POST` | `/resend-verification` | Reenvía correo de verificación |
| `POST` | `/request-reset-password` | Envía instrucciones de recuperación |
| `POST` | `/reset-password` | Actualiza la contraseña con token válido |

## Catálogo y Stock
* **Catálogo general:** `GET /api/product-catalog/search?codigo=...`
* **Categorías (`/api/categories`):** `GET /list`, `POST /create`, `PUT /{id}/update`, `DELETE /{id}/delete`
* **Productos generales (`/api/products`):** `PATCH /{id}/enable`, `PATCH /{id}/disable`, `GET /search-to-load`, `GET /search-barcode`
* **Unitarios (`/api/unitary/products`):** `GET /active-list`, `GET /inactive-list`, `POST /create`, `PUT /{id}/update`
* **Pesables (`/api/weighable/products`):** `GET /active-list`, `GET /inactive-list`, `POST /create`, `PUT /{id}/update`
* **Promocionales (`/api/promotional/products`):** `GET /active-list`, `GET /inactive-list`, `POST /create`, `GET /search-barcode`
* **Stock (`/api/stocks`):** `GET /list`, `GET /alerts`, `PUT /{productoId}/boundaries`

## Operaciones Comerciales y Reportes
* **Clientes (`/api/customers`):** `GET /dni/{dni}/search`, `GET /active-list`, `GET /inactive-list`, `GET /dni/{dni}/movements`, `POST /create`, `POST /dni/{dni}/pay-debt`, `POST /dni/{dni}/shopping-list`, `PATCH /dni/{dni}/update-email`, `PATCH /dni/{dni}/enablement-exchange`
* **Proveedores (`/api/suppliers`):** `GET /active`, `GET /inactive`, `POST /create`, `PUT /{id}/update`, `DELETE /{id}/disable`, `PATCH /{id}/enable`
* **Compras (`/api/shopping`):** `POST /create`, `GET /list`, `PUT /{id}/update`, `POST /{id}/consolidate`
* **Ventas (`/api/sales`):** `POST /create`, `GET /list`, `GET /{id}/sale`, `POST /{id}/process-return`, `GET /{id}/returns-list`, `GET /customer/{dni}/sales-list`, `GET /sales-filter`, `GET /top-products`
* **Reportes (`/api/reports`):** `GET /fiscal`, `GET /financial`
* **Admin Usuarios (`/api/admin/users`):** `PUT /{id}/status`, `PUT /{id}/roles` (requiere `ROLE_ADMIN`)
