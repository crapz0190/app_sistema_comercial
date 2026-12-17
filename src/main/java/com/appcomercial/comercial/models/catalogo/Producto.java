package com.appcomercial.comercial.models.catalogo;

import com.appcomercial.comercial.models.inventario.Stock;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "productos")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_producto", discriminatorType = DiscriminatorType.STRING)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Oculto para nosotros, visible para Hibernate
public abstract class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @NotBlank(message = "El nombre del producto no puede estar vacío")
    @Column(nullable = false)
    private String nombre;

    @NotNull(message = "El precio de costo es obligatorio")
    @DecimalMin(value = "0.0", message = "El precio de costo debe ser mayor a cero")
    @Column(name = "precio_costo", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioCosto = BigDecimal.ZERO;

    @NotNull(message = "El precio de venta en efectivo es obligatorio")
    @DecimalMin(value = "0.0", message = "El precio en efectivo no puede ser negativo")
    @Column(name = "precio_efectivo", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioEfectivo = BigDecimal.ZERO;

    @NotNull(message = "El porcentaje de recargo es obligatorio")
    @DecimalMin(value = "0.0", message = "El porcentaje no puede ser negativo")
    @Column(name = "porcentaje_recargo_credito", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeRecargoCredito = BigDecimal.ZERO;

    @NotNull(message = "El porcentaje de recargo para débito es obligatorio")
    @DecimalMin(value = "0.0", message = "El porcentaje no puede ser negativo")
    @Column(name = "porcentaje_recargo_debito", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeRecargoDebito = BigDecimal.ZERO;

    @Column(name = "precio_debito", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioDebito =  BigDecimal.ZERO;

    @Column(name = "precio_credito", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioCredito =  BigDecimal.ZERO;

    @Column(name = "porcentaje_iva", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeIva = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(name = "codigo_barras", nullable = false)
    private String codigoBarras;

    @Column(nullable = false)
    private boolean activo = true;

    @OneToOne(mappedBy = "producto", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Stock stock;

    // CONSTRUCTOR BASE PROTEGIDO: Obliga a que todas las subclases pidan los datos vitales
    protected Producto(String nombre, BigDecimal precioEfectivo, Categoria categoria) {
        this.nombre = nombre;
        this.precioEfectivo = precioEfectivo;
        this.categoria = categoria;
    }

    // SOBRECARGA (Opcional): Por si tus DTOs traen todos los datos de golpe desde el frontend
    protected Producto(String nombre, BigDecimal precioCosto, BigDecimal precioEfectivo,
                       BigDecimal porcentajeRecargoCredito, BigDecimal porcentajeRecargoDebito,
                       BigDecimal porcentajeIva, Categoria categoria, String codigoBarras) {
        this.nombre = nombre;
        this.precioCosto = precioCosto != null ? precioCosto : BigDecimal.ZERO;
        this.precioEfectivo = precioEfectivo;
        this.porcentajeRecargoCredito = porcentajeRecargoCredito != null ? porcentajeRecargoCredito : BigDecimal.ZERO;
        this.porcentajeRecargoDebito = porcentajeRecargoDebito != null ? porcentajeRecargoDebito : BigDecimal.ZERO;
        this.porcentajeIva = porcentajeIva != null ? porcentajeIva : BigDecimal.ZERO;
        this.categoria = categoria;
        this.codigoBarras = codigoBarras;
    }

    // METODO POLIMÓRFICO: Por defecto, los productos NO son pesables
    public boolean isPesable() {
        return false;
    }

    public abstract String getTipoProducto();

    @PrePersist
    @PreUpdate
    public void calcularPreciosAutomaticos() {
        if (this.precioEfectivo != null && this.porcentajeRecargoCredito != null) {
            BigDecimal factor = BigDecimal.ONE.add(this.porcentajeRecargoCredito.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
            this.precioCredito = this.precioEfectivo.multiply(factor).setScale(2, RoundingMode.HALF_UP);
        }

        if (this.precioEfectivo != null && this.porcentajeRecargoDebito != null) {
            BigDecimal factor = BigDecimal.ONE.add(this.porcentajeRecargoDebito.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
            this.precioDebito = this.precioEfectivo.multiply(factor).setScale(2, RoundingMode.HALF_UP);
        }
    }
}