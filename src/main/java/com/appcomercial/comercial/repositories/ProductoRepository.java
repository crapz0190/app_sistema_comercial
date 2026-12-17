package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.catalogo.Producto;
import com.appcomercial.comercial.models.catalogo.ProductoPesable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductoRepository extends JpaRepository<Producto, UUID> {
    boolean existsByCategoriaId(UUID categoriaId);

    // Buscamos por código de barras sin filtrar por activo aquí
    Optional<Producto> findByCodigoBarras(String codigoBarras);

    boolean existsByCodigoBarras(String codigoBarras);

    boolean existsByCodigoBarrasAndActivoTrue(String codigoBarras);

    @Query("SELECT p FROM Producto p WHERE TYPE(p) = :tipo AND p.activo = :estado")
    <T extends Producto> List<T> findByTipoYEstado(@Param("tipo") Class<T> tipo, @Param("estado") boolean estado);
}
