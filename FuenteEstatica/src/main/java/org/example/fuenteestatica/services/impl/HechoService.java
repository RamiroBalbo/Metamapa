package org.example.fuenteestatica.services.impl;

import org.example.fuenteestatica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuenteestatica.services.IHechoService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HechoService implements IHechoService {

    @Override
    public void reloadData() {

    }

    @Override
    public List<HechoOutputDTO> findAll() {

        return null;
    }

}
