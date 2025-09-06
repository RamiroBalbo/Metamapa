package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Multimedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IMultimediaRepository extends JpaRepository<Multimedia, UUID> {
}
