package org.example.orquestador.models.dto;

import org.example.orquestador.models.entities.Estado;

import java.time.ZonedDateTime;
import java.util.UUID;

public class CambioDeEstadoDTO {
    private Estado estadoActual;
    private UUID administradorId;
    private ZonedDateTime fechaResolucion;
    private UUID solicitudId;
}
