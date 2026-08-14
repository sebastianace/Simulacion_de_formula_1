package com.f1simulator.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Circuito de Fórmula 1 con sus datos técnicos, récord de vuelta,
 * historial de ganadores y clima promedio.
 * @author Equipo F1 Simulator
 */
public class Circuito {

    private String nombre;
    private String pais;
    private double longitudKm;
    private int vueltas;
    private String descripcion;
    private RecordVuelta recordVuelta;
    private List<GanadorTemporada> ganadores;
    private Clima climaPromedio;

    /**
     * Constructor completo.
     * @param nombre        nombre del circuito (clave del HashMap de circuitos)
     * @param pais          país donde se ubica
     * @param longitudKm    longitud de la vuelta en km
     * @param vueltas       vueltas de carrera
     * @param descripcion   descripción breve del trazado
     * @param recordVuelta  récord de vuelta histórico
     * @param climaPromedio clima predominante
     */
    public Circuito(String nombre, String pais, double longitudKm, int vueltas,
                    String descripcion, RecordVuelta recordVuelta, Clima climaPromedio) {
        this.nombre = nombre;
        this.pais = pais;
        this.longitudKm = longitudKm;
        this.vueltas = vueltas;
        this.descripcion = descripcion;
        this.recordVuelta = recordVuelta;
        this.climaPromedio = climaPromedio;
        this.ganadores = new ArrayList<>();
    }

    /**
     * Constructor sobrecargado mínimo (para registro rápido desde la UI).
     * @param nombre     nombre del circuito
     * @param pais       país
     * @param longitudKm longitud en km
     * @param vueltas    número de vueltas
     */
    public Circuito(String nombre, String pais, double longitudKm, int vueltas) {
        this(nombre, pais, longitudKm, vueltas, "Sin descripción", null, Clima.SECO);
    }

    public String getNombre() { return nombre; }
    public String getPais() { return pais; }
    public double getLongitudKm() { return longitudKm; }
    public int getVueltas() { return vueltas; }
    public String getDescripcion() { return descripcion; }
    public RecordVuelta getRecordVuelta() { return recordVuelta; }
    public List<GanadorTemporada> getGanadores() { return ganadores; }
    public Clima getClimaPromedio() { return climaPromedio; }

    public void setPais(String pais) { this.pais = pais; }
    public void setLongitudKm(double longitudKm) { this.longitudKm = longitudKm; }
    public void setVueltas(int vueltas) { this.vueltas = vueltas; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setClimaPromedio(Clima climaPromedio) { this.climaPromedio = climaPromedio; }

    /**
     * Agrega un ganador histórico al circuito.
     * @param temporada año de la temporada
     * @param idPiloto  id del piloto ganador
     */
    public void agregarGanador(int temporada, int idPiloto) {
        ganadores.add(new GanadorTemporada(temporada, idPiloto));
    }

    /** Igualdad basada en el nombre: clave natural del HashMap de circuitos. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Circuito circuito)) return false;
        return nombre.equalsIgnoreCase(circuito.nombre);
    }

    @Override
    public int hashCode() { return Objects.hash(nombre.toLowerCase()); }

    @Override
    public String toString() {
        return String.format("%-18s | %-14s | %6.3f km | %2d vueltas | Clima prom.: %s",
                nombre, pais, longitudKm, vueltas, climaPromedio.getEtiqueta());
    }
}
