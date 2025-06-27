// Coleccion.java
package org.example.agregador.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.filtro.Filtro;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Coleccion {

    @Id
    private UUID idColeccion;

    private String titulo;

    private String descripcion;

    private AlgoritmoDeConsenso algoritmoAsociado;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "coleccion_hecho",
            joinColumns = @JoinColumn(name = "coleccion_id"),
            inverseJoinColumns = @JoinColumn(name = "hecho_id")
    )
    private List<Hecho> hechos = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "coleccion_filtro", joinColumns = @JoinColumn(name = "coleccion_id"))
    private List<Filtro> criteriosDePertenencia = new ArrayList<>();

    public Coleccion(String titulo, String descripcion) {
        this.idColeccion = UUID.randomUUID();
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criteriosDePertenencia.add(new Filtro());
    }
}
