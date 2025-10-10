package org.example.orquestador.models.entities.consenso;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EstadoConsenso {
    private Boolean multiplesMenciones;
    private Boolean mayoriaSimple;
    private Boolean absoluta;
}
