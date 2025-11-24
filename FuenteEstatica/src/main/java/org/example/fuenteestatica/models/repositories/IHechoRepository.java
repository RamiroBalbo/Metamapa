package org.example.fuenteestatica.models.repositories;

import org.example.fuenteestatica.models.entities.Hecho;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IHechoRepository extends CrudRepository<Hecho, UUID> {

    List<Hecho> findHechosByConsultadoFalse();
}
