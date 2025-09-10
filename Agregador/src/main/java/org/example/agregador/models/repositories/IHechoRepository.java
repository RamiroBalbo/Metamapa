package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, UUID> {
    List<Hecho> findByCategoria(Categoria oldCategoria);

    @Query(
            value = "SELECT * FROM hechos h " +
                "WHERE MATCH (h.titulo, h.categoria ,h.ubicacion, h.fechaDelAcontecimiento" +
                "AGAINST (:texto WITH QUERY EXPANSION)",
            nativeQuery = true
    )
    List<Hecho> buscarPorTexto(@Param("texto") String texto);
}
