package com.appcomercial.comercial.models.compras;

import com.appcomercial.comercial.models.catalogo.Producto;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "detalle_compras")
public class DetalleCompra {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compra_id", nullable = false)
    @JsonBackReference // Evita la recursión volviendo hacia atrás
    private Compra compra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "cantidad", nullable = false, precision = 19, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "precio_costo", nullable = false, precision = 19, scale = 2)
    private BigDecimal precioCosto; // Este es el precio NETO (sin IVA)

    @Column(name = "porcentaje_iva", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeIva; // Ej: 21.00 o 10.50

    @Column(name = "monto_iva", nullable = false, precision = 19, scale = 2)
    private BigDecimal montoIva; // El dinero calculado del IVA para esta fila

    public DetalleCompra(Producto producto, BigDecimal cantidad, BigDecimal precioCosto, BigDecimal porcentajeIva) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioCosto = precioCosto;
        this.porcentajeIva = porcentajeIva;
        this.montoIva = calcularMontoIva(); // Se calcula solo
    }

    // Metodo utilitario: (cantidad * precioCosto)
    public BigDecimal getSubtotalNeto() {
        return this.cantidad.multiply(this.precioCosto);
    }

    // Calcula: (SubtotalNeto * porcentajeIva) / 100
    private BigDecimal calcularMontoIva() {
        return getSubtotalNeto()
                .multiply(this.porcentajeIva)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}


