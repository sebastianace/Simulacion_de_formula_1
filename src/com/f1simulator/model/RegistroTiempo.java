package com.f1simulator.model;

/**
 * Fila de la tabla de clasificación: posición, piloto y tiempo de vuelta.
 * @author Equipo F1 Simulator
 */
public class RegistroTiempo {

    private int posicion;
    private int idPiloto;
    private String nombrePiloto;
    private String equipo;
    private double tiempoSegundos;

    /**
     * @param posicion       posición final en la clasificación (1 = pole)
     * @param idPiloto       id del piloto
     * @param nombrePiloto   nombre del piloto
     * @param equipo         escudería
     * @param tiempoSegundos tiempo de vuelta en segundos
     */
    public RegistroTiempo(int posicion, int idPiloto, String nombrePiloto,
                          String equipo, double tiempoSegundos) {
        this.posicion = posicion;
        this.idPiloto = idPiloto;
        this.nombrePiloto = nombrePiloto;
        this.equipo = equipo;
        this.tiempoSegundos = tiempoSegundos;
    }

    public int getPosicion() { return posicion; }
    public int getIdPiloto() { return idPiloto; }
    public String getNombrePiloto() { return nombrePiloto; }
    public String getEquipo() { return equipo; }
    public double getTiempoSegundos() { return tiempoSegundos; }
}
