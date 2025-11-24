package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface IColeccionesRepository extends JpaRepository<Coleccion, UUID> {
    List<Coleccion> findAll();

    @Query(value = "SELECT c.titulo, u.provincia, COUNT(h) " +
            "FROM Coleccion c " +
            "JOIN c.hechos h " +
            "Join h.ubicacion u " +
            "GROUP BY c.titulo, u.provincia")
    List<Object[]> contarHechosPorProvincia();
}
