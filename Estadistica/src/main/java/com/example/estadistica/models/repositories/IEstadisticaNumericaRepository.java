package com.example.estadistica.models.repositories;

import com.example.estadistica.models.entities.EstadisticaNumerica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IEstadisticaNumericaRepository extends JpaRepository<EstadisticaNumerica, Long> {
}
