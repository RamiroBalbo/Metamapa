package org.example.agregador.services.impl;

import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.ICategoriaRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.ICategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class CategoriaService implements ICategoriaService {

    @Autowired
    private ICategoriaRepository categoriaRepository;

    @Autowired
    private IHechoRepository hechoRepository;


    public List<String> findAll() {
        return categoriaRepository.findAll().stream().map(Categoria::getNombre).toList();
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
    public void replaceCategoria(String nombreViejo, String nombreNuevo) {
        if (Objects.equals(nombreViejo, nombreNuevo)) {
            throw new IllegalArgumentException("No se puede cambiar una categoría a la misma que tiene.");
        }
        if (Objects.equals(nombreViejo, "") || Objects.equals(nombreNuevo, "")) {
            throw new IllegalArgumentException("Los nombres no pueden ser vacíos.");
        }

        Categoria oldCategoria = categoriaRepository.findByNombre(nombreViejo);
        Categoria newCategoria = categoriaRepository.findByNombre(nombreNuevo);

        if (oldCategoria == null) {
            throw new IllegalArgumentException("La categoría con nombre '" + nombreViejo + "' no existe.");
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
