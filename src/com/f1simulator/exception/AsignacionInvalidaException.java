package com.f1simulator.exception;

/**
 * Excepción personalizada lanzada cuando se intenta asignar un piloto a un
 * vehículo que no pertenece a su equipo, o cualquier otra asignación que
 * viole las reglas de negocio de la simulación.
 * @author Equipo F1 Simulator
 */
public class AsignacionInvalidaException extends RuntimeException {

    /** @param mensaje descripción de la regla de negocio violada */
    public AsignacionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
