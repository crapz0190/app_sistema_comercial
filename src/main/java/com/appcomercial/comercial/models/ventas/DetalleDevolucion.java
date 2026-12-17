package com.appcomercial.comercial.models.ventas;

import com.appcomercial.comercial.models.catalogo.Producto;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "detalle_devoluciones")
public class DetalleDevolucion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "devolucion_id", nullable = false)
    private Devolucion devolucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto; // Polimorfismo: sabe qué producto se está retornando

    @Column(name = "cantidad", nullable = false, precision = 10, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "precio_unitario_devuelto", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitarioDevuelto; // El precio al que se le reconoce la devolución

    @Column(name = "porcentaje_iva", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeIva; // El IVA que tenía el producto cuando se vendió

    @Column(name = "monto_iva", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoIva; // El IVA que le estás reintegrando al cliente

    @Column(name = "subtotal_neto", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotalNeto; // Cantidad * Precio Neto Devuelto

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    public DetalleDevolucion(Producto producto, BigDecimal cantidad, BigDecimal precioDevuelto, BigDecimal porcentajeIva) {
        if (producto == null) throw new IllegalArgumentException("El producto es obligatorio");
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("La cantidad devuelta debe ser mayor a cero");
        if (precioDevuelto == null || precioDevuelto.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("El precio devuelto no puede ser negativo");

        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitarioDevuelto = precioDevuelto;
        this.porcentajeIva = porcentajeIva;

        calcularSubtotal();
    }

    protected void setDevolucion(Devolucion devolucion) {
        this.devolucion = devolucion;
    }

    // 🔥 NUEVA LÓGICA DE NEGOCIO MATEMÁTICA PARA LA DEVOLUCIÓN
    public void calcularSubtotal() {
        if (this.cantidad != null && this.precioUnitarioDevuelto != null && this.porcentajeIva != null) {
            // 1. Subtotal Bruto (Lo que le devolvés físicamente en dinero al cliente)
            this.total = this.cantidad.multiply(this.precioUnitarioDevuelto).setScale(2, java.math.RoundingMode.HALF_UP);

            // 2. Factor Divisor de IVA (Ej: 1 + 0.21 = 1.21)
            BigDecimal factorIva = BigDecimal.ONE.add(
                    this.porcentajeIva.divide(BigDecimal.valueOf(100), 4, java.math.RoundingMode.HALF_UP)
            );

            // 3. Desglosar el precio neto unitario devuelto
            BigDecimal precioNetoUnitario = this.precioUnitarioDevuelto.divide(factorIva, 4, java.math.RoundingMode.HALF_UP);

            // 4. Subtotal Neto de la devolución
            this.subtotalNeto = this.cantidad.multiply(precioNetoUnitario).setScale(2, java.math.RoundingMode.HALF_UP);

            // 5. Monto de IVA a reintegrar
            this.montoIva = this.total.subtract(this.subtotalNeto);
        } else {
            this.total = BigDecimal.ZERO;
            this.subtotalNeto = BigDecimal.ZERO;
            this.montoIva = BigDecimal.ZERO;
        }
    }
}
