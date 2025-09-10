package com.example.estadistica.models.repositories;

import com.example.estadistica.models.entities.EstadisticaString;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IEstadisticaStringRepository extends JpaRepository<EstadisticaString, Long> {
}
