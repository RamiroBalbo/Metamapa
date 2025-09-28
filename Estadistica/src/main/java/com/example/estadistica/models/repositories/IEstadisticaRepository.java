package com.example.estadistica.models.repositories;
import com.example.estadistica.models.entities.Estadistica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.ZonedDateTime;
import java.util.List;

public interface IEstadisticaRepository extends JpaRepository<Estadistica, Long> {
    List<Estadistica> findByTimestampBetween(ZonedDateTime inicioMesAnterior, ZonedDateTime finMesAnterior);
}

