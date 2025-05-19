package org.example.agregador.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Data
@Setter
public class coleccionOutputDTO {
    private UUID IdColeccion;
    private String NombreColeccion;
    private String DescripcionColeccion;
    private List<HechoOutputDTO> Hechos;

}
