package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.desastres.DesastresDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoInputDTO;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;

public interface ITransformadorService {
    public HechoOutputDTO transformarHechoInput(HechoInputDTO hechodto);
    public HechoOutputDTO transformarDesastreDTO(DesastresDTO desastre);
}
