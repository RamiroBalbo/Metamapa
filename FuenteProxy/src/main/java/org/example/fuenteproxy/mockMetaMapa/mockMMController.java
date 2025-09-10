package org.example.fuenteproxy.mockMetaMapa;

import org.example.fuenteproxy.models.dtos.metaMapa.ColeccionDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoInputDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/metamapa")
public class mockMMController {
    @GetMapping("/hechos")
    public List<HechoInputDTO> getHechos(@RequestParam(required = false) String categoria,
                                         @RequestParam(required = false)
                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_reporte_desde,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_reporte_hasta,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_acontecimiento_desde,
                                         @RequestParam(required = false)
                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_acontecimiento_hasta){
        return List.of((new HechoInputDTO("Titulo","Desc","Categoria",-52.3333,-86.8888,ZonedDateTime.
                of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC")))));
    }

    @GetMapping("/colecciones")
    public List<ColeccionDTO> colecciones(){
        return List.of();
    }

    @GetMapping("/colecciones/{identificador}/hechos")
    public List<HechoInputDTO> getHechosPorColeccion(@PathVariable Long id){
        return List.of();
    }
}
