package domain.archivos;

import com.opencsv.CSVReader;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import domain.datos.Hecho;

import java.io.FileReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConvertorDeCSV {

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
        LocalDate fecha = dto.getFechadelhecho();

        return new Hecho(titulo, descripcion, categoria, lat, lon, fecha);

    }

    private static List<HechoDTO> conseguirListaDeDTOs(String nombrearchivo) {

        CsvToBean<HechoDTO> csvToBean = crearCsvToBean(nombrearchivo);

        return csvToBean.parse();

    }

    private static CsvToBean<HechoDTO> crearCsvToBean(String nombrearchivo) {
        CSVReader lector = null;
        CsvToBean<HechoDTO> csvToBean = null;

        try {

            lector = new CSVReader(new FileReader(nombrearchivo));

            HeaderColumnNameMappingStrategy<HechoDTO> mapeo = crearEstrategiaDeMapeo();

            csvToBean = new CsvToBeanBuilder<HechoDTO>(lector).withMappingStrategy(mapeo).
                    withIgnoreLeadingWhiteSpace(true).build();

            return csvToBean;

        } catch (Exception e) {
            System.out.println(e);
        }

        return csvToBean;
    }

    private static HeaderColumnNameMappingStrategy<HechoDTO> crearEstrategiaDeMapeo(){
        HeaderColumnNameMappingStrategy<HechoDTO> mapeo = new HeaderColumnNameMappingStrategy<>();
        mapeo.setType(HechoDTO.class);

        return mapeo;
    }

}
