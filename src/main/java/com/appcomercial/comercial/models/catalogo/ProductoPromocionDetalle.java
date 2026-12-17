package com.appcomercial.comercial.models.catalogo;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Oculto para nosotros, visible para Hibernate
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "producto_promocion_detalles")
public class ProductoPromocionDetalle {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_promocional_id", nullable = false)
    @JsonBackReference
    private ProductoPromocional productoPromocional;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_asociado_id", nullable = false)
    private Producto productoAsociado; // Apunta a la clase abstracta (Polimorfismo)

    @DecimalMin(value = "0.001", message = "La cantidad incluida debe ser mayor a 0")
    @Column(name = "cantidad_incluida", nullable = false)
    private BigDecimal cantidadIncluida;

    // Constructor personalizado
    public ProductoPromocionDetalle(Producto productoAsociado, BigDecimal cantidadIncluida) {
        this.productoAsociado = productoAsociado;
        this.cantidadIncluida = cantidadIncluida;
    }
}
