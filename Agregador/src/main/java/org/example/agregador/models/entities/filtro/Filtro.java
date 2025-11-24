package org.example.agregador.models.entities.filtro;




import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.agregador.models.entities.Hecho;

import java.util.List;
import java.util.UUID;

//TODO: Hay q cambiar el diseño de los filtros,
// no se pueden persistir si no tienen ningun atributo
// el id es para que se levante el backend sino rompe.


@NoArgsConstructor
@Getter
@Table(name = "Filtros")
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_de_filtro_enum", discriminatorType = DiscriminatorType.STRING, length = 50)
public class Filtro {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    protected UUID id;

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
    }
}

