package org.example.agregador.models.dtos.outputDTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.entities.ubicacion.Ciudad;
import org.example.agregador.models.entities.ubicacion.Municipio;
import org.example.agregador.models.entities.ubicacion.Provincia;

@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UbicacionFijaOutputDTO {
    private String provincia;
    private String municipio;
    private String ciudad;
}
