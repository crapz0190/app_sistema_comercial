package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.compras.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProveedorRepository extends JpaRepository<Proveedor, UUID> {
    boolean existsByCuit(String cuit);

    // Te trae solo los proveedores que están de alta
    List<Proveedor> findByActivoTrue();

    // Te trae solo los proveedores que están inactivos
    List<Proveedor> findByActivoFalse();
}
