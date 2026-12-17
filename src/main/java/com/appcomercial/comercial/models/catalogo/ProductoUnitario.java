package com.appcomercial.comercial.models.catalogo;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Oculto para nosotros, visible para Hibernate
@EqualsAndHashCode(callSuper = true)
@Entity
@DiscriminatorValue("UNITARIO")
public class ProductoUnitario extends Producto {
    // 1. Constructor básico (si lo creas de forma rápida)
    public ProductoUnitario(String nombre, BigDecimal precioEfectivo, Categoria categoria) {
        super(nombre, precioEfectivo, categoria);
    }

    // 2. Constructor completo (ideal para cuando mapeas desde el DTO completo)
    public ProductoUnitario(String nombre, BigDecimal precioCosto, BigDecimal precioEfectivo,
                            BigDecimal porcentajeRecargoCredito, BigDecimal porcentajeRecargoDebito,
                            BigDecimal porcentajeIva, Categoria categoria, String codigoBarras) {
        super(nombre, precioCosto, precioEfectivo, porcentajeRecargoCredito,
                porcentajeRecargoDebito, porcentajeIva, categoria, codigoBarras);
    }

    @Override
    public String getTipoProducto() {
        return "UNITARIO";
    }
}
