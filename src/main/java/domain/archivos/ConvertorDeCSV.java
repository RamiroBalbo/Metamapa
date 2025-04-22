package domain.archivos;

import com.opencsv.CSVReader;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import domain.datos.Hecho;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.io.InputStream;
import java.io.InputStreamReader;

public class ConvertorDeCSV {

    private static final String pathACSV = "CSV/";

    public static List<Hecho> conseguirListaDeHechos(String nombrearchivo) {

        List<HechoDTO> hechosDTO = conseguirListaDeDTOs(nombrearchivo);

        return convertirListaDTOAListaHechos(hechosDTO);

    }

    private static List<Hecho> convertirListaDTOAListaHechos (List<HechoDTO> hechosDTO){

        List<Hecho> hechos = new ArrayList<>();

        for (HechoDTO dto : hechosDTO){

            Hecho nuevoHecho = convertirHechoDTOAHecho(dto);
            hechos.add(nuevoHecho);

        }

        return hechos;
    }

    private static Hecho convertirHechoDTOAHecho(HechoDTO dto) {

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

    private static List<HechoDTO> conseguirListaDeDTOs(String nombrearchivo) {

        CsvToBean<HechoDTO> csvToBean = crearCsvToBean(nombrearchivo);

        return csvToBean.parse();

    }

    private static CsvToBean<HechoDTO> crearCsvToBean(String nombrearchivo) {
        CSVReader lector = null;
        CsvToBean<HechoDTO> csvToBean = null;

        try {

            lector = crearInputStream(nombrearchivo);

            HeaderColumnNameMappingStrategy<HechoDTO> mapeo = crearEstrategiaDeMapeo();

            csvToBean = new CsvToBeanBuilder<HechoDTO>(lector).withMappingStrategy(mapeo).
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


    private static HeaderColumnNameMappingStrategy<HechoDTO> crearEstrategiaDeMapeo(){
        HeaderColumnNameMappingStrategy<HechoDTO> mapeo = new HeaderColumnNameMappingStrategy<>();
        mapeo.setType(HechoDTO.class);

        return mapeo;
    }

}
