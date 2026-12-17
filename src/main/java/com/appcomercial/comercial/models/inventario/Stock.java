package com.appcomercial.comercial.models.inventario;

import com.appcomercial.comercial.models.catalogo.Producto;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Entity
@Table(name = "stocks")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false, unique = true)
    private Producto producto;

    @Column(name = "cantidad_actual", nullable = false, precision = 19, scale = 3)
    private BigDecimal cantidadActual = BigDecimal.ZERO;

    @Column(name = "stock_minimo", nullable = false, precision = 19, scale = 3)
    private BigDecimal stockMinimo = BigDecimal.ZERO;

    @Column(name = "stock_maximo", nullable = false, precision = 19, scale = 3)
    private BigDecimal stockMaximo = new BigDecimal("999999.000");

    // Constructor de inicialización (única forma de crear un stock válido)
    public Stock(Producto producto) {
        if (producto == null) throw new IllegalArgumentException("El producto es requerido");
        this.producto = producto;
    }

    // --- MÉTODOS DE DOMINIO (Intención de Negocio) ---

    public void ingresarMercaderia(BigDecimal cantidad) {
        validarCantidadPositiva(cantidad);
        this.cantidadActual = this.cantidadActual.add(cantidad);
    }

    public void egresarMercaderia(BigDecimal cantidad) {
        validarCantidadPositiva(cantidad);
        if (this.cantidadActual.compareTo(cantidad) < 0) {
            throw new BusinessRuleException("Stock insuficiente para: " + producto.getNombre());
        }
        this.cantidadActual = this.cantidadActual.subtract(cantidad);
    }

    public void configurarLimites(BigDecimal minimo, BigDecimal maximo) {
        if (maximo.compareTo(minimo) < 0) {
            throw new BusinessRuleException("El stock máximo no puede ser menor al mínimo");
        }
        this.stockMinimo = minimo;
        this.stockMaximo = maximo;
    }

    public boolean necesitaReposicion() {
        return this.cantidadActual.compareTo(this.stockMinimo) <= 0;
    }

    private void validarCantidadPositiva(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("La cantidad debe ser mayor a cero");
        }
    }
}