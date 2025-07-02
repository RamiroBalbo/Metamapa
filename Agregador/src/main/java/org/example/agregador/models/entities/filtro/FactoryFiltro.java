package org.example.agregador.models.entities.filtro;

import org.apache.coyote.BadRequestException;
import org.example.agregador.models.dtos.inputDTOs.FiltroRequestDTO;
import org.example.agregador.models.entities.filtro.filtroParaFechas.FiltroEntreFechas;
import org.example.agregador.models.entities.filtro.filtroParaFechas.FiltroPorFechaDeAcontecimiento;
import org.example.agregador.models.entities.filtro.filtroParaFechas.FiltroPorFechaDeCarga;
import org.modelmapper.ModelMapper;
import java.util.List;

public class FactoryFiltro {
    public static List<Filtro> crearListaFiltros(List<FiltroRequestDTO> filtrosRequest) throws FiltroCreationException {
        try {
            return filtrosRequest.stream()
                    .map(FactoryFiltro::crearFiltro)
                    .toList();
        } catch (Exception e) {
            throw new FiltroCreationException("Error al crear lista de filtros", e);
        }
    }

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
    public static Filtro crearFiltro(FiltroRequestDTO filtroRequestDTO) throws FiltroCreationException {
        try {
            ModelMapper modelMapper = new ModelMapper();
            TipoFiltro tipoFiltro = filtroRequestDTO.getTipoFiltro();
            Object dto = filtroRequestDTO.getDto();

            switch (tipoFiltro) {
                case FILTRO_POR_ETIQUETA:
                    FiltroPorEtiqueta filtroDto = modelMapper.map(dto, FiltroPorEtiqueta.class);
                    return new FiltroPorEtiqueta(filtroDto.getEtiqueta());
                case FILTRO_POR_TITULO:
                    FiltroPorTitulo filtroDto2 = modelMapper.map(dto, FiltroPorTitulo.class);
                    return new FiltroPorTitulo(filtroDto2.getTitulo());
                case FILTRO_POR_ORIGEN:
                    FiltroPorOrigen filtroDto3 = modelMapper.map(dto, FiltroPorOrigen.class);
                    return new FiltroPorOrigen(filtroDto3.getOrigen());
                case FILTRO_POR_CONSENSO:
                    FiltroPorConsenso filtroDto4 = modelMapper.map(dto, FiltroPorConsenso.class);
                    return new FiltroPorConsenso(filtroDto4.getAlgoritmoDeConsenso());
                case FILTRO_POR_UBICACION:
                    FiltroPorUbicacion filtroDto5 = modelMapper.map(dto, FiltroPorUbicacion.class);
                    return new FiltroPorUbicacion(filtroDto5.getLatitud(), filtroDto5.getLongitud());
                case FILTRO_POR_CATEGORIA:
                    FiltroPorCategoria filtroDto6 = modelMapper.map(dto, FiltroPorCategoria.class);
                    return new FiltroPorCategoria(filtroDto6.getCategoria());
                case FILTRO_POR_CONTRIBUYENTE:
                    FiltroPorContribuyente filtroDto7 = modelMapper.map(dto, FiltroPorContribuyente.class);
                    return new FiltroPorContribuyente(filtroDto7.getNombre(), filtroDto7.getApellido());
                case FILTRO_ENTRE_FECHAS:
                    FiltroEntreFechas filtroDto8 = modelMapper.map(dto, FiltroEntreFechas.class);
                    return new FiltroEntreFechas(filtroDto8.getFecha(), filtroDto8.getFechaFin());
                case FILTRO_POR_FECHA_DE_CARGA:
                    FiltroPorFechaDeCarga filtroDto9 = modelMapper.map(dto, FiltroPorFechaDeCarga.class);
                    return new FiltroPorFechaDeCarga(filtroDto9.getFecha());
                case FILTRO_POR_FECHA:
                    FiltroPorFechaDeAcontecimiento filtroDto10 = modelMapper.map(dto, FiltroPorFechaDeAcontecimiento.class);
                    return new FiltroPorFechaDeAcontecimiento(filtroDto10.getFecha());
                default:
                    throw new FiltroInvalidoException("Tipo de filtro desconocido: " + tipoFiltro);
            }
        } catch (Exception e) {
            throw new FiltroCreationException("Error al crear filtro para tipo: " + filtroRequestDTO.getTipoFiltro(), e);
        }
    }
}