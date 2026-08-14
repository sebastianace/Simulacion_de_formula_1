package com.f1simulator.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Escudería de Fórmula 1. Mantiene la relación equipo → pilotos mediante
 * una lista de IDs (claves del HashMap de pilotos), evitando duplicar objetos.
 * @author Equipo F1 Simulator
 */
public class Equipo {

    private String nombre;
    private String pais;
    private String motor;
    private List<Integer> idsPilotos;

    /**
     * @param nombre nombre de la escudería (clave del HashMap de equipos)
     * @param pais   país de origen
     * @param motor  proveedor de motor
     */
    public Equipo(String nombre, String pais, String motor) {
        this.nombre = nombre;
        this.pais = pais;
        this.motor = motor;
        this.idsPilotos = new ArrayList<>();
    }

    public String getNombre() { return nombre; }
    public String getPais() { return pais; }
    public String getMotor() { return motor; }
    public List<Integer> getIdsPilotos() { return idsPilotos; }

    public void setPais(String pais) { this.pais = pais; }
    public void setMotor(String motor) { this.motor = motor; }

    /**
     * Vincula un piloto al equipo si aún no está vinculado.
     * @param idPiloto id del piloto a agregar
     */
    public void agregarPiloto(int idPiloto) {
        if (!idsPilotos.contains(idPiloto)) {
            idsPilotos.add(idPiloto);
        }
    }

    /**
     * Desvincula un piloto del equipo.
     * @param idPiloto id del piloto a quitar
     */
    public void quitarPiloto(int idPiloto) {
        idsPilotos.remove(Integer.valueOf(idPiloto));
    }

    /** Igualdad basada en el nombre: clave natural del HashMap de equipos. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipo equipo)) return false;
        return nombre.equalsIgnoreCase(equipo.nombre);
    }

    @Override
    public int hashCode() { return Objects.hash(nombre.toLowerCase()); }

    @Override
    public String toString() {
        return String.format("%-14s | País: %-14s | Motor: %-12s | Pilotos: %s",
                nombre, pais, motor, idsPilotos);
    }
}
