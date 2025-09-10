package com.example.estadistica.services.imp;

import com.example.estadistica.models.repositories.IEstadisticaFechaRepository;
import com.example.estadistica.models.repositories.IEstadisticaNumericaRepository;
import com.example.estadistica.models.repositories.IEstadisticaStringRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstadisticaService {
    @Autowired
    private IEstadisticaFechaRepository estadisticaFechaRepository;

    @Autowired
    private IEstadisticaNumericaRepository estadisticaNumericaRepository;

    @Autowired
    private IEstadisticaStringRepository estadisticaStringRepository;

    public
}
