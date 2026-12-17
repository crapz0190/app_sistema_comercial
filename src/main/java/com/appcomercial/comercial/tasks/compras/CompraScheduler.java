package com.appcomercial.comercial.tasks.compras;

import com.appcomercial.comercial.models.compras.Compra;
import com.appcomercial.comercial.models.compras.DetalleCompra;
import com.appcomercial.comercial.models.compras.EstadoCompra;
import com.appcomercial.comercial.repositories.CompraRepository;
import com.appcomercial.comercial.services.CompraService;
import com.appcomercial.comercial.services.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CompraScheduler {
    private final CompraRepository compraRepository;
    private final CompraService compraService; // Inyectamos el servicio

    @Scheduled(fixedRate = 60000)
    public void consolidarComprasExpiradas() {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(5);
        List<Compra> comprasAConfirmar = compraRepository.findByEstadoAndFechaHoraBefore(EstadoCompra.PENDIENTE, limite);

        for (Compra compra : comprasAConfirmar) {
            try {
                // Procesamos individualmente: si falla una, la siguiente sigue igual
                compraService.consolidarCompraScheduler(compra);
                log.info("Compra {} consolidada correctamente", compra.getId());
            } catch (Exception e) {
                log.error("Error al consolidar la compra {}: {}", compra.getId(), e.getMessage());
            }
        }
    }
}
