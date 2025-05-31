package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Hecho;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IHechoRepository extends CrudRepository<Hecho, UUID> {
    Hecho findHechoByTitulo(String titulo);
}
