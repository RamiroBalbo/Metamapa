package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface IColeccionesRepository extends JpaRepository<Coleccion, UUID>, JpaSpecificationExecutor<Coleccion> {
    Page<Coleccion> findAll(Pageable pageable);

    @Query(
            value = "SELECT c.titulo, (" +
                    "    SELECT p.nombre " +
                    "    FROM hechos h " +
                    "    JOIN coleccion_hechos ch ON h.id = ch.hecho_id " +
                    "    JOIN ubicaciones u ON u.id = h.ubicacion_id " +
                    "    JOIN provincia p ON p.codprovincia = u.provincia_id " +
                    "    WHERE ch.coleccion_id = c.id " +
                    "    GROUP BY p.nombre " +
                    "    ORDER BY COUNT(*) DESC " +
                    "    LIMIT 1" +
                    ") " +
                    "FROM colecciones c",
            nativeQuery = true
    )
    List<Object[]> contarHechosPorProvincia();

    @Query(value = "SELECT c.* FROM colecciones c " +
            "WHERE EXISTS (SELECT 1 FROM coleccion_hechos ch WHERE ch.coleccion_id = c.id) " +
            "ORDER BY c.id ASC LIMIT 2",
            nativeQuery = true)
    List<Coleccion> findTop2ByOrderByIdAsc();

    boolean existsByTitulo(String titulo);
}
