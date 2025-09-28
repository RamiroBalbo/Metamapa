package com.example.multimediaproxy.models.repositories;

import com.example.multimediaproxy.models.domain.Multimedia;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IMultimediaRepository extends JpaRepository<Multimedia, UUID> {

    Multimedia findByMultimediaPath(String multimediaPath);
}
