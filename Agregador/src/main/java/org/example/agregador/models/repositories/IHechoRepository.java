package org.example.agregador.models.repositories;

import org.example.agregador.models.dtos.outputDTOs.HechoMapaDTO;
import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, UUID> {
    List<Hecho> findByCategoria(Categoria oldCategoria);

    @Query(value="SELECT h.categoria.nombre, COUNT(h) FROM org.example.agregador.models.entities.Hecho h GROUP BY h.categoria.nombre")
    List<Object[]> categoriaConMasHechos();


    @Query(value="SELECT u.provincia, COUNT(h) FROM org.example.agregador.models.entities.Hecho h " + //revisar
            "JOIN h.ubicacion u WHERE h.categoria.nombre =:categoria GROUP BY u.provincia")
    List<Object[]> provinciaConMasHechosDeCategoria(@Param("categoria") String categoria);

    @Query(value="SELECT EXTRACT(HOUR FROM h.fechaDelAcontecimiento) as hora, COUNT(*) FROM Hecho h JOIN categoria c " +
            "ON h.categoria_id=c.id WHERE c.nombre =:categoria GROUP BY hora",nativeQuery = true)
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

    //List<HechoMapaDTO> getHechosMapa(){
    //}
}
