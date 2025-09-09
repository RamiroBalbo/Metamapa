package org.example.agregador.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;
import org.example.agregador.models.entities.Estado;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;

@Data
@Setter
public class CambioDeEstadoOutputDTO {
    private Estado estadoActual;
    private UUID administradorId;
    private ZonedDateTime fechaResolucion;
    private UUID solicitudId;
}
