package com.appcomercial.comercial.models.ventas;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "devoluciones")
public class Devolucion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id", nullable = false)
    private Venta venta; // De qué venta viene la devolución

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "subtotal_neto", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotalNeto = BigDecimal.ZERO;

    @Column(name = "total_iva", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalIva = BigDecimal.ZERO;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    // 🔥 NUEVO: Relación bidireccional con los renglones de la devolución
    @OneToMany(mappedBy = "devolucion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleDevolucion> detalles = new ArrayList<>();

    public Devolucion(Venta venta) {
        if (venta == null) throw new IllegalArgumentException("La venta de origen es obligatoria");
        this.venta = venta;
        this.fechaHora = LocalDateTime.now();
    }

    // 🔥 METODO HELPER: Sincroniza la relación bidireccional de forma segura
    public void agregarDetalle(DetalleDevolucion detalle) {
        this.detalles.add(detalle);
        detalle.setDevolucion(this); // Le avisa al detalle quién es su comprobante padre
        this.calcularTotal();
    }

    // 🔥 LÓGICA DE NEGOCIO: Sumariza los subtotales de los productos devueltos
    // 🔥 ACTUALIZAMOS EL CÁLCULO GENERAL DE LA NOTA DE CRÉDITO
    public void calcularTotal() {
        this.subtotalNeto = this.detalles.stream()
                .map(DetalleDevolucion::getSubtotalNeto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalIva = this.detalles.stream()
                .map(DetalleDevolucion::getMontoIva)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.total = this.detalles.stream()
                .map(DetalleDevolucion::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @PrePersist
    protected void onCreate() {
        this.fechaHora = LocalDateTime.now();
        // Primero obligamos a cada renglón de la nota de crédito a calcularse
        this.detalles.forEach(DetalleDevolucion::calcularSubtotal);
        this.calcularTotal();
    }
}
