package com.f1simulator.repository;

import com.f1simulator.exception.ElementoNoEncontradoException;
import com.f1simulator.model.Vehiculo;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Repositorio en memoria de vehículos: {@code Map<String, Vehiculo>} con el
 * modelo del monoplaza como clave única.
 * @author Equipo F1 Simulator
 */
public class VehiculoRepository {

    private final Map<String, Vehiculo> vehiculos = new HashMap<>();

    /**
     * Guarda o reemplaza un vehículo.
     * @param vehiculo vehículo a guardar
     */
    public void guardar(Vehiculo vehiculo) {
        vehiculos.put(clave(vehiculo.getModelo()), vehiculo);
    }

    /**
     * Busca un vehículo por modelo.
     * @param modelo modelo del vehículo
     * @return vehículo encontrado
     * @throws ElementoNoEncontradoException si no existe
     */
    public Vehiculo buscarPorModelo(String modelo) {
        Vehiculo vehiculo = vehiculos.get(clave(modelo));
        if (vehiculo == null) {
            throw new ElementoNoEncontradoException("No existe el vehículo \"" + modelo + "\"");
        }
        return vehiculo;
    }

    /**
     * Busca el vehículo de un equipo, si existe.
     * @param equipo nombre del equipo
     * @return vehículo del equipo (Optional vacío si no tiene)
     */
    public Optional<Vehiculo> buscarPorEquipo(String equipo) {
        return vehiculos.values().stream()
                .filter(v -> v.getEquipo().equalsIgnoreCase(equipo))
                .findFirst();
    }

    /**
     * @param modelo modelo del vehículo
     * @return true si existe
     */
    public boolean existe(String modelo) { return vehiculos.containsKey(clave(modelo)); }

    /**
     * Elimina un vehículo por modelo.
     * @param modelo modelo del vehículo
     * @throws ElementoNoEncontradoException si no existe
     */
    public void eliminar(String modelo) {
        if (vehiculos.remove(clave(modelo)) == null) {
            throw new ElementoNoEncontradoException("No se puede eliminar: no existe el vehículo \"" + modelo + "\"");
        }
    }

    /** @return todos los vehículos registrados */
    public Collection<Vehiculo> listar() { return vehiculos.values(); }

    private String clave(String modelo) { return modelo.trim().toLowerCase(); }
}
