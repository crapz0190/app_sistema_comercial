package com.appcomercial.comercial.models.movimientos;

import com.appcomercial.comercial.models.clientes.Cliente;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "movimientos")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MovimientoCuenta {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Column(nullable = false)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimiento tipo; // PAGO o VENTA

    @ManyToOne(fetch = FetchType.LAZY) // Lazy para no sobrecargar la BD al listar movimientos
    @JoinColumn(name = "cliente_id", nullable = false) // Un movimiento DEBE tener un cliente
    @JsonBackReference // En lugar de @JsonIgnore para mantener el flujo sano
    private Cliente cliente;

    // Columna de auditoría para enlazar con el módulo de Ventas o Caja
    @Column(name = "referencia_id")
    private UUID referenciaId;

    public MovimientoCuenta(Cliente cliente, BigDecimal monto, TipoMovimiento tipo) {
        this.cliente = cliente;
        this.monto = monto;
        this.tipo = tipo;
        this.fecha = LocalDateTime.now(); // Se setea al momento de la creación
    }
}