package com.appcomercial.comercial.models.clientes;

import com.appcomercial.comercial.models.movimientos.MovimientoCuenta;
import com.appcomercial.comercial.models.movimientos.TipoMovimiento;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "clientes")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(unique = true, nullable = false)
    @Pattern(regexp = "^\\d{7,8}$", message = "El DNI debe tener entre 7 y 8 números")
    private String dni;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column(nullable = false)
    @Email(message = "El formato del correo no es válido")
    private String email;

    // Lógica de Cuenta Corriente
    @Column(name = "limite_credito", precision = 12, scale = 2)
    private BigDecimal limiteCredito = BigDecimal.ZERO;

    @Column(name = "saldo_deuda", precision = 12, scale = 2)
    private BigDecimal saldoDeuda = BigDecimal.ZERO;

    @Column(name = "saldo_a_favor", precision = 12, scale = 2)
    private BigDecimal saldoAFavor = BigDecimal.ZERO;

    @Column(name = "fiado_habilitado")
    private boolean fiadoHabilitado = false;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)
    @JsonManagedReference // El cliente maneja la serialización de sus movimientos
    private List<MovimientoCuenta> movimientos = new ArrayList<>();

    // Dentro de Cliente.java
    public Cliente(String dni, String nombre, String apellido, String email,
                   BigDecimal limiteCredito, boolean fiadoHabilitado) {
        this.dni = dni;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.limiteCredito = limiteCredito != null ? limiteCredito : BigDecimal.ZERO;
        this.fiadoHabilitado = fiadoHabilitado;
    }

    // Metodo para sumar deuda al registrar una venta
    public void incrementarDeuda(BigDecimal monto) {
        this.saldoDeuda = this.saldoDeuda.add(monto);
    }

    public void agregarMovimiento(MovimientoCuenta movimiento) {
        this.movimientos.add(movimiento);
        movimiento.setCliente(this);

        // Aseguramos que nunca operemos con nulls
        BigDecimal deuda = this.saldoDeuda != null ? this.saldoDeuda : BigDecimal.ZERO;
        BigDecimal aFavor = this.saldoAFavor != null ? this.saldoAFavor : BigDecimal.ZERO;
        BigDecimal monto = movimiento.getMonto() != null ? movimiento.getMonto() : BigDecimal.ZERO;

        if (movimiento.getTipo() == TipoMovimiento.VENTA) {
            if (aFavor.compareTo(monto) >= 0) {
                this.saldoAFavor = aFavor.subtract(monto);
            } else {
                BigDecimal resto = monto.subtract(aFavor);
                this.saldoAFavor = BigDecimal.ZERO;
                this.saldoDeuda = deuda.add(resto);
            }
        } else if (movimiento.getTipo() == TipoMovimiento.PAGO) {
            if (deuda.compareTo(monto) >= 0) {
                this.saldoDeuda = deuda.subtract(monto);
            } else {
                BigDecimal resto = monto.subtract(deuda);
                this.saldoDeuda = BigDecimal.ZERO;
                this.saldoAFavor = aFavor.add(resto);
            }
        }
    }
}
