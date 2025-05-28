package org.example.fuenteproxy.services.impl;

import org.example.fuenteproxy.models.dtos.desastres.DesastresDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoInputDTO;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.ITransformadorService;
import org.springframework.stereotype.Service;

@Service
public class TransformadorService implements ITransformadorService {

    @Override
    public HechoOutputDTO transformarHechoInput(HechoInputDTO hechodto){ //Para Metamapa
        return new HechoOutputDTO(hechodto.getTitulo(),hechodto.getDescripcion(),
                hechodto.getCategoria(),hechodto.getLat(),hechodto.getLon(),hechodto.getFecha() );
    }

    @Override
    public HechoOutputDTO transformarDesastreDTO(DesastresDTO desastre){ //Para Desastres
        return new HechoOutputDTO(desastre.getTitulo(),
                desastre.getDescripcion(),
                desastre.getCategoria(),
                desastre.getLatitud(),desastre.getLongitud(),desastre.getFecha_hecho());
    }

}
