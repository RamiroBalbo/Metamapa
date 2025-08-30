package org.example.agregador.models.entities.filtro;




import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.agregador.models.entities.Hecho;

import java.util.List;

//TODO: Hay q cambiar el diseño de los filtros,
// no se pueden persistir si no tienen ningun atributo
// el id es para que se levante el backend sino rompe.


@NoArgsConstructor
@Getter
@Embeddable
public class Filtro {
    protected TipoFiltro tipoDeFiltro;

    public Filtro(TipoFiltro tipoDeFiltro) {
        this.tipoDeFiltro = tipoDeFiltro;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos){
        return hechos.stream().filter(this::condicion).toList();
    }

    protected Boolean condicion(Hecho hecho) {
        return true;
    };
}
