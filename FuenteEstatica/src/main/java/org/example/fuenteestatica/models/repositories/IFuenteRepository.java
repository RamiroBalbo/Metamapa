package org.example.fuenteestatica.models.repositories;

import org.example.fuenteestatica.models.entities.FuenteEstatica;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IFuenteRepository extends CrudRepository<FuenteEstatica, UUID> {
}
