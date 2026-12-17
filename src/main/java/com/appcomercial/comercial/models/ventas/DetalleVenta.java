package com.appcomercial.comercial.models.ventas;

import com.appcomercial.comercial.models.catalogo.Producto;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "detalle_ventas")
public class DetalleVenta {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id", nullable = false)
    @JsonBackReference // 👈 Agregado: El detalle no vuelve a serializar a la venta padre
    private Venta venta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "cantidad", nullable = false, precision = 10, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "precio_unitario_facturado", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitarioFacturado; // Puede ser el efectivo o digital según la venta

    @Column(name = "porcentaje_iva", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeIva; // Copiado del producto al momento de vender

    @Column(name = "monto_iva", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoIva;

    @Column(name = "subtotal_neto", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotalNeto;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    public DetalleVenta(Producto producto, BigDecimal cantidad, BigDecimal precioFacturado, BigDecimal porcentajeIva) {
        if (producto == null) throw new IllegalArgumentException("El producto es obligatorio");
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");

        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitarioFacturado = precioFacturado;
        this.porcentajeIva = porcentajeIva;

        // Inmediatamente calculamos los impuestos y totales
        this.calcularSubtotal();
    }

    // Eliminamos los @Setter de campos críticos como precio, iva o totales.
    // Solo permitimos setVenta para la relación bidireccional.
    protected void setVenta(Venta venta) {
        this.venta = venta;
    }

    // Agrega este metodo dentro de DetalleVenta.java
    public void actualizarCantidad(BigDecimal cantidadAdicional) {
        if (cantidadAdicional == null || cantidadAdicional.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad a sumar debe ser mayor a cero");
        }

        // Sumamos la cantidad nueva a la existente
        this.cantidad = this.cantidad.add(cantidadAdicional);

        // 🔥 IMPORTANTE: Recalculamos todo después de cambiar la cantidad
        this.calcularSubtotal();
    }

    // 🔥 LA MATEMÁTICA DEFINITIVA DE VENTA CON IVA INCLUIDO
    public void calcularSubtotal() {
        if (this.cantidad != null && this.precioUnitarioFacturado != null && this.porcentajeIva != null) {
            // 1. Subtotal Bruto (Precio de góndola con IVA * Cantidad)
            this.total = this.cantidad.multiply(this.precioUnitarioFacturado).setScale(2, RoundingMode.HALF_UP);

            // 2. Factor Divisor de IVA (Ej: Si es 21.00 -> 1 + 0.21 = 1.21)
            BigDecimal factorIva = BigDecimal.ONE.add(
                    this.porcentajeIva.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
            );

            // 3. Desglosar el precio unitario neto (Base Imponible)
            BigDecimal precioNetoUnitario = this.precioUnitarioFacturado.divide(factorIva, 4, RoundingMode.HALF_UP);

            // 4. Subtotal Neto general
            this.subtotalNeto = this.cantidad.multiply(precioNetoUnitario).setScale(2, RoundingMode.HALF_UP);

            // 5. El Impuesto retenido es la diferencia exacta
            this.montoIva = this.total.subtract(this.subtotalNeto);
        } else {
            this.total = BigDecimal.ZERO;
            this.subtotalNeto = BigDecimal.ZERO;
            this.montoIva = BigDecimal.ZERO;
        }
    }
}
