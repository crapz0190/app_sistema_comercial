package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.catalogo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoriaRepository extends JpaRepository<Categoria, UUID> {
    // Buscamos solo las raíces (padre es null)
    List<Categoria> findByPadreIsNull();

    // 👈 NUEVO: Busca si ya existe el nombre bajo un mismo padre (o raíz si padre es null)
    boolean existsByNombreIgnoreCaseAndPadre(String nombre, Categoria padre);
}
