package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Solicitud;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;

@Data
@Getter
public class CambioDeEstadoInputDTO {
    private Estado estado;
    private UUID administradorId;
    private UUID solicitudId;
}
