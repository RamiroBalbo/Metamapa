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
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private final IColeccionService coleccionService;

    private final FactoryFiltro factoryFiltro = new FactoryFiltro();

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("---[Inicializador de Datos DEV]: Creando colecciones de prueba...---");


        // --- 1. Colección de Torbellinos ---
        try {
            String titulo1 = "Torbellino";

            if (!coleccionService.coleccionExistsByTitulo(titulo1)) {
                ColeccionInputDTO col1 = new ColeccionInputDTO();
                col1.setTituloColeccion(titulo1);
                col1.setDescripcionColeccion("Colección que agrupa todos los torbellinos.");
                col1.setAlgoritmoDeConsenso("absoluta");

                ColeccionOutputDTO savedCol1 = coleccionService.create(col1);
                UUID id1 = savedCol1.getIdColeccion();

                CriterioStringDTO critCat = new CriterioStringDTO("Torbellino");
                Filtro filtroCat = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, critCat);
                coleccionService.addFiltroAndReload(id1, filtroCat);

                System.out.println("Colección 'Torbellinos' creada.");
            } else {
                System.out.println("Colección 'Torbellino' ya existe. Omitiendo.");
            }

            
        } catch (Exception e) {
            System.err.println("Error al procesar colección 1: " + e.getMessage());
        }

        // --- 2. Colección de Inundaciones en Buenos Aires ---
        try {
            String titulo2 = "Inundaciones en BsAs";

            if (!coleccionService.coleccionExistsByTitulo(titulo2)) {
                ColeccionInputDTO col2 = new ColeccionInputDTO();
                col2.setTituloColeccion(titulo2);
                col2.setDescripcionColeccion("Hechos de inundaciones solo en Buenos Aires.");
                col2.setAlgoritmoDeConsenso("absoluta");

                ColeccionOutputDTO savedCol2 = coleccionService.create(col2);
                UUID id2 = savedCol2.getIdColeccion();

                CriterioStringDTO critCat2 = new CriterioStringDTO("Inundación en zona urbana");
                Filtro filtroCat2 = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, critCat2);
                coleccionService.addFiltroAndReload(id2, filtroCat2);

                CriterioUbicacionDTO critUbi = new CriterioUbicacionDTO(null, "Buenos Aires", null);
                Filtro filtroUbi = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_UBICACION, critUbi);
                coleccionService.addFiltroAndReload(id2, filtroUbi);
                System.out.println("Colección 'Inundaciones en BsAs' creada.");
            } else {
                System.out.println("Colección 'Inundaciones en BsAs' ya existe. Omitiendo.");
            }
        } catch (Exception e) {
            System.err.println("Error al procesar colección 2: " + e.getMessage());
        }

        // --- 3. Colección de Hechos Recientes ---
        try {
            String titulo3 = "Hechos Recientes (Últimos 30 Días)";

            if (!coleccionService.coleccionExistsByTitulo(titulo3)) {
                ColeccionInputDTO col3 = new ColeccionInputDTO();
                col3.setTituloColeccion(titulo3);
                col3.setDescripcionColeccion("Eventos que ocurrieron en el último mes.");
                col3.setAlgoritmoDeConsenso("multiplesMenciones");

                ColeccionOutputDTO savedCol3 = coleccionService.create(col3);
                UUID id3 = savedCol3.getIdColeccion();

                ZonedDateTime fechaInicio = ZonedDateTime.now().minusDays(30);
                CriterioFechaDTO critFecha = new CriterioFechaDTO(fechaInicio, null);
                Filtro filtroFecha = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_FECHAS_DE_ACONTECIMIENTO, critFecha);
                coleccionService.addFiltroAndReload(id3, filtroFecha);

                System.out.println("Colección 'Hechos Recientes' creada.");
            } else {
                System.out.println("Colección 'Hechos Recientes' ya existe. Omitiendo.");
            }
        } catch (Exception e) {
            System.err.println("Error al procesar colección 3: " + e.getMessage());
        }

        // --- 4. Colección "Todo" ---
        try {
            String titulo4 = "Todo";

            if (!coleccionService.coleccionExistsByTitulo(titulo4)) {
                ColeccionInputDTO col4 = new ColeccionInputDTO();
                col4.setTituloColeccion(titulo4);
                col4.setDescripcionColeccion("Todos los hechos.");
                col4.setAlgoritmoDeConsenso("absoluta");

                coleccionService.create(col4);
                System.out.println("Colección 'Todo' creada.");
            } else {
                System.out.println("Colección 'Todo' ya existe. Omitiendo.");
            }
        } catch (Exception e) {
            System.err.println("Error al procesar colección 4: " + e.getMessage());
        }

        // --- 5. Colección "Todo BA" ---
        try {
            String titulo5 = "Todo BA ";

            if (!coleccionService.coleccionExistsByTitulo(titulo5)) {
                ColeccionInputDTO col5 = new ColeccionInputDTO();
                col5.setTituloColeccion(titulo5);
                col5.setDescripcionColeccion("Todos los hechos en Buenos Aires.");
                col5.setAlgoritmoDeConsenso("absoluta");

                ColeccionOutputDTO savedCol5 = coleccionService.create(col5);
                UUID id5 = savedCol5.getIdColeccion();

                CriterioUbicacionDTO critUbi = new CriterioUbicacionDTO(null, "Buenos Aires", null);
                Filtro filtroUbi = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_UBICACION, critUbi);

                coleccionService.addFiltroAndReload(id5, filtroUbi);
                System.out.println("Colección 'Todo BA' creada.");
            } else {
                System.out.println("Colección 'Todo BA' ya existe. Omitiendo.");
            }
        } catch (Exception e) {
            System.err.println("Error al procesar colección 5: " + e.getMessage());
        }

        System.out.println("---[Inicialización de Datos DEV completada]---");
    }
}
