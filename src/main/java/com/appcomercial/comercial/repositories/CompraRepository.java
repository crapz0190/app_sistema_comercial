package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.compras.Compra;
import com.appcomercial.comercial.models.compras.EstadoCompra;
import com.appcomercial.comercial.models.compras.TipoFactura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface CompraRepository extends JpaRepository<Compra, UUID> {

    List<Compra> findByEstadoAndFechaHoraBefore(EstadoCompra estado, LocalDateTime limite);

    @Query("SELECT SUM(c.subtotalNeto) FROM Compra c WHERE c.fechaHora BETWEEN :inicio AND :fin AND c.estado = :estado")
    BigDecimal sumSubtotalNetoBetweenDates(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin, @Param("estado") EstadoCompra estado);

    @Query("SELECT SUM(c.totalIva) FROM Compra c WHERE c.fechaHora BETWEEN :inicio AND :fin AND c.estado = :estado AND c.tipoFactura IN :tipos")
    BigDecimal sumTotalIvaBetweenDatesAndTipos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin,
            @Param("estado") EstadoCompra estado,
            @Param("tipos") List<TipoFactura> tipos
    );

    @Query("SELECT SUM(c.percepcionIva) FROM Compra c WHERE c.fechaHora BETWEEN :inicio AND :fin AND c.estado = :estado AND c.tipoFactura IN :tipos")
    BigDecimal sumPercepcionesIvaBetweenDatesAndTipos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin,
            @Param("estado") EstadoCompra estado,
            @Param("tipos") List<TipoFactura> tipos
    );

    @Query("SELECT SUM(c.percepcionIibb) FROM Compra c WHERE c.fechaHora BETWEEN :inicio AND :fin AND c.estado = :estado AND c.tipoFactura IN :tipos")
    BigDecimal sumPercepcionesIibbBetweenDatesAndTipos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin,
            @Param("estado") EstadoCompra estado,
            @Param("tipos") List<TipoFactura> tipos
    );

}