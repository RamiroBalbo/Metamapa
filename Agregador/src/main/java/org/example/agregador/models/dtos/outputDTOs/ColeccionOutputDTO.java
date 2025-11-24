package org.example.agregador.models.dtos.outputDTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.FiltroRequestDTO;
import org.example.agregador.models.entities.Coleccion;

import java.util.List;
import java.util.UUID;

@Data
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ColeccionOutputDTO {
    private UUID IdColeccion;
    private String TituloColeccion;
    private String DescripcionColeccion;
    private AlgoritmoDeConsenso algoritmoDeConsenso;
    private List<HechoOutputDTO> hechos;

    // Criterio de pertenencia
    private List<FiltroRequestDTO> filtros;

    public static ColeccionOutputDTO fromEntity(Coleccion coleccion) {
        if (coleccion == null) {
            return null;
        }

        ColeccionOutputDTO dto = new ColeccionOutputDTO();
        dto.setIdColeccion(coleccion.getId());
        dto.setTituloColeccion(coleccion.getTitulo());

        if (coleccion.getDescripcion() != null && coleccion.getDescripcion().length() > 50) {
            dto.setDescripcionColeccion(coleccion.getDescripcion().substring(0, 47) + "...");
        } else {
            dto.setDescripcionColeccion(coleccion.getDescripcion());
        }
        return dto;
    }
}
