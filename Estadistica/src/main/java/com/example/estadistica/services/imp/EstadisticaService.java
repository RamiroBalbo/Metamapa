package com.example.estadistica.services.imp;

import com.example.estadistica.models.dtos.output.EstadFechaOutputDTO;
import com.example.estadistica.models.dtos.output.EstadNumOutputDTO;
import com.example.estadistica.models.dtos.output.EstadStringOutputDTO;
import com.example.estadistica.models.entities.EstadisticaFecha;
import com.example.estadistica.models.entities.EstadisticaNumerica;
import com.example.estadistica.models.entities.EstadisticaString;
import com.example.estadistica.models.repositories.IEstadisticaFechaRepository;
import com.example.estadistica.models.repositories.IEstadisticaNumericaRepository;
import com.example.estadistica.models.repositories.IEstadisticaStringRepository;
import com.example.estadistica.services.IEstadisticaService;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import java.util.List;

@Import(ModelMapperConfig.class)

@Service
public class EstadisticaService implements IEstadisticaService {
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private IEstadisticaFechaRepository estadisticaFechaRepository;

    @Autowired
    private IEstadisticaNumericaRepository estadisticaNumericaRepository;

    @Autowired
    private IEstadisticaStringRepository estadisticaStringRepository;

    public List<EstadNumOutputDTO> findAllNumericas(){
        List<EstadisticaNumerica> aDevolver = estadisticaNumericaRepository.findAll();

        return aDevolver.stream().map(estadisticaNumerica -> modelMapper.map(estadisticaNumerica, EstadNumOutputDTO.class)).toList();
    }

    public List<EstadStringOutputDTO> findAllStrings(){
        List<EstadisticaString> aDevolver = estadisticaStringRepository.findAll();

        return aDevolver.stream().map(estadisticaString -> modelMapper.map(estadisticaString, EstadStringOutputDTO.class)).toList();
    }

    public List<EstadFechaOutputDTO> findAllFechas(){
        List<EstadisticaFecha> aDevolver = estadisticaFechaRepository.findAll();

        return aDevolver.stream().map(estadisticaFecha -> modelMapper.map(estadisticaFecha, EstadFechaOutputDTO.class)).toList();
    }
}
