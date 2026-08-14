package com.f1simulator.model;

/**
 * Modos de conducción disponibles en el vehículo.
 * @author Equipo F1 Simulator
 */
public enum ModoConduccion {
    NORMAL("Conducción normal"),
    AGRESIVA("Conducción agresiva"),
    AHORRO("Ahorro de combustible");

    private final String etiqueta;

    ModoConduccion(String etiqueta) { this.etiqueta = etiqueta; }

    /** @return nombre legible del modo */
    public String getEtiqueta() { return etiqueta; }
}
