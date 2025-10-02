package com.example.estadistica.service.imp;

import com.example.estadistica.models.dtos.input.EstadisticaInputDTO;
import com.example.estadistica.models.dtos.input.EstadisticaInputFrontDTO;
import com.example.estadistica.models.dtos.output.EstadFechaOutputDTO;
import com.example.estadistica.models.dtos.output.EstadNumOutputDTO;
import com.example.estadistica.models.dtos.output.EstadStringOutputDTO;
import com.example.estadistica.models.entities.*;
import com.example.estadistica.models.repositories.IEstadisticaFechaRepository;
import com.example.estadistica.models.repositories.IEstadisticaNumericaRepository;
import com.example.estadistica.models.repositories.IEstadisticaRepository;
import com.example.estadistica.models.repositories.IEstadisticaStringRepository;
import com.example.estadistica.service.IEstadisticaService;
import com.example.estadistica.models.dtos.EstadisticaCsvDTO;
import org.example.utils.CsvExporter.CsvExporter;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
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

    @Autowired
    private IEstadisticaRepository estadisticaRepository;


    public EstadNumOutputDTO findNumericaById(Long id){

        EstadisticaNumerica aDevolver = estadisticaNumericaRepository.findById(id).orElseThrow(()
                -> new NotFoundException("No existe una estadistica numerica con id " + id.toString()) );

        return modelMapper.map(aDevolver, EstadNumOutputDTO.class);
    }

    public EstadStringOutputDTO findStringById(Long id){
        EstadisticaString aDevolver = estadisticaStringRepository.findById(id).orElseThrow(()
                -> new NotFoundException("No existe una estadistica string con id " + id.toString() ));

        return modelMapper.map(aDevolver, EstadStringOutputDTO.class);
    }

    public EstadFechaOutputDTO findFechaById(Long id){
        EstadisticaFecha aDevolver = estadisticaFechaRepository.findById(id).orElseThrow(()
                -> new NotFoundException("No existe una estadistica fecha con id " + id.toString() ));

        return modelMapper.map(aDevolver, EstadFechaOutputDTO.class);
    }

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

    private void actualizarNumerica(EstadisticaInputFrontDTO dto) {
        EstadisticaNumerica existente = estadisticaNumericaRepository.findById(dto.getId())
                .orElseThrow(() -> new NotFoundException("No existe una estadistica numerica con id " + dto.getId()));
        modelMapper.map(dto, existente);
        estadisticaNumericaRepository.save(existente);
    }

    private void actualizarString(EstadisticaInputFrontDTO dto) {
        EstadisticaString existente = estadisticaStringRepository.findById(dto.getId())
                .orElseThrow(() -> new NotFoundException("No existe una estadistica string con id " + dto.getId()));
        modelMapper.map(dto, existente);
        estadisticaStringRepository.save(existente);
    }

    private void actualizarFecha(EstadisticaInputFrontDTO dto) {
        EstadisticaFecha existente = estadisticaFechaRepository.findById(dto.getId())
                .orElseThrow(() -> new NotFoundException("No existe una estadistica fecha con id " + dto.getId()));
        modelMapper.map(dto, existente);
        estadisticaFechaRepository.save(existente);
    }

    public void actualizarEstadistica(EstadisticaInputFrontDTO dto) {
        revisarIntegridadDeInputDTO(dto);
        switch (dto.getTipo()) {
            case EstadisticaNumerica -> actualizarNumerica(dto);
            case EstadisticaString -> actualizarString(dto);
            case EstadisticaFecha -> actualizarFecha(dto);
            default -> throw new IllegalArgumentException("Tipo de estadistica no reconocido");
        }
    }


    public void deleteEstadistica(Long id, String tipo) {

        switch (tipo) {
            case "numerica" -> estadisticaNumericaRepository.deleteById(id);
            case "string" -> estadisticaStringRepository.deleteById(id);
            case "fecha" -> estadisticaFechaRepository.deleteById(id);
            default -> throw new IllegalArgumentException("Tipo de estadistica no reconocido");
        }
    }

    private void revisarIntegridadDeInputDTO(EstadisticaInputFrontDTO dto){
        if (dto.getId() == null) {
            throw new IllegalArgumentException("Id de la estadistica no puede ser nulo");
        }
        if (dto.getTipo() == null) {
            throw new IllegalArgumentException("Tipo de la estadistica no puede ser nulo");
        }
        if (dto.getTitulo() == null) {
            throw new IllegalArgumentException("Titulo de la estadistica no puede ser nulo");
        }
        if (dto.getDescripcion() == null) {
            throw new IllegalArgumentException("Descripcion de la estadistica no puede ser nulo");
        }
        if (dto.getTimestamp() == null) {
            throw new IllegalArgumentException("Timestamp de la estadistica no puede ser nulo");
        }
        if (dto.getValor() == null) {
            throw new IllegalArgumentException("Valor de la estadistica no puede ser nulo");
        }
    }


    public void guardarEstadisticas(List<EstadisticaInputDTO> estadisticas) {
        estadisticas.forEach(this::guardarEstadisticaInput);
    }

    private void guardarEstadisticaInput(EstadisticaInputDTO estadisticaInputDTO) {
        switch (estadisticaInputDTO.getTipo()) {
            case EstadisticaNumerica -> {
                EstadisticaNumerica estadisticaNumerica = modelMapper.map(estadisticaInputDTO, EstadisticaNumerica.class);
                estadisticaNumericaRepository.save(estadisticaNumerica);
            }
            case EstadisticaString -> {
                EstadisticaString estadisticaString = modelMapper.map(estadisticaInputDTO, EstadisticaString.class);
                estadisticaStringRepository.save(estadisticaString);
            }
            case EstadisticaFecha -> {
                EstadisticaFecha estadisticaFecha = modelMapper.map(estadisticaInputDTO, EstadisticaFecha.class);
                estadisticaFechaRepository.save(estadisticaFecha);
            }
            default -> throw new IllegalArgumentException("Tipo de estadística no reconocido: " + estadisticaInputDTO.getTipo());
        }
    }


    @Scheduled(cron = "0 0 0 1 * *")
    public void exportarEstadisticasMensuales() {
        ZonedDateTime ahora = ZonedDateTime.now();
        ZonedDateTime inicioMesAnterior = ZonedDateTime.from(ahora.minusMonths(1).withDayOfMonth(1).toLocalDate().atStartOfDay());
        ZonedDateTime finMesAnterior = ZonedDateTime.from(ahora.withDayOfMonth(1).toLocalDate().atStartOfDay());

        List<Estadistica> estadisticasMes = estadisticaRepository.findByTimestampBetween(inicioMesAnterior, finMesAnterior);

        List<EstadisticaCsvDTO> csvData = estadisticasMes.stream()
                .map(e -> new EstadisticaCsvDTO(
                        e.getNombre(),
                        e.getCantidad(),
                        e.getTimestamp().toLocalDateTime()
                ))
                .toList();

        String fileName = String.format("estadisticas-%d-%02d.csv",
                inicioMesAnterior.getYear(),
                inicioMesAnterior.getMonthValue()
        );

        CsvExporter.exportCsv(fileName, csvData);
        System.out.println("CSV mensual generado: " + fileName);
    }

}
