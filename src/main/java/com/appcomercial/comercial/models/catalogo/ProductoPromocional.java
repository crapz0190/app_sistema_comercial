package com.appcomercial.comercial.models.catalogo;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Oculto para nosotros, visible para Hibernate
@EqualsAndHashCode(callSuper = true)
@Entity
@DiscriminatorValue("PROMOCIONAL")
public class ProductoPromocional extends Producto {
    @Column(name = "fecha_desde")
    private LocalDate fechaDesde;

    @Column(name = "fecha_hasta")
    private LocalDate fechaHasta;

    // Relación con la tabla asociativa intermedia que contiene la "receta" del combo
    @OneToMany(mappedBy = "productoPromocional", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // Este está perfecto acá (es el dueño de la serialización)
    private List<ProductoPromocionDetalle> productosIncluidos = new ArrayList<>();

    // Constructor completo para usar desde el Service
    public ProductoPromocional(String nombre, BigDecimal precioCosto, BigDecimal precioEfectivo,
                               BigDecimal porcentajeRecargoCredito, BigDecimal porcentajeRecargoDebito,
                               BigDecimal porcentajeIva, Categoria categoria, String codigoBarras,
                               LocalDate fechaDesde, LocalDate fechaHasta) {
        super(nombre, precioCosto, precioEfectivo, porcentajeRecargoCredito,
                porcentajeRecargoDebito, porcentajeIva, categoria, codigoBarras);
        this.fechaDesde = fechaDesde;
        this.fechaHasta = fechaHasta;
    }

    // METODO HELPER: Mantiene sincronizados ambos lados de la relación
    public void agregarDetalle(ProductoPromocionDetalle detalle) {
        this.productosIncluidos.add(detalle);
        detalle.setProductoPromocional(this);
    }

    @Override
    public String getTipoProducto() {
        return "PROMOCIONAL";
    }
}
