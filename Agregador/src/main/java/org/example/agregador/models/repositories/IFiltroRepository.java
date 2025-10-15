package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.filtro.Filtro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IFiltroRepository extends JpaRepository<Filtro, UUID> {
}
