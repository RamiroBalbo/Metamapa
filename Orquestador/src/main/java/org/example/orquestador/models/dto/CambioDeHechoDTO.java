package org.example.orquestador.models.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.orquestador.models.entities.Estado;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CambioDeHechoDTO {
    private UUID hechoId;
    private Estado estado; //a cambiar
}
