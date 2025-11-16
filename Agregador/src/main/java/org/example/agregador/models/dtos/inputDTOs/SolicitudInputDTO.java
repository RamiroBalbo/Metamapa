package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Data
@Getter
public class SolicitudInputDTO {
    private UUID hechoId;
    private String descripcion;
    private String contribuyenteUsuario; //agregue esto porque guardar el id no es posible ni recomendable
    private UUID contribuyenteId;       //y no queria reemplazar el otro campo por is se usaba en otro lado

}