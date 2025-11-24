package org.example.agregador.models.entities.filtro;

import org.apache.coyote.BadRequestException;
import org.example.agregador.models.dtos.inputDTOs.FiltroRequestDTO;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.filtro.filtroParaFechas.FiltroEntreFechas;
import org.example.agregador.models.entities.filtro.filtroParaFechas.FiltroPorFechaDeAcontecimiento;
import org.example.agregador.models.entities.filtro.filtroParaFechas.FiltroPorFechaDeCarga;
import org.modelmapper.ModelMapper;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class FactoryFiltro {

    public static class FiltroCreationException extends RuntimeException {
        private FiltroCreationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    public static class FiltroInvalidoException extends FiltroCreationException {
        public FiltroInvalidoException(String message) {
            super(message, null);
        }
    }

    //TODO: Actualizar diagrama de clases
    public static Filtro crearFiltro(TipoFiltro tipoFiltro, Object object) throws FiltroCreationException {
        try {
            ModelMapper modelMapper = new ModelMapper();
            if (object == null) {
                return null;
            }

            switch (tipoFiltro) {
                case FILTRO_POR_ETIQUETA:
                    FiltroPorEtiqueta filtroDto = modelMapper.map(object, FiltroPorEtiqueta.class);
                    return new FiltroPorEtiqueta(filtroDto.getEtiqueta());
                case FILTRO_POR_TITULO:
                    FiltroPorTitulo filtroDto2 = modelMapper.map(object, FiltroPorTitulo.class);
                    return new FiltroPorTitulo(filtroDto2.getTitulo());
                case FILTRO_POR_ORIGEN:
                    FiltroPorOrigen filtroDto3 = modelMapper.map(object, FiltroPorOrigen.class);
                    return new FiltroPorOrigen(filtroDto3.getOrigen());
                case FILTRO_POR_CONSENSO:
                    FiltroPorConsenso filtroDto4 = modelMapper.map(object, FiltroPorConsenso.class);
                    return new FiltroPorConsenso(filtroDto4.getAlgoritmoDeConsenso());
                case FILTRO_POR_UBICACION:
                    FiltroPorUbicacion filtroDto5 = modelMapper.map(object, FiltroPorUbicacion.class);
                    return new FiltroPorUbicacion(filtroDto5.getLatitud(), filtroDto5.getLongitud());
                case FILTRO_POR_CATEGORIA:
                    FiltroPorCategoria filtroDto6 = modelMapper.map(object, FiltroPorCategoria.class);
                    return new FiltroPorCategoria(filtroDto6.getCategoria());
                case FILTRO_POR_CONTRIBUYENTE:
                    FiltroPorContribuyente filtroDto7 = modelMapper.map(object, FiltroPorContribuyente.class);
                    return new FiltroPorContribuyente(filtroDto7.getNombre(), filtroDto7.getApellido());
                case FILTRO_ENTRE_FECHAS:
                    FiltroEntreFechas filtroDto8 = modelMapper.map(object, FiltroEntreFechas.class);
                    return new FiltroEntreFechas(filtroDto8.getFecha(), filtroDto8.getFechaFin());
                case FILTRO_POR_FECHA_DE_CARGA:
                    FiltroPorFechaDeCarga filtroDto9 = modelMapper.map(object, FiltroPorFechaDeCarga.class);
                    return new FiltroPorFechaDeCarga(filtroDto9.getFecha());
                case FILTRO_POR_FECHA:
                    FiltroPorFechaDeAcontecimiento filtroDto10 = modelMapper.map(object, FiltroPorFechaDeAcontecimiento.class);
                    return new FiltroPorFechaDeAcontecimiento(filtroDto10.getFecha());
                default:
                    throw new FiltroInvalidoException("Tipo de filtro desconocido: " + tipoFiltro);
            }
        } catch (Exception e) {
            throw new FiltroCreationException("Error al crear filtro para tipo: " + tipoFiltro, e);
        }
    }
}