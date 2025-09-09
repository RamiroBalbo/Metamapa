package org.example.agregador.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;

@Data
@Setter
public class ContribuyenteOutputDTO {
    private UUID id;
    private String nombre;
    private String apellido;
    private ZonedDateTime fechaNacimiento;
}
