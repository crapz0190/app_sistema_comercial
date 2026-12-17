package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.ventas.Devolucion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface DevolucionRepository extends JpaRepository<Devolucion, UUID> {
    List<Devolucion> findByVentaId(UUID ventaId);

    // METODOS PARA AJUSTE DE DDJJ Y CAJA: Suman los montos devueltos para restarlos del total general
    @Query("SELECT SUM(d.subtotalNeto) FROM Devolucion d WHERE d.fechaHora BETWEEN :inicio AND :fin")
    BigDecimal sumSubtotalNetoBetweenDates(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT SUM(d.totalIva) FROM Devolucion d WHERE d.fechaHora BETWEEN :inicio AND :fin")
    BigDecimal sumTotalIvaBetweenDates(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT SUM(d.total) FROM Devolucion d WHERE d.fechaHora BETWEEN :inicio AND :fin")
    BigDecimal sumTotalBetweenDates(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}
