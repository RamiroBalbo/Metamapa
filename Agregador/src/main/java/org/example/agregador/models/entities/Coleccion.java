// Coleccion.java
package org.example.agregador.models.entities;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.filtro.Filtro;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class Coleccion {

    private UUID id;

    private String titulo;

    private String descripcion;

    private AlgoritmoDeConsenso algoritmoAsociado;

    private List<Hecho> hechos = new ArrayList<>();

    private List<Filtro> criteriosDePertenencia = new ArrayList<>();

    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criteriosDePertenencia.add(new Filtro());
    }
}
