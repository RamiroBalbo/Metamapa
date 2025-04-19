package domain.archivos;

import com.opencsv.CSVReader;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;

import java.io.FileReader;
import java.util.List;

public class ConvertorDeCSV {
    public static List<HechoDTO> conseguirListaDeDTOs(String nombrearchivo) {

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
