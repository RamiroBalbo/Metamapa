package org.example.agregador.services;

import org.example.agregador.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.agregador.models.entities.ubicacion.Ubicacion;

import java.util.List;
import java.util.UUID;

public interface IUbicacionService {

    Ubicacion create(UbicacionInputDTO dto);

    void crearUbicacionFija(UbicacionInputDTO dto);

    Ubicacion update(UUID id, UbicacionInputDTO dto);

    List<String> getProvincias();

    List<String> getMunicipiosByProvincia(String nombreProvincia);

    List<String> getCiudadesByMunicipio(String nombreMunicipio);
}
