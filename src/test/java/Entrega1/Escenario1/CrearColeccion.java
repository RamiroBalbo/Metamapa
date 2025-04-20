package Entrega1.Escenario1;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.fuente.FuenteCargaManual;
import domain.persona.Administrador;
import domain.persona.Contribuyente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CrearColeccion {

    private Administrador admin;
    private Coleccion coleccion;
    private FuenteCargaManual fuente;
    private Hecho hecho1, hecho2, hecho3, hecho4, hecho5;

    @BeforeEach
    public void setup() {
        admin = new Administrador();
        coleccion = admin.crearColeccion("Colección prueba", "Esto es una prueba");
        fuente = new FuenteCargaManual();

        hecho1 = new Hecho(
                "Caída de aeronave impacta en Olavarría",
                "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires...",
                "Caída de aeronave",
                -36.868375,
                -60.343297,
                LocalDate.of(2001, 11, 29)
        );

        hecho2 = new Hecho(
                "Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
                "Un grave accidente con maquinaria industrial se registró en Chos Malal...",
                "Accidente con maquinaria industrial",
                -37.345571,
                -70.241485,
                LocalDate.of(2001, 8, 16)
        );

        hecho3 = new Hecho(
                "Caída de aeronave impacta en Venado Tuerto, Santa Fe",
                "Grave caída de aeronave ocurrió en Venado Tuerto, Santa Fe...",
                "Caída de aeronave",
                -33.768051,
                -61.921032,
                LocalDate.of(2008, 8, 8)
        );

        hecho4 = new Hecho(
                "Accidente en paso a nivel deja múltiples daños en Pehuajó",
                "Grave accidente en paso a nivel ocurrió en Pehuajó, Buenos Aires...",
                "Accidente en paso a nivel",
                -35.855811,
                -61.940589,
                LocalDate.of(2020, 1, 27)
        );

        hecho5 = new Hecho(
                "Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
                "Un grave derrumbe en obra en construcción se registró en Sáenz Peña...",
                "Derrumbe en obra en construcción",
                -26.780008,
                -60.458782,
                LocalDate.of(2016, 6, 4)
        );

        fuente.agregar(hecho1);
        fuente.agregar(hecho2);
        fuente.agregar(hecho3);
        fuente.agregar(hecho4);
        fuente.agregar(hecho5);

        admin.setImportador(fuente);
    }

    public void importarHechosTest() {

        List<Hecho> hechosImportados = admin.getImportador().importarHechos();

        assertEquals(5, hechosImportados.size());
    }
}
