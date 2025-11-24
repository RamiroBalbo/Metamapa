package org.example.agregador.services;

import org.example.agregador.models.dtos.inputDTOs.CategoriaInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CategoriaOutputDTO;
import org.example.agregador.models.entities.Categoria;

import java.util.List;
import java.util.UUID;

public interface ICategoriaService {
    CategoriaOutputDTO create(String nombre);
    List<CategoriaOutputDTO> findAll();
    CategoriaOutputDTO findById(UUID id);
    void replaceCategoria(CategoriaInputDTO vieja, CategoriaInputDTO nueva);
}
