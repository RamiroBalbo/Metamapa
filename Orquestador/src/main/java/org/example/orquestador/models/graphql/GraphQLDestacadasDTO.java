package org.example.orquestador.models.graphql;

import lombok.Data;
import org.example.orquestador.models.dto.ColeccionDTO;
import org.example.orquestador.models.dto.HechoDTO;
import org.example.orquestador.models.dto.PageResponseDTO;

import java.util.List;
import java.util.UUID;

@Data
public class GraphQLDestacadasDTO {
    private DataContainer data;

    @Data
    public static class DataContainer {
        private List<ColeccionGraphItem> coleccionesDestacadas;
    }

    @Data
    public static class ColeccionGraphItem {
        private UUID idColeccion;
        private String tituloColeccion;
        private String descripcionColeccion;
        private String algoritmoDeConsenso;

        private PageResponseDTO<HechoDTO> hechos;
    }
}
