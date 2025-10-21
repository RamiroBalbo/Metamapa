package org.example.agregador.models.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.entities.Estado;

import java.util.UUID;

@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CambioDeHechoDTO {
    private Estado estado;
    private UUID hechoId;
}
