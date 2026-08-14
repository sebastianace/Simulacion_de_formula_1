package com.f1simulator.service;

import com.f1simulator.model.Piloto;

/**
 * Observador de la cola de salida a pista: recibe una notificación cada
 * vez que un piloto abandona el pit lane y marca su tiempo de vuelta.
 *
 * <p>Permite que cualquier interfaz (consola o gráfica) muestre la sesión
 * de forma progresiva sin que el simulador conozca detalles de la UI.</p>
 * @author Equipo F1 Simulator
 */
@FunctionalInterface
public interface ObservadorSalidaPista {

    /**
     * Notifica que un piloto salió a pista y marcó su tiempo.
     * @param piloto            piloto que acaba de marcar tiempo
     * @param tiempoSegundos    tiempo de vuelta logrado (segundos)
     * @param pendientesEnCola  pilotos que aún esperan en el pit lane
     */
    void alMarcarTiempo(Piloto piloto, double tiempoSegundos, int pendientesEnCola);
}
