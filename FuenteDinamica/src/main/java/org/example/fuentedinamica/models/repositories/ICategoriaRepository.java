package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ICategoriaRepository extends JpaRepository<Categoria, UUID> {

    Categoria findByTitulo(String titulo);
}
