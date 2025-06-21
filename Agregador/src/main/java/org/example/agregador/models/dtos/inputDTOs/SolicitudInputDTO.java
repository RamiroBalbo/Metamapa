package org.example.agregador.models.dtos.inputDTOs;

import domain.persona.Contribuyente;
import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Data
@Getter
public class SolicitudInputDTO {
    private UUID hechoId;
    private String descripcion;
    private UUID contribuyenteId;

}