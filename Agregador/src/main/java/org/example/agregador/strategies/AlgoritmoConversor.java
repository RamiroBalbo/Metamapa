package org.example.agregador.strategies;

//EZE EN LA CLASE LE DIJO CONVERSOR :)


import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;

import java.util.Objects;
@Converter(autoApply = true)
public class AlgoritmoConversor implements AttributeConverter<IAlgoritmoConsenso, String> {

    @Override
    public String convertToDatabaseColumn(IAlgoritmoConsenso algoritmoConsenso) {
        if (algoritmoConsenso != null) {
            return algoritmoConsenso.getTipoAlgoritmo().toString();
        }
        return AlgoritmoDeConsenso.sinFiltro.toString();
    }


    @Override
    public IAlgoritmoConsenso convertToEntityAttribute(String s) {
        if(Objects.equals(s, AlgoritmoDeConsenso.sinFiltro.toString())){
            return null;
        } else if (Objects.equals(s, AlgoritmoDeConsenso.absoluta.toString())) {
            return new AlgoritmoAbsoluto();
        } else if (Objects.equals(s, AlgoritmoDeConsenso.multiplesMenciones.toString())) {
            return new AlgoritmoMultiplesMenciones();
        } else if (Objects.equals(s, AlgoritmoDeConsenso.mayoriaSimple.toString())) {
            return new AlgoritmoMayoriaSimple();
        }

        //TODO:AGREGAR LOGS
        return null;
    }
}
