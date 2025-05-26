package org.example.agregador.models.repositories.impl;

import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IHechoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class HechoRepository implements IHechoRepository {
    private List<Hecho> hechos;

    public HechoRepository() {
        this.hechos = new ArrayList<>();
    }


    public Hecho findById(UUID id) {
        return this.hechos.stream().filter(hecho -> hecho.getId().equals(id)).findFirst().orElse(null);
    };

    public List<Hecho> findAll() {
        return new ArrayList<>(hechos);
    }


    public void save(Hecho hecho) {
        this.hechos.add(hecho); //TODO: Las UUID de los hechos ya vendrian seteadas o se setean aca?
    };

    public void saveAll(List<Hecho> hechos) {
        this.hechos.addAll(hechos);
    }

    public void changeEstadoDenuncia(UUID hechoId, Boolean estado){
        findById(hechoId).setHechoDenunciado(estado);
    }
}