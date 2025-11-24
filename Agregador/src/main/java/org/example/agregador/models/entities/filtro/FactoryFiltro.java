package org.example.agregador.models.entities.filtro;

import org.example.agregador.models.dtos.inputDTOs.FiltroRequestDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioFechaDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioStringDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioUbicacionDTO;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class FactoryFiltro {


    public static class FiltroCreationException extends RuntimeException {
        private FiltroCreationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    public class FiltroInvalidoException extends FiltroCreationException {
        public FiltroInvalidoException(String message) {
            super(message, null);
        }
    }

    //TODO: Actualizar diagrama de clases
    public Filtro crearFiltro(TipoFiltro tipoFiltro, Object dto) throws FiltroCreationException {
        try {
            ModelMapper modelMapper = new ModelMapper();
            if (dto == null) {
                System.out.println("dto es null");
                return null;
            }

            switch (tipoFiltro) {
                case FILTRO_POR_ETIQUETA:
                    CriterioStringDTO criterioDTO = modelMapper.map(dto, CriterioStringDTO.class);
                    return new FiltroPorEtiqueta(criterioDTO.getCadena());
                case FILTRO_POR_TITULO:
                    CriterioStringDTO criterioDTO2 = modelMapper.map(dto, CriterioStringDTO.class);
                    return new FiltroPorTitulo(criterioDTO2.getCadena());
                case FILTRO_POR_ORIGEN:
                    CriterioStringDTO criterioDTO3 = modelMapper.map(dto, CriterioStringDTO.class);
                    return new FiltroPorOrigen(criterioDTO3.getCadena());
                case FILTRO_POR_CATEGORIA:
                    CriterioStringDTO criterioDTO5 = modelMapper.map(dto, CriterioStringDTO.class);
                    return new FiltroPorCategoria(criterioDTO5.getCadena());
                case FILTRO_POR_UBICACION:
                    CriterioUbicacionDTO criterioDTO6 = modelMapper.map(dto, CriterioUbicacionDTO.class);
                    return new FiltroPorUbicacion(criterioDTO6.getProvincia(), criterioDTO6.getMunicipio(), criterioDTO6.getCiudad());
                case FILTRO_POR_FECHAS_DE_ACONTECIMIENTO:
                    CriterioFechaDTO filtroDto8 = modelMapper.map(dto, CriterioFechaDTO.class);
                    return new FiltroPorFechaDeAcontecimiento(filtroDto8.getFechaInicio(), filtroDto8.getFechaFin());
                case FILTRO_POR_FECHAS_DE_CARGA:
                    CriterioFechaDTO filtroDto9 = modelMapper.map(dto, CriterioFechaDTO.class);
                    return new FiltroPorFechaDeAcontecimiento(filtroDto9.getFechaInicio(), filtroDto9.getFechaFin());
                default:
                    throw new FiltroInvalidoException("Tipo de filtro desconocido: " + tipoFiltro);
            }
        } catch (Exception e) {
            throw new FiltroCreationException("Error al crear filtro para tipo: " + tipoFiltro, e);
        }
    }

}