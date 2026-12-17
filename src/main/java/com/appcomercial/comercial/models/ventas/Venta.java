package com.appcomercial.comercial.models.ventas;

import com.appcomercial.comercial.models.clientes.Cliente;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "ventas")
public class Venta {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_venta", nullable = false)
    private TipoVenta tipoVenta; // Enum: CONTADO, CUENTA_CORRIENTE

    @Enumerated(EnumType.STRING) // MODIFICADO: Ahora persiste el valor del Enum como String
    @Column(name = "medio_pago", nullable = false, length = 30)
    private MetodoPago medioPago; // <-- AGREGADO

    @Column(name = "subtotal_neto", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotalNeto = BigDecimal.ZERO;

    @Column(name = "total_iva", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalIva = BigDecimal.ZERO;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    // Cambiamos a ArrayList para evitar NullPointerException al usar el helper
    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // Agregado: La venta serializa sus detalles
    private List<DetalleVenta> detalles = new  ArrayList<>();

    // Dentro de Venta.java
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id") // Nullable=true porque hay ventas de contado sin cliente
    private Cliente cliente;

    public Venta(TipoVenta tipoVenta, MetodoPago medioPago, Cliente cliente) {
        if (tipoVenta == null) throw new IllegalArgumentException("El tipo de venta es obligatorio");
        if (medioPago == null) throw new IllegalArgumentException("El medio de pago es obligatorio");

        this.tipoVenta = tipoVenta;
        this.medioPago = medioPago;
        this.cliente = cliente;
        this.fechaHora = LocalDateTime.now(); // Fijamos la fecha al instante de crear
    }

    @PrePersist
    protected void onCreate() {
        this.fechaHora = LocalDateTime.now();
        // Primero obligamos a cada renglón a calcular su matemática interna
        this.detalles.forEach(DetalleVenta::calcularSubtotal);
        // Ahora que los renglones están listos, sumamos con total seguridad
        this.calcularTotal();
    }

    // METODO HELPER CRÍTICO: Sincroniza la relación bidireccional de manera segura
    public void agregarDetalle(DetalleVenta nuevoDetalle) {
        // Ejemplo de lógica: si el producto ya está, sumamos cantidades
        var existente = this.detalles.stream()
                .filter(d -> d.getProducto().getId().equals(nuevoDetalle.getProducto().getId()))
                .findFirst();

        if (existente.isPresent()) {
            // Podrías crear un metodo en DetalleVenta para sumar cantidades
            existente.get().actualizarCantidad(nuevoDetalle.getCantidad());
        } else {
            this.detalles.add(nuevoDetalle);
            nuevoDetalle.setVenta(this);
        }
        this.calcularTotal();
    }

    // LÓGICA DE NEGOCIO: La venta calcula su propio total
    public void calcularTotal() {
        this.subtotalNeto = this.detalles.stream()
                .map(DetalleVenta::getSubtotalNeto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalIva = this.detalles.stream()
                .map(DetalleVenta::getMontoIva)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.total = this.detalles.stream()
                .map(DetalleVenta::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
