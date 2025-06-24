package org.example.agregador.models.consenso;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EstadoConsenso {
    private Boolean multiplesMenciones;
    private Boolean mayoriaSimple;
    private Boolean absoluta;
}
