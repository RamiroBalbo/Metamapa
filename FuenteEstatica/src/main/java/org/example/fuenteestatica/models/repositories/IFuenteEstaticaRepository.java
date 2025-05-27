package org.example.fuenteestatica.models.repositories;

import org.example.fuenteestatica.models.entities.Hecho;

import java.util.List;

public interface IFuenteEstaticaRepository {
    public List<Hecho> obtenerHechos();
}
