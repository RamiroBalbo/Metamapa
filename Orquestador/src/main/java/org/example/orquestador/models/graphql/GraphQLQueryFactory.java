package org.example.orquestador.models.graphql;

import org.example.orquestador.models.dto.ColeccionFiltradaRequest;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GraphQLQueryFactory {

    public String buildColeccionFiltradaQuery(UUID coleccionId, ColeccionFiltradaRequest filtros) {

        String tipoConsenso = valorPorDefecto(filtros.getTipoDeNavegacion(), "Irrestricta");
        String origen = valorPorDefecto(filtros.getOrigen(), "");
        String categoria = valorPorDefecto(filtros.getCategoria(), "");
        String etiqueta = valorPorDefecto(filtros.getEtiqueta(), "");

        String provincia = valorPorDefecto(filtros.getProvincia(), "");
        String municipio = valorPorDefecto(filtros.getMunicipio(), "");
        String ciudad = valorPorDefecto(filtros.getCiudad(), "");

        String fInicio = (filtros.getFechaDeInicioDelAcontecimiento() != null)
                ? filtros.getFechaDeInicioDelAcontecimiento().toString() : "";
        String fFin = (filtros.getFechaDeFinDelAcontecimiento() != null)
                ? filtros.getFechaDeFinDelAcontecimiento().toString() : "";

        return String.format("""
            query {
                coleccionFiltrada(
                    coleccionId: "%s",
                    tipoConsenso: "%s",
                    origen: "%s",
                    categoria: "%s",
                    etiqueta: "%s",
                    provincia: "%s",
                    municipio: "%s",
                    ciudad: "%s",
                    fechaInicio: "%s",
                    fechaFin: "%s",
                    page: %d,
                    size: %d
                ) {
                    content {
                        id
                        descripcion
                        fechaDelAcontecimiento
                        fechaDeCarga
                        origen
                        titulo
                        
                        lat
                        lon
                        provincia
                        municipio
                        ciudad
                        calle
                        altura
                        
                        categoria {
                            id
                            nombre
                        }
                    }
                    totalPages
                    totalElements
                    size
                    number
                    last
                }
            }
        """,
                coleccionId,
                tipoConsenso, origen, categoria, etiqueta,
                provincia, municipio, ciudad,
                fInicio, fFin,
                filtros.getPage(), filtros.getSize()
        );
    }

    private String valorPorDefecto(String valor, String defecto) {
        return (valor != null && !valor.isBlank()) ? valor : defecto;
    }
}
