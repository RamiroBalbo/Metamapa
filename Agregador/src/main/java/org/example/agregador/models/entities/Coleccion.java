// Coleccion.java
package org.example.agregador.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.strategies.IAlgoritmoConsenso;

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

    private IAlgoritmoConsenso unAlgoritmo;

    private List<Hecho> hechos = new ArrayList<>();

    private List<Filtro> criteriosDePertenencia = new ArrayList<>();

    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criteriosDePertenencia.add(new Filtro());
    }

    public void cambiarAlgoritmo(IAlgoritmoConsenso algoritmo) {
        this.setUnAlgoritmo(algoritmo);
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