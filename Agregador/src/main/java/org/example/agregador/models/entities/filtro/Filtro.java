package org.example.agregador.models.entities.filtro;




import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.agregador.models.entities.Hecho;

import java.util.List;

//TODO: Hay q cambiar el diseño de los filtros,
// no se pueden persistir si no tienen ningun atributo
// el id es para que se levante el backend sino rompe.


@NoArgsConstructor
@Getter
@Table(name = "Filtros")
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_filtro", discriminatorType = DiscriminatorType.STRING)
public class Filtro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Enumerated(EnumType.STRING)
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
