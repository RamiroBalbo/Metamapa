package org.example.agregador.schedulers.estadisticas.entidades;

import lombok.*;
import org.example.agregador.schedulers.estadisticas.entidades.TipoDeCampo;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticaCalculada {
        private Object parametro1;
        private Object parametro2;

        private TipoDeCampo tipo;
}

