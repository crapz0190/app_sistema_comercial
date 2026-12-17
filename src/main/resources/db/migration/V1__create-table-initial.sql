-- 1. Categorías y Proveedores (Tablas base)
CREATE TABLE categorias
(
    id                 UUID PRIMARY KEY,
    nombre             VARCHAR(255) NOT NULL UNIQUE,
    categoria_padre_id UUID,
    CONSTRAINT fk_categoria_padre FOREIGN KEY (categoria_padre_id) REFERENCES categorias (id)
);

CREATE TABLE proveedores
(
    id           UUID PRIMARY KEY,
    razon_social VARCHAR(255) NOT NULL,
    cuit         VARCHAR(20)  NOT NULL UNIQUE,
    telefono     VARCHAR(20),
    email        VARCHAR(100),
    activo       BOOLEAN DEFAULT TRUE
);

-- 2. Productos (Single Table Inheritance)
CREATE TABLE productos
(
    tipo_producto              VARCHAR(31)    NOT NULL,
    id                         UUID PRIMARY KEY,
    nombre                     VARCHAR(255)   NOT NULL,
    precio_costo               DECIMAL(12, 2) NOT NULL,
    precio_efectivo            DECIMAL(12, 2) NOT NULL,
    porcentaje_recargo_credito DECIMAL(5, 2)  NOT NULL,
    porcentaje_recargo_debito  DECIMAL(5, 2)  NOT NULL,
    precio_debito              DECIMAL(12, 2),
    precio_credito             DECIMAL(12, 2),
    porcentaje_iva             DECIMAL(5, 2)  NOT NULL,
    categoria_id               UUID           NOT NULL,
    codigo_barras              VARCHAR(255),
    activo                     BOOLEAN DEFAULT TRUE,
    fecha_desde                DATE,
    fecha_hasta                DATE,
    CONSTRAINT fk_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id)
);

CREATE TABLE stock
(
    id              UUID PRIMARY KEY,
    producto_id     UUID           NOT NULL UNIQUE,
    cantidad_actual DECIMAL(19, 3) NOT NULL,
    stock_minimo    DECIMAL(19, 3) NOT NULL,
    stock_maximo    DECIMAL(19, 3) NOT NULL,
    CONSTRAINT fk_stock_producto FOREIGN KEY (producto_id) REFERENCES productos (id)
);

-- 3. Clientes y Movimientos
CREATE TABLE clientes
(
    id               UUID PRIMARY KEY,
    dni              VARCHAR(8)   NOT NULL UNIQUE,
    nombre           VARCHAR(255) NOT NULL,
    apellido         VARCHAR(255) NOT NULL,
    email            VARCHAR(255) NOT NULL,
    limite_credito   DECIMAL(12, 2),
    saldo_deuda      DECIMAL(12, 2),
    saldo_a_favor    DECIMAL(12, 2),
    fiado_habilitado BOOLEAN
);

CREATE TABLE movimientos
(
    id            UUID PRIMARY KEY,
    fecha         TIMESTAMP      NOT NULL,
    monto         DECIMAL(12, 2) NOT NULL,
    tipo          VARCHAR(10)    NOT NULL,
    cliente_id    UUID           NOT NULL,
    referencia_id UUID,
    CONSTRAINT fk_movimiento_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id)
);

-- 4. Compras
CREATE TABLE compras
(
    id               UUID PRIMARY KEY,
    fecha_hora       TIMESTAMP      NOT NULL,
    estado           VARCHAR(20)    NOT NULL,
    subtotal_neto    DECIMAL(19, 2) NOT NULL,
    total_iva        DECIMAL(19, 2) NOT NULL,
    impuesto_interno DECIMAL(19, 2) NOT NULL,
    percepcion_iibb  DECIMAL(19, 2) NOT NULL,
    percepcion_iva   DECIMAL(19, 2) NOT NULL,
    total            DECIMAL(19, 2) NOT NULL,
    proveedor_id     UUID           NOT NULL,
    CONSTRAINT fk_compra_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedores (id)
);

CREATE TABLE detalle_compras
(
    id             UUID PRIMARY KEY,
    compra_id      UUID           NOT NULL,
    producto_id    UUID           NOT NULL,
    cantidad       DECIMAL(19, 3) NOT NULL,
    precio_costo   DECIMAL(19, 2) NOT NULL,
    porcentaje_iva DECIMAL(5, 2)  NOT NULL,
    monto_iva      DECIMAL(19, 2) NOT NULL,
    CONSTRAINT fk_detalle_compra FOREIGN KEY (compra_id) REFERENCES compras (id),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES productos (id)
);

-- 5. Ventas y Devoluciones
CREATE TABLE ventas
(
    id            UUID PRIMARY KEY,
    fecha_hora    TIMESTAMP      NOT NULL,
    tipo_venta    VARCHAR(20)    NOT NULL,
    medio_pago    VARCHAR(30)    NOT NULL,
    subtotal_neto DECIMAL(12, 2) NOT NULL,
    total_iva     DECIMAL(12, 2) NOT NULL,
    total         DECIMAL(12, 2) NOT NULL,
    cliente_id    UUID,
    CONSTRAINT fk_venta_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id)
);

CREATE TABLE detalle_ventas
(
    id                        UUID PRIMARY KEY,
    venta_id                  UUID           NOT NULL,
    producto_id               UUID           NOT NULL,
    cantidad                  DECIMAL(10, 3) NOT NULL,
    precio_unitario_facturado DECIMAL(12, 2) NOT NULL,
    porcentaje_iva            DECIMAL(5, 2)  NOT NULL,
    monto_iva                 DECIMAL(12, 2) NOT NULL,
    subtotal_neto             DECIMAL(12, 2) NOT NULL,
    subtotal                  DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_detalle_venta FOREIGN KEY (venta_id) REFERENCES ventas (id),
    CONSTRAINT fk_detalle_venta_producto FOREIGN KEY (producto_id) REFERENCES productos (id)
);

CREATE TABLE devoluciones
(
    id            UUID PRIMARY KEY,
    venta_id      UUID           NOT NULL,
    fecha_hora    TIMESTAMP      NOT NULL,
    subtotal_neto DECIMAL(12, 2) NOT NULL,
    total_iva     DECIMAL(12, 2) NOT NULL,
    total         DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_devolucion_venta FOREIGN KEY (venta_id) REFERENCES ventas (id)
);

CREATE TABLE detalle_devoluciones
(
    id                       UUID PRIMARY KEY,
    devolucion_id            UUID           NOT NULL,
    producto_id              UUID           NOT NULL,
    cantidad                 DECIMAL(10, 3) NOT NULL,
    precio_unitario_devuelto DECIMAL(12, 2) NOT NULL,
    porcentaje_iva           DECIMAL(5, 2)  NOT NULL,
    monto_iva                DECIMAL(12, 2) NOT NULL,
    subtotal_neto            DECIMAL(12, 2) NOT NULL,
    subtotal                 DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_detalle_devolucion FOREIGN KEY (devolucion_id) REFERENCES devoluciones (id),
    CONSTRAINT fk_detalle_dev_producto FOREIGN KEY (producto_id) REFERENCES productos (id)
);

-- 6. Usuarios
CREATE TABLE usuarios
(
    id       UUID PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    email    VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(60)  NOT NULL,
    activo   BOOLEAN      NOT NULL
);

CREATE TABLE usuario_roles
(
    usuario_id UUID        NOT NULL,
    rol        VARCHAR(50) NOT NULL,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
);

CREATE TABLE tokens_verificacion
(
    id               UUID PRIMARY KEY,
    token            VARCHAR(255) NOT NULL UNIQUE,
    usuario_id       UUID         NOT NULL,
    fecha_expiracion TIMESTAMP    NOT NULL,
    tipo             VARCHAR(50)  NOT NULL,
    utilizado        BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_token_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
);