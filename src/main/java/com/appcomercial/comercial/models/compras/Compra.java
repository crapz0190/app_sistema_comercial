package com.appcomercial.comercial.models.compras;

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
@Table(name = "compras")
public class Compra {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    // NUEVO: Atributo para controlar el ciclo de vida y el temporizador
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCompra estado = EstadoCompra.PENDIENTE;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_factura", nullable = false, length = 15)
    private TipoFactura tipoFactura;

    @Column(name = "subtotal_neto", nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotalNeto = BigDecimal.ZERO;

    @Column(name = "total_iva", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalIva = BigDecimal.ZERO;

    // NUEVOS CONCEPTOS IMPOSITIVOS (RG 5329, IIBB, Internos)
    @Column(name = "impuesto_interno", nullable = false, precision = 19, scale = 2)
    private BigDecimal impuestoInterno = BigDecimal.ZERO;

    @Column(name = "percepcion_iibb", nullable = false, precision = 19, scale = 2)
    private BigDecimal percepcionIibb = BigDecimal.ZERO;

    @Column(name = "percepcion_iva", nullable = false, precision = 19, scale = 2)
    private BigDecimal percepcionIva = BigDecimal.ZERO;
    // NUEVOS CONCEPTOS IMPOSITIVOS (RG 5329, IIBB, Internos)

    @Column(name = "total", nullable = false, precision = 19, scale = 2)
    private BigDecimal total = BigDecimal.ZERO; // subtotalNeto + imp interno + percep IIBB + percep IVA + totalIva

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // El dueño de la serialización JSON
    private List<DetalleCompra> detalles =  new ArrayList<>();

    // Constructor: Obliga a instanciar con el proveedor
    public Compra(Proveedor proveedor, TipoFactura tipoFactura) {
        this.proveedor = proveedor;
        this.tipoFactura = tipoFactura;
        this.fechaHora = LocalDateTime.now();
    }

    // Agrega el detalle, gestiona la relación y recalcula
    public void agregarDetalle(DetalleCompra detalle) {
        this.detalles.add(detalle);
        detalle.setCompra(this);
        recalcularTotales();
    }

    // Recalcula todos los valores basados en los detalles actuales
    public void recalcularTotales() {
        this.subtotalNeto = detalles.stream()
                .map(DetalleCompra::getSubtotalNeto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalIva = detalles.stream()
                .map(DetalleCompra::getMontoIva)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.total = this.subtotalNeto
                .add(this.totalIva)
                .add(this.impuestoInterno)
                .add(this.percepcionIibb)
                .add(this.percepcionIva);
    }
}
