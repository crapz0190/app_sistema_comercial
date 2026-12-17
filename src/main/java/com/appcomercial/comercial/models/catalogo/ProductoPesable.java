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
@DiscriminatorValue("PESABLE")
public class ProductoPesable extends Producto {
    // Constructor básico
    public ProductoPesable(String nombre, BigDecimal precioEfectivo, Categoria categoria) {
        super(nombre, precioEfectivo, categoria);
    }

    // Constructor completo (el que usará el Service)
    public ProductoPesable(String nombre, BigDecimal precioCosto, BigDecimal precioEfectivo,
                           BigDecimal porcentajeRecargoCredito, BigDecimal porcentajeRecargoDebito,
                           BigDecimal porcentajeIva, Categoria categoria, String codigoBarras) {
        super(nombre, precioCosto, precioEfectivo, porcentajeRecargoCredito,
                porcentajeRecargoDebito, porcentajeIva, categoria, codigoBarras);
    }

    @Override
    public boolean isPesable() {
        return true;
    }

    @Override
    public String getTipoProducto() {
        return "PESABLE";
    }
}
