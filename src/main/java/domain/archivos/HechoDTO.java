package domain.archivos;

import com.opencsv.bean.CsvBindByName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class HechoDTO {

    @CsvBindByName(column = "Título")
    private String Título;

    @CsvBindByName(column = "Descripción")
    private String Descripción;

    @CsvBindByName(column = "Categoría")
    private String Categoría;

    @CsvBindByName(column = "Latitud")
    private float Latitud;

    @CsvBindByName(column = "Longitud")
    private float Longitud;

    @CsvBindByName(column = "Fechadelhecho")
    private LocalDate Fechadelhecho;
}