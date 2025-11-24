package org.example.orquestador.models.graphql;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.example.orquestador.models.dto.HechoDTO;
import org.example.orquestador.models.dto.PageResponseDTO;

import java.util.List;
import java.util.UUID;

@Data
public class GraphQLColeccionFiltradaDTO {

    private DataContainer data;
    private List<GraphQLError> errors;

    @Data
    public static class DataContainer {
        @JsonProperty("coleccionFiltrada")
        private PageResponseDTO<HechoDTO> hechosFiltrados;
    }

    @Data
    public static class GraphQLError {
        private String message;
    }
}
