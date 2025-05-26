package org.example.agregador.models.dtos.inputDTOs;

import domain.persona.Contribuyente;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Getter
public class SolicitudDTO {
    private UUID hechoId;
    private String descripcion;
    private UUID contribuyenteId;
    private LocalDate fechaResolucion;

}