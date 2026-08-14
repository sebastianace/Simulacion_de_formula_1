package com.f1simulator.model;

/**
 * Registro histórico {temporada, idPiloto} de un ganador en un circuito.
 * Se guarda el ID y no el nombre: la UI lo resuelve contra el HashMap de
 * pilotos, manteniendo una única fuente de verdad.
 * @author Equipo F1 Simulator
 */
public class GanadorTemporada {

    private int temporada;
    private int idPiloto;

    /**
     * @param temporada año de la temporada
     * @param idPiloto  id del piloto ganador
     */
    public GanadorTemporada(int temporada, int idPiloto) {
        this.temporada = temporada;
        this.idPiloto = idPiloto;
    }

    public int getTemporada() { return temporada; }
    public int getIdPiloto() { return idPiloto; }
}
