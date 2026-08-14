package com.f1simulator.model;

/**
 * Estrategias de combustible disponibles para la sesión.
 * @author Equipo F1 Simulator
 */
public enum EstrategiaCombustible {
    AGRESIVA("Agresiva"), BALANCEADA("Balanceada"), AHORRO("Ahorro");

    private final String etiqueta;

    EstrategiaCombustible(String etiqueta) { this.etiqueta = etiqueta; }

    /** @return nombre legible de la estrategia */
    public String getEtiqueta() { return etiqueta; }
}
