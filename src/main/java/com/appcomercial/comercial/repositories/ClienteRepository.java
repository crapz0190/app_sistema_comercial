package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.clientes.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {
    boolean existsByDni(String dni);

    Optional<Cliente> findByDni(String dni);

    List<Cliente> findByFiadoHabilitadoTrue();

    List<Cliente> findByFiadoHabilitadoFalse();
}
