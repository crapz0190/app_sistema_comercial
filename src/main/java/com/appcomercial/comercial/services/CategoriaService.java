package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.categoriaDtos.CategoriaArbolResponseDTO;
import com.appcomercial.comercial.dtos.categoriaDtos.CategoriaRequestDTO;
import com.appcomercial.comercial.dtos.categoriaDtos.CategoriaResponseDTO;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import com.appcomercial.comercial.exceptions.ConflictException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.catalogo.Categoria;
import com.appcomercial.comercial.repositories.CategoriaRepository;
import com.appcomercial.comercial.repositories.ProductoRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Transactional
    public CategoriaResponseDTO guardarCategoria(CategoriaRequestDTO dto) {
        String nombre = dto.nombre().trim();
        Categoria padre = null;

        // 1. Buscamos padre si viene en el DTO
        if (dto.padreId() != null) {
            padre = categoriaRepository.findById(dto.padreId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría padre no encontrada con ID: " + dto.padreId()));
        }

        // 2. Validación anti-duplicados
        if (categoriaRepository.existsByNombreIgnoreCaseAndPadre(nombre, padre)) {
            String msg = (padre != null)
                    ? "Ya existe la subcategoría '" + nombre + "' dentro de " + padre.getNombre()
                    : "Ya existe la categoría raíz '" + nombre + "'";
            throw new ConflictException(msg);
        }

        // 3. Uso de constructores personalizados (Más limpio y seguro)
        Categoria nuevaCategoria = (padre != null)
                ? new Categoria(nombre, padre)
                : new Categoria(nombre);

        Categoria guardada = categoriaRepository.save(nuevaCategoria);

        return new CategoriaResponseDTO(
                guardada.getId(),
                guardada.getNombre(),
                guardada.getPadre() != null ? guardada.getPadre().getId() : null,
                guardada.getPadre() != null ? guardada.getPadre().getNombre() : null
        );
    }

    // 1. Cambiamos el tipo de retorno al DTO y lo hacemos ReadOnly para mejorar rendimiento
    @Transactional(readOnly = true)
    public List<CategoriaArbolResponseDTO> obtenerArbolCategorias() {
        // Traemos solo las raíces desde la base de datos
        final List<Categoria> raices = categoriaRepository.findByPadreIsNull();

        // 2. Convertimos la lista de entidades a la lista de DTOs usando recursividad
        return raices.stream()
                // seria lo mismo hacer con un lambda tradicional
                // ==> .map(categoria -> this.convertirADTO(categoria))
                // Le estás diciendo a Spring/Java: "Para cada elemento del Stream, aplicale el
                // metodo convertirADTO que vas a encontrar acá mismo, en esta misma clase".
                .map(this::convertirADTO)
                .toList();
    }

    // 3. Metodo helper privado y recursivo para armar el árbol hacia abajo
    // movés toda esa lógica a un metodo privado separado (convertirADTO), lo que hace que tu código sea mucho más fácil de testear, mantener y leer.
    private CategoriaArbolResponseDTO convertirADTO(final Categoria categoria) {
        // Por cada categoría, mapeamos recursivamente sus subcategorías de la misma forma
        final List<CategoriaArbolResponseDTO> subcategoriasDTO = categoria.getSubcategorias().stream()
                .map(this::convertirADTO) // 👈 Magia recursiva: se llama a sí mismo
                .toList();

        // Construimos el DTO de este nivel
        return new CategoriaArbolResponseDTO(
                categoria.getId(),
                categoria.getNombre(),
                subcategoriasDTO
        );
    }

    @Transactional
    public CategoriaResponseDTO modificarCategoria(UUID id, CategoriaRequestDTO dto) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));

        // Validación de auto-referencia
        if (id.equals(dto.padreId())) {
            throw new BusinessRuleException("Una categoría no puede ser padre de sí misma.");
        }

        categoria.setNombre(dto.nombre().trim());

        // Actualización de padre
        if (dto.padreId() != null) {
            Categoria nuevoPadre = categoriaRepository.findById(dto.padreId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría padre no encontrada."));
            categoria.setPadre(nuevoPadre);
        } else {
            categoria.setPadre(null);
        }

        return new CategoriaResponseDTO(categoria.getId(), categoria.getNombre(),
                categoria.getPadre() != null ? categoria.getPadre().getId() : null,
                categoria.getPadre() != null ? categoria.getPadre().getNombre() : null);
    }

    @Transactional
    public void eliminarCategoria(UUID id) {
        Categoria cat = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada."));

        if (!cat.getSubcategorias().isEmpty()) {
            throw new BusinessRuleException("No se puede eliminar: contiene subcategorías.");
        }
        if (productoRepository.existsByCategoriaId(id)) {
            throw new BusinessRuleException("No se puede eliminar: existen productos registrados en esta categoría.");
        }

        categoriaRepository.delete(cat);
    }
}
