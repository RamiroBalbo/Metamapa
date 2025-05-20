package org.example.fuenteproxy.models;

import lombok.Data;

import java.util.List;

@Data
public class ApiDesastresResponseDTO {
    private List<ApiDesastreDTO> data;
}
