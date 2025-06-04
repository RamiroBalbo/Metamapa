package org.example.fuenteproxy.models.repositories;

import org.example.fuenteproxy.models.entities.Hecho;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IHechoRepository extends CrudRepository<Hecho, Long>{
}
