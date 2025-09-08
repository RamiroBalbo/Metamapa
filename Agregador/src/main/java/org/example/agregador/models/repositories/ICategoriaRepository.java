package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ICategoriaRepository extends JpaRepository<Categoria, UUID> {
    Categoria findByNombre(String nombre);

    //@Modifying
    //@Query("UPDATE Hecho h SET h.categoria = :categoriaNueva WHERE h.categoria = :categoriaVieja")
    //void updateCategoriaForHechos(@Param("categoriaVieja") Categoria categoriaVieja,
    //                             @Param("categoriaNueva") Categoria categoriaNueva);
    //TODO: Hacer funcionar esta query para categoria service
}
