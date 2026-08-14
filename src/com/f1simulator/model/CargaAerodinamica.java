package com.f1simulator.model;

/**
 * Niveles de carga aerodinámica configurables antes de la clasificación.
 * @author Equipo F1 Simulator
 */
public enum CargaAerodinamica {
    BAJA("Baja"), MEDIA("Media"), ALTA("Alta");

    private final String etiqueta;

    CargaAerodinamica(String etiqueta) { this.etiqueta = etiqueta; }

    /** @return nombre legible del nivel de carga */
    public String getEtiqueta() { return etiqueta; }
}
