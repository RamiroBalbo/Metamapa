package org.example.orquestador.models.graphql;

import lombok.Data;
import org.example.orquestador.models.dto.ColeccionDTO;

import java.util.List;

@Data
public class GraphQLColeccionDTO {
    private DataContainer data;
    private List<GraphQLError> errors;

    @Data
    public static class DataContainer {
        private ColeccionDTO coleccion;
    }

    @Data
    public static class GraphQLError {
        private String message;
    }
}
