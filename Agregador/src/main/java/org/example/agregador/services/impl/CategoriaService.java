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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.client.RestTemplate;

@Import(ModelMapperConfig.class)

@Service
public class CategoriaService implements ICategoriaService {



    @Autowired
    private ICategoriaRepository categoriaRepository;

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private ModelMapper modelMapper;

    public List<CategoriaOutputDTO> findAll() {
        List<Categoria> iterable = categoriaRepository.findAll();

        List<CategoriaOutputDTO> aDevolver = new ArrayList<>();

        iterable.forEach(cat -> aDevolver.add(modelMapper.map(cat, CategoriaOutputDTO.class)));

        return aDevolver;
    }

    public void delete(UUID id) {
        categoriaRepository.deleteById(id);
    }


    public CategoriaOutputDTO findById(UUID id) {
        return categoriaRepository.findById(id)
                .map(categoria -> modelMapper.map(categoria, CategoriaOutputDTO.class))
                .orElseThrow(() -> new IllegalArgumentException("No existe una categoría con id " + id));
    }

    public Categoria create(String nombre) {
        if (StringUtils.isBlank(nombre)) {
            throw new ValidationException("No se puede crear una categoria a partir de un nombre vacio");
        }


        Categoria categoria = categoriaRepository.findByNombre(nombre);
        if (categoria != null) {
            return categoria;
        }

        // Crea el DTO (usa el que definiste: @Data, @Getter, etc.)
        CategoriaDTO categoriaDTO = new CategoriaDTO();
        categoriaDTO.setNombre(nombre); // Por ejemplo, "prueba"

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Spring serializará automáticamente el DTO a: {"nombre": "prueba"}
        HttpEntity<CategoriaDTO> request = new HttpEntity<>(categoriaDTO, headers);

        RestTemplate restTemplate = new RestTemplate();
        restTemplate.exchange(
                "http://localhost:8083/categorias",
                HttpMethod.POST,
                request,
                String.class
        );


        return categoriaRepository.save(new Categoria(nombre));
    }

    @Transactional
    public void replaceCategoria(CategoriaInputDTO vieja, CategoriaInputDTO nueva) {
        if (StringUtils.isBlank(vieja.getNombre()) || StringUtils.isBlank(nueva.getNombre())) {
            throw new IllegalArgumentException("Los nombres no pueden ser vacíos.");
        }

        Categoria oldCategoria = categoriaRepository.findById(vieja.getId())
                .orElseThrow(() -> new IllegalArgumentException("La categoría con nombre '" + vieja.getNombre() + "' no existe."));
        Categoria newCategoria = categoriaRepository.findById(nueva.getId())
                .orElseThrow(() -> new IllegalArgumentException("La categoría con nombre '" + nueva.getNombre() + "' no existe."));



        List<Hecho> hechos = hechoRepository.findByCategoria(oldCategoria);
        for (Hecho hecho : hechos) {
            hecho.setCategoria(newCategoria);
            hechoRepository.save(hecho);    //TODO: hacer esto con la query de CATREPO
        }
        categoriaRepository.delete(oldCategoria);
    }


}
