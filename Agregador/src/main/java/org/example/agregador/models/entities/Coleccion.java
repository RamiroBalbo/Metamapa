// Coleccion.java
package org.example.agregador.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.strategies.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.example.agregador.models.consenso.AlgoritmoDeConsenso.mayoriaSimple;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Colecciones")
public class Coleccion {

    //TODO:VER CUANDO SE SETEA LA ID EN SERVICE
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "UUID")
    private UUID id;

    @Column(name = "Titulo", nullable = false)
    private String titulo;

    @Column(name = "Descripcion", nullable = false)
    private String descripcion;

    @Convert(converter = AlgoritmoConversor.class)
    @Column(name = "Algoritmo")
    private IAlgoritmoConsenso unAlgoritmo;

    @ManyToMany
    @JoinTable(name = "hechos", joinColumns = @JoinColumn(name = "coleccion_id"),
            inverseJoinColumns = @JoinColumn(name = "hecho_id"))
    private List<Hecho> hechos = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "Filtros", joinColumns = @JoinColumn(name = "coleccion_id"))
    private List<Filtro> criteriosDePertenencia = new ArrayList<>();

    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criteriosDePertenencia.add(new Filtro());
    }


    public void actuarSegunAlgoritmo() {

        List<Hecho> hechos = this.getHechos();
        if (unAlgoritmo == null) {
            hechos.forEach(hecho -> hecho.marcarConsenso(AlgoritmoDeConsenso.sinFiltro)); // ver si no se puede delegar
        } else {
            this.unAlgoritmo.aplicarAlgoritmo(hechos);
        }
    }
}