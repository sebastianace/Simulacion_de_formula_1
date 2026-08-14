package com.f1simulator.repository;

import com.f1simulator.exception.ElementoNoEncontradoException;
import com.f1simulator.model.Circuito;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositorio en memoria de circuitos: {@code Map<String, Circuito>} con el
 * nombre del circuito como clave única.
 * @author Equipo F1 Simulator
 */
public class CircuitoRepository {

    private final Map<String, Circuito> circuitos = new HashMap<>();

    /**
     * Guarda o reemplaza un circuito.
     * @param circuito circuito a guardar
     */
    public void guardar(Circuito circuito) {
        circuitos.put(clave(circuito.getNombre()), circuito);
    }

    /**
     * Busca un circuito por nombre exacto.
     * @param nombre nombre del circuito
     * @return circuito encontrado
     * @throws ElementoNoEncontradoException si no existe
     */
    public Circuito buscarPorNombre(String nombre) {
        Circuito circuito = circuitos.get(clave(nombre));
        if (circuito == null) {
            throw new ElementoNoEncontradoException("No existe el circuito \"" + nombre + "\"");
        }
        return circuito;
    }

    /**
     * @param nombre nombre del circuito
     * @return true si existe
     */
    public boolean existe(String nombre) { return circuitos.containsKey(clave(nombre)); }

    /**
     * Elimina un circuito por nombre.
     * @param nombre nombre del circuito
     * @throws ElementoNoEncontradoException si no existe
     */
    public void eliminar(String nombre) {
        if (circuitos.remove(clave(nombre)) == null) {
            throw new ElementoNoEncontradoException("No se puede eliminar: no existe el circuito \"" + nombre + "\"");
        }
    }

    /** @return todos los circuitos registrados */
    public Collection<Circuito> listar() { return circuitos.values(); }

    /**
     * Búsqueda flexible por nombre o país (coincidencia parcial).
     * @param texto fragmento a buscar
     * @return circuitos cuyo nombre o país contienen el texto
     */
    public List<Circuito> buscar(String texto) {
        String t = texto.toLowerCase();
        return circuitos.values().stream()
                .filter(c -> c.getNombre().toLowerCase().contains(t)
                        || c.getPais().toLowerCase().contains(t))
                .toList();
    }

    private String clave(String nombre) { return nombre.trim().toLowerCase(); }
}
