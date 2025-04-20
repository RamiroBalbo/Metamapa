package Entrega1.Escenario1;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.fuente.FuenteCargaManual;
import domain.persona.Administrador;
import domain.persona.Contribuyente;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CrearColeccion {

    @Test
    public void criteriosDePertenencia() {
        Administrador admin = new Administrador();

        Coleccion coleccion = admin.crearColeccion("Colección prueba", "Esto es una prueba");

        Contribuyente contribuyente = new Contribuyente();

        Hecho hecho1 = new Hecho(
                "Caída de aeronave impacta en Olavarría",

                "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. " +
                        "El incidente provocó pánico entre los residentes locales. " +
                        "Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio.",

                "Caída de aeronave",

                -36.868375,
                -60.343297,

                LocalDate.of(2001, 11, 29)
        );

        Hecho hecho2 = new Hecho(
                "Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",

                "Un grave accidente con maquinaria industrial se registró en Chos Malal, Neuquén. " +
                        "El incidente dejó a varios sectores sin comunicación. " +
                        "Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio.",

                "Accidente con maquinaria industrial",

                -37.345571,
                -70.241485,

                LocalDate.of(2001, 8, 16)
        );

        Hecho hecho3 = new Hecho(
                "Caída de aeronave impacta en Venado Tuerto, Santa Fe",

                "Grave caída de aeronave ocurrió en las inmediaciones de Venado Tuerto, Santa Fe. " +
                        "El incidente destruyó viviendas y dejó a familias evacuadas. " +
                        "Autoridades nacionales se han puesto a disposición para brindar asistencia.",

                "Caída de aeronave",

                -33.768051,
                -61.921032,

                LocalDate.of(2008, 8, 8)
        );

        Hecho hecho4 = new Hecho(
                "Accidente en paso a nivel deja múltiples daños en Pehuajó, Buenos Aires",

                "Grave accidente en paso a nivel ocurrió en las inmediaciones de Pehuajó, Buenos Aires. " +
                        "El incidente generó preocupación entre las autoridades provinciales. " +
                        "El Ministerio de Desarrollo Social está brindando apoyo a los damnificados.",

                "Accidente en paso a nivel",

                -35.855811,
                -61.940589,

                LocalDate.of(2020, 1, 27)
        );

        Hecho hecho5 = new Hecho(
                "Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",

                "Un grave derrumbe en obra en construcción se registró en Presidencia Roque Sáenz Peña, Chaco. " +
                        "El incidente generó preocupación entre las autoridades provinciales. " +
                        "El intendente local se ha trasladado al lugar para supervisar las operaciones.",

                "Derrumbe en obra en construcción",

                -26.780008,
                -60.458782,

                LocalDate.of(2016, 6, 4)
        );

        FuenteCargaManual fuente = new FuenteCargaManual();

        fuente.agregar(hecho1);
        fuente.agregar(hecho2);
        fuente.agregar(hecho3);
        fuente.agregar(hecho4);
        fuente.agregar(hecho5);

        admin.setImportador(fuente);

        List<Hecho> hechosImportados = admin.getImportador().importarHechos();
        assertEquals(5, hechosImportados.size());
    }
}
