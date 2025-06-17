package org.example.fuenteproxy.models.dtos.metaMapa;

import lombok.Data;

import java.util.List;

@Data
public class HechoResponseDTO {

    private List<HechoInputDTO> hechos;
}
