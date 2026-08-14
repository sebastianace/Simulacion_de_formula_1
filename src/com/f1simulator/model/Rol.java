package com.f1simulator.model;

/**
 * Rol que ocupa un piloto dentro de su escudería.
 * @author Equipo F1 Simulator
 */
public enum Rol {
    LIDER("Líder"),
    ESCUDERO("Escudero");

    private final String etiqueta;

    Rol(String etiqueta) { this.etiqueta = etiqueta; }

    /** @return nombre legible del rol para mostrar en consola */
    public String getEtiqueta() { return etiqueta; }
}
