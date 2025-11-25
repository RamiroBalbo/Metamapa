package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.CategoriaDTO;
import org.example.agregador.models.dtos.inputDTOs.CategoriaInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CategoriaOutputDTO;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.ICategoriaRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.ICategoriaService;
import org.example.utils.ErrorHandler.gloabalExceptions.ValidationException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

@Import(ModelMapperConfig.class)
@Service
public class CategoriaService implements ICategoriaService {

    private static final Logger logger = LoggerFactory.getLogger(CategoriaService.class);

    @Autowired
    private ICategoriaRepository categoriaRepository;

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Value("${dinamica.url}") String dinamicaUrl;

    public List<CategoriaOutputDTO> findAll() {
        logger.info("Solicitando listado de todas las categorías.");
        long startTime = System.currentTimeMillis();

        List<Categoria> iterable = categoriaRepository.findAll();
        List<CategoriaOutputDTO> aDevolver = new ArrayList<>();
        iterable.forEach(cat -> aDevolver.add(modelMapper.map(cat, CategoriaOutputDTO.class)));

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Se han recuperado {} categorías. Tiempo: {} ms", aDevolver.size(), endTime);

        return aDevolver;
    }

    public void delete(UUID id) {
        logger.info("Solicitud de eliminación de categoría ID: {}", id);
        long startTime = System.currentTimeMillis();

        try {
            categoriaRepository.deleteById(id);
            long endTime = System.currentTimeMillis() - startTime;
            logger.info("Categoría eliminada correctamente. Tiempo: {} ms", endTime);
        } catch (Exception e) {
            logger.error("Error al eliminar la categoría ID: {}", id, e);
            throw e;
        }
    }

    public CategoriaOutputDTO findById(UUID id) {
        logger.debug("Buscando categoría por ID: {}", id);
        return categoriaRepository.findById(id)
                .map(categoria -> modelMapper.map(categoria, CategoriaOutputDTO.class))
                .orElseThrow(() -> {
                    logger.error("Categoría no encontrada con ID: {}", id);
                    return new IllegalArgumentException("No existe una categoría con id " + id);
                });
    }

    public Categoria create(String nombre) {
        logger.info("Intentando crear nueva categoría: '{}'", nombre);
        long startTime = System.currentTimeMillis();

        if (StringUtils.isBlank(nombre)) {
            logger.warn("Intento de creación de categoría con nombre vacío.");
            throw new ValidationException("No se puede crear una categoria a partir de un nombre vacio");
        }

        Categoria categoria = categoriaRepository.findByNombre(nombre);
        if (categoria != null) {
            logger.info("La categoría '{}' ya existe. Retornando existente.", nombre);
            return categoria;
        }

        try {
            CategoriaDTO categoriaDTO = new CategoriaDTO();
            categoriaDTO.setNombre(nombre);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<CategoriaDTO> request = new HttpEntity<>(categoriaDTO, headers);

            RestTemplate restTemplate = new RestTemplate();
            logger.debug("Sincronizando nueva categoría con módulo dinámico en: {}", dinamicaUrl);

            restTemplate.exchange(
                    dinamicaUrl + "/categorias",
                    HttpMethod.POST,
                    request,
                    String.class
            );

            Categoria nuevaCategoria = categoriaRepository.save(new Categoria(nombre));

            long endTime = System.currentTimeMillis() - startTime;
            logger.info("Categoría '{}' creada y sincronizada exitosamente. Tiempo: {} ms", nombre, endTime);

            return nuevaCategoria;

        } catch (Exception e) {
            logger.error("Error al crear o sincronizar la categoría '{}': {}", nombre, e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public void replaceCategoria(CategoriaInputDTO vieja, CategoriaInputDTO nueva) {
        logger.info("Iniciando reemplazo de categoría. Vieja: '{}' -> Nueva: '{}'", vieja.getNombre(), nueva.getNombre());
        long startTime = System.currentTimeMillis();

        if (StringUtils.isBlank(vieja.getNombre()) || StringUtils.isBlank(nueva.getNombre())) {
            logger.error("Error de validación: nombres de categorías vacíos.");
            throw new IllegalArgumentException("Los nombres no pueden ser vacíos.");
        }

        Categoria oldCategoria = categoriaRepository.findById(vieja.getId())
                .orElseThrow(() -> {
                    logger.error("Categoría origen no encontrada: {}", vieja.getNombre());
                    return new IllegalArgumentException("La categoría con nombre '" + vieja.getNombre() + "' no existe.");
                });

        Categoria newCategoria = categoriaRepository.findById(nueva.getId())
                .orElseThrow(() -> {
                    logger.error("Categoría destino no encontrada: {}", nueva.getNombre());
                    return new IllegalArgumentException("La categoría con nombre '" + nueva.getNombre() + "' no existe.");
                });

        List<Hecho> hechos = hechoRepository.findByCategoria(oldCategoria);
        logger.debug("Se encontraron {} hechos asociados a la categoría vieja.", hechos.size());

        for (Hecho hecho : hechos) {
            hecho.setCategoria(newCategoria);
            hechoRepository.save(hecho);
        }

        categoriaRepository.delete(oldCategoria);

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Reemplazo completado. {} hechos actualizados y categoría vieja eliminada. Tiempo: {} ms", hechos.size(), endTime);
    }
}