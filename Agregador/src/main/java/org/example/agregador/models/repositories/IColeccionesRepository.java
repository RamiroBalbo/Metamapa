package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface IColeccionesRepository extends JpaRepository<Coleccion, UUID> {
    List<Coleccion> findAll();

    @Procedure("mayor_provincia_por_coleccion")
    List<Object[]> contarHechosPorProvincia();

    List<Coleccion> findTop2ByOrderByIdAsc();
}
