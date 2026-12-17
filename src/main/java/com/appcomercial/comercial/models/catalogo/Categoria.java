package com.appcomercial.comercial.models.catalogo;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Hibernate puede usarlo, pero tu código no
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "categorias")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(nullable = false, unique = true) // Unica para evitar categorías duplicadas con el mismo nombre
    private String nombre;

    // Relación autoreferenciada: Una categoría tiene un PADRE
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_padre_id")
    @JsonBackReference // CON ESTO EVITAMOS EL BUCLE: Jackson no va a serializar al padre cuando recorra los hijos
    private Categoria padre;

    // Una categoría puede tener muchas categorías HIJAS
    @OneToMany(mappedBy = "padre", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JsonManagedReference // Renderiza las subcategorías hacia abajo en el JSON
    // CON ESTO INDICAMOS EL CAMINO A SEGUIR: Jackson va a renderizar las subcategorías hacia abajo
    private List<Categoria> subcategorias =  new ArrayList<>();

    // 1. Constructor manual para categorías raíz
    public Categoria(String nombre) {
        this.nombre = nombre;
    }

    // 2. Constructor manual para subcategorías
    public Categoria(String nombre, Categoria padre) {
        this.nombre = nombre;
        this.padre = padre;
        if (padre != null) {
            padre.agregarSubcategoria(this);
        }
    }

    // METODO HELPER: Para construir el árbol de forma segura en tus servicios
    public void agregarSubcategoria(Categoria subcategoria) {
        this.subcategorias.add(subcategoria);
        subcategoria.setPadre(this);
    }
}
