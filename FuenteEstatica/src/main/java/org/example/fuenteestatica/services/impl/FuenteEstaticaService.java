package org.example.fuenteestatica.services.impl;

import org.example.fuenteestatica.models.dtos.inputDTOs.FuenteInputDTO;
import org.example.fuenteestatica.models.entities.FuenteEstatica;
import org.example.fuenteestatica.models.entities.Hecho;
import org.example.fuenteestatica.models.entities.enums.FormatoArchivo;
import org.example.fuenteestatica.models.repositories.IFuenteRepository;
import org.example.fuenteestatica.models.repositories.IHechoRepository;
import org.example.fuenteestatica.services.IFuenteEstaticaService;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Import(ModelMapperConfig.class)
@Service
public class FuenteEstaticaService implements IFuenteEstaticaService {
    @Autowired
    private ModelMapper mapperDTO;
    @Autowired
    private IFuenteRepository fuenteRepository;
    @Autowired
    private IHechoRepository hechoRepository;

    @Override
    public void create(FuenteInputDTO inputDTO) {
        File archivo = inputDTO.getArchivo();
        FormatoArchivo formato = inputDTO.getFormato();
        String path = archivo.getPath();
        try{
            FuenteEstatica fuente = new FuenteEstatica(
                    path,
                    inputDTO.getAdministrador(),
                    formato);

            List<Hecho> hechos = fuente.importHechosFromFile(); //Aca de carga el contenido en resources
            fuenteRepository.save(fuente);
            hechoRepository.saveAll(hechos);
        } catch (IOException e) {
            throw new RuntimeException("Error al importar hechos del archivo", e);
        }catch (IllegalArgumentException e){
            throw new RuntimeException("Formato de archivo invalido", e);
        } // ver si puedo juntar los catch
    }
}
