package com.example.estadistica.models.repositories;

import com.example.estadistica.models.entities.EstadisticaFecha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IEstadisticaFechaRepository extends JpaRepository<EstadisticaFecha, Long> {
}
