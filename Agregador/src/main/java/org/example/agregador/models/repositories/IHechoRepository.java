package org.example.agregador.models.repositories;

import org.example.agregador.models.dtos.outputDTOs.HechoMapaDTO;
import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, UUID> {
    List<Hecho> findByCategoria(Categoria oldCategoria);

    @Procedure("categoria_con_mas_hechos")
    List<Object[]> categoriaConMasHechos();


    @Procedure("mayor_categoria_por_provincia")
    List<Object[]> provinciaConMasHechosDeCategoria(@Param("categoria") String categoria);

    @Procedure("hora_con_mayor_cantidad_de_hechos_segun_categoria")
    List<Object[]> horaConMasHechosDeCategoria(@Param("categoria") String categoria);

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

    @Procedure("hechos_para_mapa")
    List<Object[]> getHechosMapa();
}
