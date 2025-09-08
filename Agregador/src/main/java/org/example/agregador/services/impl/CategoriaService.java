package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.CategoriaInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CategoriaOutputDTO;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.ICategoriaRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.ICategoriaService;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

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


    public String findById(UUID id) {
        return categoriaRepository.findById(id).map(Categoria::getNombre)
                .orElseThrow(() -> new IllegalArgumentException("No existe una categoría con id " + id));
    }


    public Categoria create(String nombre) {
        if (categoriaRepository.findByNombre(nombre) != null) {
            throw new IllegalArgumentException("Ya existe una categoría con nombre '" + nombre + "'.");
        }

        Categoria categoria = new Categoria(nombre);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void replaceCategoria(CategoriaInputDTO vieja, CategoriaInputDTO nueva) {
        if (Objects.equals(vieja.getNombre(), "") || Objects.equals(nueva.getNombre() , "")) {
            throw new IllegalArgumentException("Los nombres no pueden ser vacíos.");
        }

        Optional<Categoria> oldCategoria = categoriaRepository.findById(vieja.getId());
        Optional<Categoria> newCategoria = categoriaRepository.findById(nueva.getId());

        if (oldCategoria == null) {
            throw new IllegalArgumentException("La categoría con nombre '" + vieja + "' no existe.");
        }
        if (newCategoria == null) {
            throw new IllegalArgumentException("La categoría con nombre '" + nombreNuevo + "' no existe.");
        }


        List<Hecho> hechos = hechoRepository.findByCategoria(oldCategoria);
        for (Hecho hecho : hechos) {
            hecho.setCategoria(newCategoria);
            hechoRepository.save(hecho);
        }
        categoriaRepository.delete(oldCategoria);
    }


}
