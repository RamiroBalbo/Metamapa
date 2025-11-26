package org.example.agregador.models.dtos.outputDTOs;

import lombok.*;
import org.example.agregador.models.dtos.inputDTOs.CategoriaDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Data
@Setter
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class HechoOutputDTO {
    private UUID id;
    private String titulo;
    private String descripcion;
    private CategoriaOutputDTO categoria;
    private ZonedDateTime fechaDelAcontecimiento;
    private ZonedDateTime fechaDeCarga;
    private Double lat;
    private Double lon;
    private String ciudad;
    private String municipio;
    private String provincia;
    private String calle;
    private Integer altura;
    private Origen origen;
    private List<String> filePath;
    private List<String> multimediaPaths;

    public static HechoOutputDTO fromEntity(Hecho e) {
        if (e == null) return null;

        HechoOutputDTO dto = new HechoOutputDTO();
        dto.setId(e.getId());
        dto.setTitulo(e.getTitulo());
        dto.setDescripcion(e.getDescripcion());

        if (e.getUbicacion() != null) {

            if (e.getUbicacion().getProvincia() != null) {
                dto.setProvincia(e.getUbicacion().getProvincia().getNombre());
            }

            if (e.getUbicacion().getMunicipio() != null) {
                dto.setMunicipio(e.getUbicacion().getMunicipio().getNombre());
            }

            if (e.getUbicacion().getCiudad() != null) {
                dto.setCiudad(e.getUbicacion().getCiudad().getNombre());
            }

            if (e.getUbicacion().getCalle() != null) {
                dto.setCalle(e.getUbicacion().getCalle());
            }

            if (e.getUbicacion().getAltura() != null) {
                dto.setAltura(e.getUbicacion().getAltura());
            }

            dto.setLat(e.getUbicacion().getLatitud());
            dto.setLon(e.getUbicacion().getLongitud());
        }

        dto.setOrigen(e.getOrigen());
        dto.setFilePath(e.getMultimediaPaths());

        if (e.getCategoria() != null) {
            CategoriaOutputDTO categoriaOutputDTO = new CategoriaOutputDTO();
            categoriaOutputDTO.setId(e.getCategoria().getId());
            categoriaOutputDTO.setNombre(e.getCategoria().getNombre());
            dto.setCategoria(categoriaOutputDTO);
        }

        dto.setFechaDelAcontecimiento(e.getFechaDelAcontecimiento());
        dto.setFechaDeCarga(e.getFechaDeCarga());

        return dto;
    }

}

