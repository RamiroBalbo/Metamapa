package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Data
@Getter
public class SolicitudInputDTO {
    private UUID hechoId;
    private String descripcion;
    private UUID contribuyenteId;
    private String contribuyenteUsuario;

}