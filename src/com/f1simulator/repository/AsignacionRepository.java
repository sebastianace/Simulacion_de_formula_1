package com.f1simulator.repository;

import java.util.HashMap;
import java.util.Map;

/**
 * Asignación piloto → vehículo: {@code Map<Integer, String>} donde la clave
 * es el id del piloto y el valor el modelo del vehículo que conduce.
 * Un HashMap modela perfectamente esta relación 1 a 1 con acceso O(1).
 * @author Equipo F1 Simulator
 */
public class AsignacionRepository {

    private final Map<Integer, String> asignaciones = new HashMap<>();

    /**
     * Registra (o reemplaza) la asignación de un piloto a un vehículo.
     * @param idPiloto id del piloto
     * @param modelo   modelo del vehículo
     */
    public void asignar(int idPiloto, String modelo) {
        asignaciones.put(idPiloto, modelo);
    }

    /**
     * Devuelve el vehículo asignado a un piloto. Uso idiomático de
     * getOrDefault para evitar nulls en pilotos sin coche.
     * @param idPiloto id del piloto
     * @return modelo asignado o "(sin vehículo)" si no tiene
     */
    public String vehiculoDe(int idPiloto) {
        return asignaciones.getOrDefault(idPiloto, "(sin vehículo)");
    }

    /**
     * @param idPiloto id del piloto
     * @return true si el piloto tiene vehículo asignado
     */
    public boolean tieneVehiculo(int idPiloto) { return asignaciones.containsKey(idPiloto); }

    /**
     * Elimina la asignación de un piloto (al borrar piloto o vehículo).
     * @param idPiloto id del piloto
     */
    public void eliminar(int idPiloto) { asignaciones.remove(idPiloto); }

    /** @return vista completa de asignaciones (entrySet para recorridos) */
    public Map<Integer, String> todas() { return asignaciones; }
}
