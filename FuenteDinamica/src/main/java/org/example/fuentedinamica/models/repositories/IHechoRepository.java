package org.example.fuentedinamica.models.repositories;

import jakarta.validation.constraints.NotBlank;
import org.example.fuentedinamica.models.entities.Hecho;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, UUID> {
    boolean existsByTitulo(@NotBlank String titulo);

    List<Hecho> findHechosByConsultadoFalse();

    List<Hecho> findHechosByContribuyenteId(UUID contribuyenteId);

    Page<Hecho> findHechosByContribuyenteIdPag(UUID contribuyenteId, Pageable pageable);
}
