package org.example.fuenteproxy.mockMetaMapa;

import jakarta.websocket.server.PathParam;
import org.example.fuenteproxy.models.dtos.metaMapa.ColeccionDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/metamapa")
public class mockMMController {
    @GetMapping("/hechos")
    public List<HechoDTO> getHechos(@RequestParam(required = false) Integer limit,
                                    @RequestParam(required=false) Integer skip,
                                    @RequestParam(required = false) String select){
        return List.of();
    }

    @GetMapping("/collecciones")
    public List<ColeccionDTO> colecciones(){
        return List.of();
    }

    @GetMapping("/colecciones/{identificador}/hechos")
    public List<HechoDTO> getHechosPorColeccion(@PathVariable Long id){
        return List.of();
    }
}
