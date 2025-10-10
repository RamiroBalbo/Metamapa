package org.example.orquestador.models.dto;

import org.example.orquestador.models.entities.Estado;

import java.time.ZonedDateTime;
import java.util.UUID;

public class SolicitudtDTO {
    private UUID solicitudId;
    private HechoDTO hecho;
    private String descripcion;
    private Estado estado;
    private ContribuyenteDTO contribuyente;
    private ZonedDateTime fechaResolucion;

}
