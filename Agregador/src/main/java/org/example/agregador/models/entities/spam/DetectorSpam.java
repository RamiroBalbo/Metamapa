package org.example.agregador.models.entities.spam;

import org.example.agregador.models.entities.Solicitud;

public class DetectorSpam implements IDetectorSpam {
    @Override
    public boolean isSpam(String string) {
        return false;
    }
}
