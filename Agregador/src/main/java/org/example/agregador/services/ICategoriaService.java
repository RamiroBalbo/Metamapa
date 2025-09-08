package org.example.agregador.services;

import org.example.agregador.models.dtos.inputDTOs.CategoriaInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CategoriaOutputDTO;
import org.example.agregador.models.entities.Categoria;

import java.util.List;

public interface ICategoriaService {
    Categoria create(String nombre);
    List<CategoriaOutputDTO> findAll();
    CategoriaOutputDTO findById(CategoriaInputDTO categoriaInputDTO);
    void replaceCategoria(CategoriaInputDTO vieja, CategoriaInputDTO nueva);
}
