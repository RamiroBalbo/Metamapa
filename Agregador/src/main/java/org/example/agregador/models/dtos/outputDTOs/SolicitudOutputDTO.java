package org.example.agregador.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Personas.Contribuyente;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Setter
public class SolicitudOutputDTO {
    private UUID solicitudId;
    private HechoOutputDTO hecho;
    private String descripcion;
    private Estado estado;
    private ContribuyenteOutputDTO contribuyente;
    private LocalDate fechaResolucion;

}
