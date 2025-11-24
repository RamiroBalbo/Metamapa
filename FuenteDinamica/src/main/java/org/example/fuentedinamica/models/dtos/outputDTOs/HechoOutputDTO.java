package org.example.fuentedinamica.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.models.entities.Hecho;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Setter
public class HechoOutputDTO {
    private UUID id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private ZonedDateTime fechaDelAcontecimiento;
    private ZonedDateTime fechaDeCarga;
    private UbicacionOutputDTO ubicacionDTO;
    private UUID idContribuyente;
    private List<String> multimediaPaths;

    public static HechoOutputDTO fromEntity(Hecho hecho) {
        if (hecho == null) {
            return null;
        }

        HechoOutputDTO dto = new HechoOutputDTO();
        dto.setId(hecho.getId());
        dto.setTitulo(hecho.getTitulo());
        dto.setDescripcion(hecho.getDescripcion());
        dto.setCategoria(hecho.getCategoria().getNombre());
        dto.setFechaDelAcontecimiento(hecho.getFechaDelAcontecimiento());
        dto.setFechaDeCarga(hecho.getFechaDeCarga());

        if (hecho.getUbicacion() != null) {
            dto.setUbicacionDTO(UbicacionOutputDTO.fromEntity(hecho.getUbicacion()));
        }

        dto.setIdContribuyente(hecho.getContribuyente().getId());
        dto.setMultimediaPaths(hecho.getMultimediaPaths());

        return dto;
    }
}
