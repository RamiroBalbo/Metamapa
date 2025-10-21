package org.example.orquestador.models.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.orquestador.models.entities.AlgoritmosConsenso;

import java.util.List;
import java.util.UUID;

@Data
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ColeccionDTO {
    private UUID IdColeccion;
    private String TituloColeccion;
    private String DescripcionColeccion;
    private AlgoritmosConsenso algoritmoDeConsenso;
    private List<HechoDTO> Hechos;
    private CriterioStringDTO criterioStringDTO;
    private CriterioFechaRangoDTO criterioFechaRangoDTO;
    private CriterioUbicacionDTO criterioUbicacionDTO; // Para manejar '1900-2000' o un formato de rango
}

