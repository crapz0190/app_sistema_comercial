package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.proveedorDtos.ProveedorRequestDTO;
import com.appcomercial.comercial.dtos.proveedorDtos.ProveedorResponseDTO;
import com.appcomercial.comercial.dtos.proveedorDtos.ProveedorUpdateRequestDTO;
import com.appcomercial.comercial.exceptions.ConflictException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.compras.Proveedor;
import com.appcomercial.comercial.repositories.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    @Transactional(readOnly = true)
    public List<ProveedorResponseDTO> listarActivos() {
        return proveedorRepository.findByActivoTrue().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProveedorResponseDTO> listarInactivos() {
        return proveedorRepository.findByActivoFalse().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public ProveedorResponseDTO guardar(ProveedorRequestDTO dto) {
        String cuitLimpio = dto.cuit().trim();
        if (proveedorRepository.existsByCuit(cuitLimpio)) {
            throw new ConflictException("Ya existe un proveedor registrado con el CUIT: " + cuitLimpio);
        }

        // Usamos el constructor parametrizado definido en la entidad
        // Esto garantiza que el proveedor nazca con sus datos mínimos indispensables.
        Proveedor proveedor = new Proveedor(
                dto.razonSocial().trim(),
                cuitLimpio,
                dto.telefono() != null ? dto.telefono().trim() : null,
                dto.email() != null ? dto.email().trim() : null
        );

        // El constructor ya lo pone como activo por defecto,
        // pero si el DTO explícitamente dice lo contrario, lo respetamos:
        if (dto.estaActivo() != null) {
            proveedor.setActivo(dto.estaActivo());
        }

        Proveedor guardado = proveedorRepository.save(proveedor);
        return convertirADTO(guardado);
    }

    @Transactional
    public ProveedorResponseDTO modificar(UUID id, ProveedorUpdateRequestDTO dto) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con ID: " + id));

        // Para las modificaciones los setters están perfectos (respaldados por el Dirty Checking de JPA)
        proveedor.setRazonSocial(proveedor.getRazonSocial());
        proveedor.setCuit(proveedor.getCuit());
        proveedor.setTelefono(dto.telefono() != null ? dto.telefono().trim() : null);
        proveedor.setEmail(dto.email() != null ? dto.email().trim() : null);

        if (dto.estaActivo() != null) {
            proveedor.setActivo(dto.estaActivo());
        }

        return convertirADTO(proveedor);
    }

    @Transactional
    public void inhabilitarEstado(UUID id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con ID: " + id));

        proveedor.setActivo(false);
    }

    @Transactional
    public ProveedorResponseDTO habilitarEstado(UUID id, Boolean activo) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con ID: " + id));

        proveedor.setActivo(activo);
        return convertirADTO(proveedor);
    }

    private ProveedorResponseDTO convertirADTO(Proveedor p) {
        return new ProveedorResponseDTO(
                p.getId(),
                p.getRazonSocial(),
                p.getCuit(),
                p.getTelefono(),
                p.getEmail(),
                p.getActivo()
        );
    }
}