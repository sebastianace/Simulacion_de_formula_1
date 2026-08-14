package com.f1simulator.repository;

import com.f1simulator.exception.ElementoNoEncontradoException;
import com.f1simulator.model.Equipo;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Repositorio en memoria de equipos: {@code Map<String, Equipo>} con el
 * nombre del equipo como clave única (HashMap → acceso O(1) por nombre).
 * @author Equipo F1 Simulator
 */
public class EquipoRepository {

    /** Clave: nombre del equipo en minúsculas para búsquedas insensibles a mayúsculas. */
    private final Map<String, Equipo> equipos = new HashMap<>();

    /**
     * Guarda o reemplaza un equipo.
     * @param equipo equipo a guardar
     */
    public void guardar(Equipo equipo) {
        equipos.put(clave(equipo.getNombre()), equipo);
    }

    /**
     * Busca un equipo por nombre exacto.
     * @param nombre nombre del equipo
     * @return equipo encontrado
     * @throws ElementoNoEncontradoException si no existe
     */
    public Equipo buscarPorNombre(String nombre) {
        Equipo equipo = equipos.get(clave(nombre));
        if (equipo == null) {
            throw new ElementoNoEncontradoException("No existe el equipo \"" + nombre + "\"");
        }
        return equipo;
    }

    /**
     * @param nombre nombre del equipo
     * @return true si existe (containsKey)
     */
    public boolean existe(String nombre) { return equipos.containsKey(clave(nombre)); }

    /**
     * Elimina un equipo por nombre.
     * @param nombre nombre del equipo
     * @throws ElementoNoEncontradoException si no existe
     */
    public void eliminar(String nombre) {
        if (equipos.remove(clave(nombre)) == null) {
            throw new ElementoNoEncontradoException("No se puede eliminar: no existe el equipo \"" + nombre + "\"");
        }
    }

    /** @return todos los equipos registrados */
    public Collection<Equipo> listar() { return equipos.values(); }

    private String clave(String nombre) { return nombre.trim().toLowerCase(); }
}
