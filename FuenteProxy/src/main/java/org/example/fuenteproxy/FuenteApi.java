package org.example.fuenteproxy;

import domain.datos.Hecho;
import org.example.fuenteproxy.models.ApiDesastreDTO;
import org.example.fuenteproxy.services.ApiService;
import java.util.List;
import java.util.stream.Collectors;

public class FuenteApi implements FuenteProxy{
    private final ApiService apiService;

    public FuenteApi(ApiService apiService){
        this.apiService = apiService;
    }

    @Override
    public List<Hecho> obtenerHechos(){
        List<ApiDesastreDTO> desastres = apiService.getAllDesastres().block(); //revisar, me devuelve la lista real y no un mono, es bloqueante ojo

        assert desastres != null;
        List<Hecho> hechosApi = desastres.stream().
                map(desastre -> new Hecho(desastre.getTitulo(),
                desastre.getDescripcion(),desastre.getCategoria(),desastre.getLatitud(),
                        desastre.getLongitud(),desastre.getFecha_hecho())).collect(Collectors.toList()); //Ver si lo puedo mejorar...

        return hechosApi;
    }

}
