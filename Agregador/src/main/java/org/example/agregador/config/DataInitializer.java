package org.example.agregador.config;

import org.example.agregador.controllers.CategoriaController;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioFechaDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioStringDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioUbicacionDTO;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.filtro.FactoryFiltro;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.models.entities.filtro.TipoFiltro;
import org.example.agregador.models.entities.ubicacion.Provincia;
import org.example.agregador.models.entities.ubicacion.Ubicacion;
import org.example.agregador.models.repositories.*;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.impl.UbicacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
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


    @Autowired
    private final IHechoRepository hechoRepository;


    @Autowired
    private final UbicacionService ubicacionService;

    @Autowired
    private final ICategoriaRepository categoriaRepository;


    private final FactoryFiltro factoryFiltro = new FactoryFiltro();

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        logger.info("---[Inicializador de Datos DEV]: Creando colecciones de prueba...---");

        categoriaRepository.save(new Categoria("Inundacion"));

        Categoria catPrueba = categoriaRepository.findByNombre("Inundacion");


        String tituloHecho1 = "Hecho Prueba 1 (Consenso Absoluto)";
        if (hechoRepository.findByTitulo(tituloHecho1).isEmpty()) {


            UbicacionInputDTO ubicacionDTO = new UbicacionInputDTO(-34.93, -57.96);
            ubicacionDTO.setProvincia("Buenos Aires");
            ubicacionDTO.setMunicipio("La Plata");

            crearHechoMentira(tituloHecho1, "Este hecho tiene 3 fuentes.", Origen.proxy, catPrueba, (ubicacionService.create(ubicacionDTO)));

            crearHechoMentira(tituloHecho1, "Este hecho tiene 3 fuentes.", Origen.contribuyente, catPrueba, (ubicacionService.create(ubicacionDTO)));

            crearHechoMentira(tituloHecho1, "Este hecho tiene 3 fuentes.", Origen.dataSet, catPrueba, (ubicacionService.create(ubicacionDTO)));

            System.out.println("Hecho 1 (Absoluto) creado.");
        }


        // --- ESCENARIO 2: MAYORÍA SIMPLE (Aparece en Mayoría, NO en Absoluto) ---
        String tituloHecho2 = "Hecho Prueba 2 (Mayoría Simple)";
        if (hechoRepository.findByTitulo(tituloHecho2).isEmpty()) {

            UbicacionInputDTO ubicacionDTO = new UbicacionInputDTO(-34.93, -57.96);
            ubicacionDTO.setProvincia("Buenos Aires");
            ubicacionDTO.setMunicipio("La Plata");

            // 1. Origen PROXY
            crearHechoMentira(tituloHecho2, "Este hecho tiene 2 fuentes.", Origen.proxy, catPrueba, (ubicacionService.create(ubicacionDTO)));

            // 2. Origen CONTRIBUYENTE
            crearHechoMentira(tituloHecho2, "Este hecho tiene 2 fuentes.", Origen.contribuyente, catPrueba, (ubicacionService.create(ubicacionDTO)));

            System.out.println("Hecho (Mayoría) creado.");
        }


        // --- ESCENARIO 3: SIN CONSENSO (Solo aparece en Irrestricta) ---
        String tituloHecho3 = "Hecho Prueba 3 (Sin Consenso)";
        if (hechoRepository.findByTitulo(tituloHecho3).isEmpty()) {

            UbicacionInputDTO ubicacionDTO = new UbicacionInputDTO(-34.93, -57.96);
            ubicacionDTO.setProvincia("Buenos Aires");
            ubicacionDTO.setMunicipio("La Plata");
            

            crearHechoMentira(tituloHecho3, "Este hecho tiene 1 sola fuente.", Origen.proxy, catPrueba, (ubicacionService.create(ubicacionDTO)));

            System.out.println("Hecho 3 (Sin Consenso) creado.");
        }

        // --- 1. Colección de Torbellinos ---
        try {
            String titulo1 = "Tornados";

            if (!coleccionService.coleccionExistsByTitulo(titulo1)) {
                ColeccionInputDTO col1 = new ColeccionInputDTO();
                col1.setTituloColeccion(titulo1);
                col1.setDescripcionColeccion("Colección que agrupa todos los Tornados.");
                col1.setAlgoritmoDeConsenso("absoluta");

                ColeccionOutputDTO savedCol1 = coleccionService.create(col1);
                UUID id1 = savedCol1.getIdColeccion();

                CriterioStringDTO critCat = new CriterioStringDTO("Tornado");
                Filtro filtroCat = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, critCat);
                coleccionService.addFiltroAndReload(id1, filtroCat);

                logger.info("Colección 'Tornado' creada.");
            } else {
                logger.info("Colección 'Tornado' ya existe. Omitiendo.");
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
                logger.info("Colección 'Inundaciones en BsAs' creada.");
            } else {
                logger.info("Colección 'Inundaciones en BsAs' ya existe. Omitiendo.");
            }
        } catch (Exception e) {
            System.err.println("Error al procesar colección 2: " + e.getMessage());
        }

        // --- 3. Colección de Hechos Recientes ---
        try {
            String titulo3 = "Hechos Recientes (Últimos 60 Días)";

            if (!coleccionService.coleccionExistsByTitulo(titulo3)) {
                ColeccionInputDTO col3 = new ColeccionInputDTO();
                col3.setTituloColeccion(titulo3);
                col3.setDescripcionColeccion("Eventos que ocurrieron hace 60 dias o menos.");
                col3.setAlgoritmoDeConsenso("multiplesMenciones");

                ColeccionOutputDTO savedCol3 = coleccionService.create(col3);
                UUID id3 = savedCol3.getIdColeccion();

                ZonedDateTime fechaInicio = ZonedDateTime.now().minusDays(60);
                CriterioFechaDTO critFecha = new CriterioFechaDTO(fechaInicio, null);
                Filtro filtroFecha = factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_FECHAS_DE_ACONTECIMIENTO, critFecha);
                coleccionService.addFiltroAndReload(id3, filtroFecha);

                logger.info("Colección 'Hechos Recientes' creada.");
            } else {
                logger.info("Colección 'Hechos Recientes' ya existe. Omitiendo.");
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
                logger.info("Colección 'Todo' creada.");
            } else {
                logger.info("Colección 'Todo' ya existe. Omitiendo.");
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
                logger.info("Colección 'Todo BA' creada.");
            } else {
                logger.info("Colección 'Todo BA' ya existe. Omitiendo.");
            }
        } catch (Exception e) {
            System.err.println("Error al procesar colección 5: " + e.getMessage());
        }

        logger.info("---[Inicialización de Datos DEV completada]---");
    }


    private void crearHechoMentira(String titulo, String desc, Origen origen, Categoria cat, Ubicacion ubi) {
        Hecho h = new Hecho();
        h.setTitulo(titulo);
        h.setDescripcion(desc);
        h.setOrigen(origen);
        h.setCategoria(cat);
        h.setUbicacion(ubi);


        h.setHechoDenunciado(false);
        h.setFechaDelAcontecimiento(ZonedDateTime.parse("2025-11-24T18:00:00Z"));
        h.setFechaDeCarga(ZonedDateTime.parse("2025-11-24T18:30:00Z"));


        hechoRepository.save(h);
    }
}

