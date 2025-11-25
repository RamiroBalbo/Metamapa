package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.config.converters.HechoMapaProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, UUID> {
    List<Hecho> findByCategoria(Categoria oldCategoria);

    @Query(value = "SELECT c.nombre, COUNT(*) " +
                    "FROM categoria c " +
                    "JOIN hechos h ON c.id = h.categoria_id " +
                    "GROUP BY c.nombre " +
                    "ORDER BY COUNT(*) DESC " + // Corregido: Ordena de mayor a menor
                    "LIMIT 1",
            nativeQuery = true)
    List<Object[]> categoriaConMasHechos();

    @Query(
            value = "SELECT p.nombre, (" +
                    "    SELECT c.nombre " +
                    "    FROM categoria c " +
                    "    JOIN hechos h ON c.id = h.categoria_id " +
                    "    JOIN ubicaciones u ON h.ubicacion_id = u.id " +
                    "    WHERE u.provincia_id = p.codprovincia " +
                    "    GROUP BY c.nombre " +
                    "    ORDER BY COUNT(*) DESC " +
                    "    LIMIT 1" +
                    ") " +
                    "FROM provincia p",
            nativeQuery = true
    )
    List<Object[]> provinciaConMasHechosDeCategoria();

    @Query(
            value = "SELECT c.nombre, (" +
                    "    SELECT HOUR(h.`fecha acontecimiento`) " +
                    "    FROM hechos h " +
                    "    WHERE h.categoria_id = c.id " +
                    "    GROUP BY HOUR(h.`fecha acontecimiento`) " +
                    "    ORDER BY COUNT(*) DESC " +
                    "    LIMIT 1" +
                    ") " +
                    "FROM categoria c",
            nativeQuery = true
    )
    List<Object[]> horaConMasHechosDeCategoria();

    @Query(value=" SELECT h.hechoDenunciado, COUNT(h) FROM org.example.agregador.models.entities.Hecho h GROUP BY h.hechoDenunciado")
    List<Object[]> hechosDenunciados();

    @Query(
            value = "SELECT * FROM hechos h " +
                "WHERE MATCH (h.titulo, h.categoria ,h.ubicacion, h.fechaDelAcontecimiento" +
                "AGAINST (:texto WITH QUERY EXPANSION)",
            nativeQuery = true
    )
    List<Hecho> buscarPorTexto(@Param("texto") String texto);

    boolean existsByTitulo(String titulo);

    @Query(
            value = "SELECT h.titulo AS titulo, h.id AS id, u.latitud AS latitud, u.longitud AS longitud " +
                    "FROM hechos h " +
                    "JOIN ubicaciones u ON h.ubicacion_id = u.id",
                    countQuery = "SELECT COUNT(*) FROM hechos h JOIN ubicaciones u ON h.ubicacion_id = u.id",
                    nativeQuery = true
    )
    Page<HechoMapaProjection> getHechosMapa(Pageable pageable);

    @Query(
            value = "SELECT h.titulo FROM hechos h WHERE h.titulo IN :titulos",
            nativeQuery = true
    )
    Set<String> findTitulosExistentes(@Param("titulos") List<String> titulos);


    @Query(value = "SELECT h.* FROM hechos h " +
            "JOIN coleccion_hechos ch ON h.id = ch.hecho_id " +
            "WHERE ch.coleccion_id = :coleccionId AND EXISTS (SELECT 1 FROM coleccion_hechos ch WHERE ch.coleccion_id = :coleccionId)" +
            "ORDER BY h.id DESC " +
            "LIMIT 50",
            nativeQuery = true)
    List<Hecho> findTop50HechosByColeccionId(@Param("coleccionId") UUID coleccionId);

    Page<Hecho> findHechosByContribuyenteId(UUID contribuyenteId, Pageable pageable);

    @Query(
            value = "SELECT h.* FROM hechos h JOIN ubicaciones u ON h.ubicacion_id = u.id " +
                    "WHERE u.provincia_id IS NULL AND u.municipio_id IS NULL " +
                    "AND u.latitud IS NOT NULL AND u.longitud IS NOT NULL",

            countQuery = "SELECT count(*) FROM hechos h JOIN ubicaciones u ON h.ubicacion_id = u.id " +
                    "WHERE u.provincia_id IS NULL AND u.municipio_id IS NULL " +
                    "AND u.latitud IS NOT NULL AND u.longitud IS NOT NULL",

            nativeQuery = true
    )
    Page<Hecho> findHechosSinProvinciaYMunicipio(Pageable pageable);

    @Query(
            value = "SELECT h.* FROM hechos h " +
                    "JOIN coleccion_hechos ch ON h.id = ch.hecho_id " +
                    "WHERE ch.coleccion_id = :coleccionId " +
                    "ORDER BY h.id DESC",
            countQuery = "SELECT count(*) FROM hechos h " +
                    "JOIN coleccion_hechos ch ON h.id = ch.hecho_id " +
                    "WHERE ch.coleccion_id = :coleccionId",
            nativeQuery = true
    )
    Page<Hecho> findByColeccionId(UUID coleccionId, Pageable pageable);

    List<Hecho> findByTitulo(String titulo);
}

