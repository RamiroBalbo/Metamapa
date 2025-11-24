package org.example.orquestador.models.graphql;

import lombok.Data;
import org.example.orquestador.models.dto.ColeccionDTO;
import org.example.orquestador.models.dto.PageResponseDTO;

import java.util.List;

@Data
public class GraphQLColeccionesDTO {

    private DataContainer data;
    private List<GraphQLColeccionFiltradaDTO.GraphQLError> errors;

    @Data
    public static class DataContainer {
        private PageResponseDTO<ColeccionDTO> colecciones;
    }

    @Data
    public static class GraphQLError {
        private String message;
    }
}
