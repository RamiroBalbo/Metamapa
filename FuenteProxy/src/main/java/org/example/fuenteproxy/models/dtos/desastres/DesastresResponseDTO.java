package org.example.fuenteproxy.models.dtos.desastres;

import lombok.Data;

import java.util.List;

@Data
public class DesastresResponseDTO {
    private List<DesastresDTO> data;
}
