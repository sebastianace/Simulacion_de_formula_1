package com.f1simulator.repository;

import com.f1simulator.exception.ElementoNoEncontradoException;
import com.f1simulator.model.Piloto;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositorio en memoria de pilotos. Persistencia temporal basada en
 * {@code Map<Integer, Piloto>}: se declara con la interfaz Map (programación
 * orientada a interfaces) y se instancia con HashMap, que ofrece acceso O(1)
 * promedio por clave y garantiza unicidad de IDs.
 * @author Equipo F1 Simulator
 */
public class PilotoRepository {

    /** Clave: id del piloto. HashMap → búsquedas por id en O(1). */
    private final Map<Integer, Piloto> pilotos = new HashMap<>();

    /**
     * Guarda o reemplaza un piloto (upsert idiomático con put).
     * @param piloto piloto a guardar
     */
    public void guardar(Piloto piloto) {
        pilotos.put(piloto.getId(), piloto);
    }

    /**
     * Busca un piloto por id.
     * @param id id del piloto
     * @return piloto encontrado
     * @throws ElementoNoEncontradoException si el id no existe en el mapa
     */
    public Piloto buscarPorId(int id) {
        Piloto piloto = pilotos.get(id);
        if (piloto == null) {
            throw new ElementoNoEncontradoException("No existe un piloto con id " + id);
        }
        return piloto;
    }

    /**
     * @param id id del piloto
     * @return true si el id existe como clave (containsKey → O(1))
     */
    public boolean existe(int id) { return pilotos.containsKey(id); }

    /**
     * Elimina un piloto por id.
     * @param id id del piloto
     * @throws ElementoNoEncontradoException si el id no existe
     */
    public void eliminar(int id) {
        if (pilotos.remove(id) == null) {
            throw new ElementoNoEncontradoException("No se puede eliminar: no existe piloto con id " + id);
        }
    }

    /** @return todos los pilotos (vista values() del mapa) */
    public Collection<Piloto> listar() { return pilotos.values(); }

    /**
     * Búsqueda por nombre (coincidencia parcial, sin distinguir mayúsculas).
     * @param texto fragmento del nombre
     * @return pilotos cuyo nombre contiene el texto
     */
    public List<Piloto> buscarPorNombre(String texto) {
        return pilotos.values().stream()
                .filter(p -> p.getNombre().toLowerCase().contains(texto.toLowerCase()))
                .toList();
    }

    /**
     * Búsqueda por equipo (coincidencia parcial).
     * @param equipo fragmento del nombre del equipo
     * @return pilotos de ese equipo
     */
    public List<Piloto> buscarPorEquipo(String equipo) {
        return pilotos.values().stream()
                .filter(p -> p.getEquipo().toLowerCase().contains(equipo.toLowerCase()))
                .toList();
    }

    /** @return siguiente id disponible (máximo actual + 1) */
    public int siguienteId() {
        return pilotos.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }
}
