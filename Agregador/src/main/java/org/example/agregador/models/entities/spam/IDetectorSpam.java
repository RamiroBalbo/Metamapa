package org.example.agregador.models.entities.spam;

import org.example.agregador.models.entities.Solicitud;

public interface IDetectorSpam {
    public boolean isSpam(String string);
}
