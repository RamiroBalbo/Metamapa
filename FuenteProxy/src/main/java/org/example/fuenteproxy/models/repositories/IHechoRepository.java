package org.example.fuenteproxy.models.repositories;

import org.example.fuenteproxy.models.entities.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, UUID> {
    List<Hecho> findHechosByConsultadoFalse();

    @Query("select h.titulo from Hecho h")
    List<String> findAllTitulos();
}
