package com.f1simulator.model;

/**
 * Condiciones climáticas posibles durante una sesión de clasificación.
 * @author Equipo F1 Simulator
 */
public enum Clima {
    SECO("Seco"),
    LLUVIOSO("Lluvioso"),
    EXTREMO("Extremo");

    private final String etiqueta;

    Clima(String etiqueta) { this.etiqueta = etiqueta; }

    /** @return nombre legible del clima */
    public String getEtiqueta() { return etiqueta; }
}
