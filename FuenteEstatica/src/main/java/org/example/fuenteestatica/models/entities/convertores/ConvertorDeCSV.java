package org.example.fuenteestatica.models.entities.convertores;

import com.opencsv.CSVReader;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import org.example.fuenteestatica.models.entities.Hecho;
import org.example.fuenteestatica.models.entities.HechoCSV;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ConvertorDeCSV {

    private static final String pathACSV = "CSV/";

    public static List<Hecho> conseguirListaDeHechos(String nombrearchivo) {

        List<HechoCSV> hechosDTO = conseguirListaDeDTOs(nombrearchivo);

        return convertirListaDTOAListaHechos(hechosDTO);

    }

    private static List<Hecho> convertirListaDTOAListaHechos (List<HechoCSV> hechosDTO){

        List<Hecho> hechos = new ArrayList<>();

        for (HechoCSV dto : hechosDTO){

            Hecho nuevoHecho = convertirHechoDTOAHecho(dto);
            hechos.add(nuevoHecho);

        }

        return hechos;
    }

    private static Hecho convertirHechoDTOAHecho(HechoCSV dto) {

        String titulo = dto.getTítulo();
        String descripcion = dto.getDescripción();
        String categoria = dto.getCategoría();
        Double lat = (double) dto.getLatitud();
        Double lon = (double) dto.getLongitud();
        LocalDate fecha = convertirStringALocalDate(dto.getFechadelhecho());

        return new Hecho(titulo, descripcion, categoria, lat, lon, fecha);

    }

    private static LocalDate convertirStringALocalDate(String string){
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return LocalDate.parse(string, formato);
    }

    private static List<HechoCSV> conseguirListaDeDTOs(String nombrearchivo) {

        CsvToBean<HechoCSV> csvToBean = crearCsvToBean(nombrearchivo);

        return csvToBean.parse();

    }

    private static CsvToBean<HechoCSV> crearCsvToBean(String nombrearchivo) {
        CSVReader lector = null;
        CsvToBean<HechoCSV> csvToBean = null;

        try {

            lector = crearInputStream(nombrearchivo);

            HeaderColumnNameMappingStrategy<HechoCSV> mapeo = crearEstrategiaDeMapeo();

            csvToBean = new CsvToBeanBuilder<HechoCSV>(lector).withMappingStrategy(mapeo).
                    withIgnoreLeadingWhiteSpace(true).build();

            return csvToBean;

        } catch (Exception e) {
            System.out.println(e);
        }

        return csvToBean;
    }

    private static CSVReader crearInputStream(String nombrearchivo) {
        InputStream inputStream = ConvertorDeCSV.class.getClassLoader().getResourceAsStream(pathACSV + nombrearchivo);

        if (inputStream == null) {
            throw new RuntimeException("No se encontró el archivo: " + pathACSV + nombrearchivo);
        }

        return new CSVReader(new InputStreamReader(inputStream));
    }


    private static HeaderColumnNameMappingStrategy<HechoCSV> crearEstrategiaDeMapeo(){
        HeaderColumnNameMappingStrategy<HechoCSV> mapeo = new HeaderColumnNameMappingStrategy<>();
        mapeo.setType(HechoCSV.class);

        return mapeo;
    }

}