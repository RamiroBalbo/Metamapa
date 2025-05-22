package org.example.fuentedinamica.models.entities;

import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.enums.Estado;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class CambioEstado {
    private UUID id;

    private Estado estado;
    private LocalDate fechaDeCambio;
    private UUID idHecho;
    private UUID idAdministrador;
}
