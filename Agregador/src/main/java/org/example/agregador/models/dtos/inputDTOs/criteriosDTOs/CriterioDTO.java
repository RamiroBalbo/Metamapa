package org.example.agregador.models.dtos.inputDTOs.criteriosDTOs;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.Getter;
import org.example.agregador.models.entities.filtro.TipoFiltro;

@Getter
@Data
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,   // se basará en un nombre
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "tipoFiltro",      // el campo que determina la subclase
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = CriterioStringDTO.class, name = "FILTRO_POR_CATEGORIA"),
        @JsonSubTypes.Type(value = CriterioUbicacionDTO.class, name = "FILTRO_POR_UBICACION"),
        @JsonSubTypes.Type(value = CriterioFechaDTO.class, name = "FILTRO_POR_FECHA")
})
public class CriterioDTO {
    protected TipoFiltro tipoFiltro;
}
