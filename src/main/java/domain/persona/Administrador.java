package domain.persona;

import domain.datos.*;
import domain.fuente.Importador;


import java.time.LocalDate;
import java.util.Scanner;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Administrador {
    private Importador importador;
    private Integer longitudSuficiente = 500;

    private Boolean longitudSuficiente(Solicitud unaSolicitud) { // Metodo auxiliar
        return unaSolicitud.getDescripcion().length() >= longitudSuficiente;
    }
}