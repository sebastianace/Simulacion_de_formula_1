package com.f1simulator.model;

/**
 * Récord de vuelta histórico de un circuito.
 * @author Equipo F1 Simulator
 */
public class RecordVuelta {

    private String tiempo;   // formato m:ss.mmm
    private String piloto;
    private int anio;

    /**
     * @param tiempo tiempo del récord en formato m:ss.mmm
     * @param piloto nombre del piloto que lo ostenta
     * @param anio   año en que se estableció
     */
    public RecordVuelta(String tiempo, String piloto, int anio) {
        this.tiempo = tiempo;
        this.piloto = piloto;
        this.anio = anio;
    }

    public String getTiempo() { return tiempo; }
    public String getPiloto() { return piloto; }
    public int getAnio() { return anio; }

    @Override
    public String toString() {
        return String.format("%s (%s, %d)", tiempo, piloto, anio);
    }
}
