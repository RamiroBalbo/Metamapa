package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import org.example.orquestador.models.entities.Estado;

import java.time.ZonedDateTime;
import java.util.UUID;

@Data
@Getter
public class SolicitudDTO {
    private UUID solicitudId;
    private UUID hechoId;
    private String descripcion;
    private String contribuyenteUsuario;
    private UUID contribuyenteId;
    private Estado estado;
}
