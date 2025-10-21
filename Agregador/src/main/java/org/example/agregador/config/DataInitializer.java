package org.example.agregador.config; // O el paquete que prefieras

import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioFechaDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioStringDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioUbicacionDTO;
import org.example.agregador.models.entities.filtro.FactoryFiltro;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.models.entities.filtro.TipoFiltro;
import org.example.agregador.services.IColeccionService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.ZonedDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final IColeccionService coleccionService;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("---[Inicializador de Datos DEV]: Creando colecciones de prueba...---");

        FactoryFiltro factoryFiltro = new FactoryFiltro();

        // --- 1. Colección de Incendios ---
        try {
            ColeccionInputDTO col1 = new ColeccionInputDTO();
            col1.setTituloColeccion("Incendios Forestales");
            col1.setDescripcionColeccion("Colección que agrupa todos los incendios.");
            col1.setAlgoritmoDeConsenso("absoluta");

            ColeccionOutputDTO savedCol1 = coleccionService.create(col1);
            UUID id1 = savedCol1.getIdColeccion();

            CriterioStringDTO critCat = new CriterioStringDTO("Incendio");
            Filtro filtroCat = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, critCat);
            coleccionService.addFiltroAndReload(id1, filtroCat);

            System.out.println("Colección 'Incendios Forestales' creada.");

        } catch (Exception e) {
            System.err.println("Error al crear colección 1: " + e.getMessage());
        }


        // --- 2. Colección de Inundaciones en Buenos Aires ---
        try {
            ColeccionInputDTO col2 = new ColeccionInputDTO();
            col2.setTituloColeccion("Inundaciones en BsAs");
            col2.setDescripcionColeccion("Hechos de inundaciones solo en Buenos Aires.");
            col2.setAlgoritmoDeConsenso("mayoriaSimple");

            ColeccionOutputDTO savedCol2 = coleccionService.create(col2);
            UUID id2 = savedCol2.getIdColeccion();

            // Filtro 1: Categoría
            CriterioStringDTO critCat2 = new CriterioStringDTO("Inundacion");
            Filtro filtroCat2 = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, critCat2);
            coleccionService.addFiltroAndReload(id2, filtroCat2);

            // Filtro 2: Ubicación
            CriterioUbicacionDTO critUbi = new CriterioUbicacionDTO("Buenos Aires", null, null);
            Filtro filtroUbi = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_UBICACION, critUbi);
            coleccionService.addFiltroAndReload(id2, filtroUbi);
            System.out.println("Colección 'Inundaciones en BsAs' creada.");

        } catch (Exception e) {
            System.err.println("Error al crear colección 2: " + e.getMessage());
        }

        // --- 3. Colección de Hechos Recientes (Últimos 30 días) ---
        try {
            ColeccionInputDTO col3 = new ColeccionInputDTO();
            col3.setTituloColeccion("Hechos Recientes (Últimos 30 Días)");
            col3.setDescripcionColeccion("Eventos que ocurrieron en el último mes.");
            col3.setAlgoritmoDeConsenso("multiplesMenciones");

            ColeccionOutputDTO savedCol3 = coleccionService.create(col3);
            UUID id3 = savedCol3.getIdColeccion();

            ZonedDateTime fechaInicio = ZonedDateTime.now().minusDays(30);
            CriterioFechaDTO critFecha = new CriterioFechaDTO(fechaInicio, null);
            Filtro filtroFecha = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_FECHAS_DE_ACONTECIMIENTO, critFecha);
            coleccionService.addFiltroAndReload(id3, filtroFecha);

            System.out.println("Colección 'Hechos Recientes' creada.");

        } catch (Exception e) {
            System.err.println("Error al crear colección 3: " + e.getMessage());
        }

        // --- 4. Colección de Fuente 'dataSet' ---
        try {
            ColeccionInputDTO col4 = new ColeccionInputDTO();
            col4.setTituloColeccion("Datos de data.gob");
            col4.setDescripcionColeccion("Hechos importados desde el dataset estático.");
            col4.setAlgoritmoDeConsenso("absoluta");

            ColeccionOutputDTO savedCol4 = coleccionService.create(col4);
            UUID id4 = savedCol4.getIdColeccion();

            CriterioStringDTO critOrigen = new CriterioStringDTO("dataSet");
            Filtro filtroOrigen = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_ORIGEN, critOrigen);
            coleccionService.addFiltroAndReload(id4, filtroOrigen);

            System.out.println("Colección 'Datos de data.gob' creada.");

        } catch (Exception e) {
            System.err.println("Error al crear colección 4: " + e.getMessage());
        }

        System.out.println("---[Inicialización de Datos DEV completada]---");
    }
}
