package org.example.fuentedinamica.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.ubicacion.Ubicacion;

import java.util.UUID;

@Data
@Getter
@Setter
public class UbicacionOutputDTO {
    private UUID id;
    private String provincia;
    private String municipio;
    private String ciudad;
    private String calle;
    private Integer altura;
    private Double latitud;
    private Double longitud;

    public static UbicacionOutputDTO fromEntity(Ubicacion ubicacion) {
        if (ubicacion == null) {
            return null;
        }
        UbicacionOutputDTO dto = new UbicacionOutputDTO();

        dto.id = ubicacion.getId();
        dto.calle = ubicacion.getCalle();
        dto.altura = ubicacion.getAltura();
        dto.latitud = ubicacion.getLatitud();
        dto.longitud = ubicacion.getLongitud();

        if (ubicacion.getProvincia() != null) {
            dto.provincia = ubicacion.getProvincia().getNombre();
        }
        if (ubicacion.getMunicipio() != null) {
            dto.municipio = ubicacion.getMunicipio().getNombre();
        }
        if (ubicacion.getCiudad() != null) {
            dto.ciudad = ubicacion.getCiudad().getNombre();
        }

        return dto;

    }
}
