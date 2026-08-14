package com.f1simulator.exception;

/**
 * Excepción personalizada lanzada cuando se busca por clave en un repositorio
 * (HashMap) y el elemento no existe. Permite que la capa de UI capture el
 * error y muestre un mensaje claro sin que el programa se caiga.
 * @author Equipo F1 Simulator
 */
public class ElementoNoEncontradoException extends RuntimeException {

    /** @param mensaje descripción del elemento no encontrado */
    public ElementoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
