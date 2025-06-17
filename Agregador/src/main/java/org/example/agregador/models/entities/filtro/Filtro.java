package org.example.agregador.models.entities.filtro;



import jakarta.persistence.Embeddable;
import org.example.agregador.models.entities.Hecho;

import java.util.List;

@Embeddable
public class Filtro {
    public List<Hecho> aplicarFiltro(List<Hecho> hechos){
        return hechos.stream().filter(this::condicion).toList();
    }

    protected Boolean condicion(Hecho hecho) {
        return true;
    };
}
