package org.example.fuenteestatica.services;

import org.example.fuenteestatica.models.dtos.output.HechoOutput;
import org.example.fuenteestatica.models.entities.Hecho;

import java.util.List;

public interface IFuenteEstaticaService {
    public List<HechoOutput> findAll();
}
