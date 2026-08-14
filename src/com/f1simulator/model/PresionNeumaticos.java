package com.f1simulator.model;

/**
 * Niveles de presión de neumáticos configurables.
 * @author Equipo F1 Simulator
 */
public enum PresionNeumaticos {
    BAJA("Baja"), ESTANDAR("Estándar"), ALTA("Alta");

    private final String etiqueta;

    PresionNeumaticos(String etiqueta) { this.etiqueta = etiqueta; }

    /** @return nombre legible de la presión */
    public String getEtiqueta() { return etiqueta; }
}
