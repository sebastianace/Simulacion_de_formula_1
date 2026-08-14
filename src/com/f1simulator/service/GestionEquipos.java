package com.f1simulator.service;

import com.f1simulator.exception.ElementoNoEncontradoException;
import com.f1simulator.model.Equipo;
import com.f1simulator.repository.EquipoRepository;
import com.f1simulator.repository.PilotoRepository;

import java.util.Collection;

/**
 * Casos de uso de equipos: CRUD y consultas (HU-1, HU-3).
 * @author Equipo F1 Simulator
 */
public class GestionEquipos {

    private final EquipoRepository equipoRepository;
    private final PilotoRepository pilotoRepository;

    /**
     * @param equipoRepository repositorio de equipos
     * @param pilotoRepository repositorio de pilotos (para resolver nombres)
     */
    public GestionEquipos(EquipoRepository equipoRepository, PilotoRepository pilotoRepository) {
        this.equipoRepository = equipoRepository;
        this.pilotoRepository = pilotoRepository;
    }

    /**
     * Registra un equipo nuevo.
     * @param nombre nombre del equipo
     * @param pais   país
     * @param motor  proveedor de motor
     * @return equipo creado
     * @throws IllegalArgumentException si ya existe un equipo con ese nombre
     */
    public Equipo registrar(String nombre, String pais, String motor) {
        if (equipoRepository.existe(nombre)) {
            throw new IllegalArgumentException("Ya existe un equipo llamado \"" + nombre + "\"");
        }
        Equipo equipo = new Equipo(nombre, pais, motor);
        equipoRepository.guardar(equipo);
        return equipo;
    }

    /**
     * Edita país y/o motor de un equipo existente.
     * @param nombre nombre del equipo
     * @param pais   nuevo país (null o vacío = conservar)
     * @param motor  nuevo motor (null o vacío = conservar)
     * @return equipo actualizado
     * @throws ElementoNoEncontradoException si el equipo no existe
     */
    public Equipo editar(String nombre, String pais, String motor) {
        Equipo equipo = equipoRepository.buscarPorNombre(nombre);
        if (pais != null && !pais.isBlank()) equipo.setPais(pais);
        if (motor != null && !motor.isBlank()) equipo.setMotor(motor);
        return equipo;
    }

    /**
     * Elimina un equipo (sus pilotos quedan sin equipo activo).
     * @param nombre nombre del equipo
     * @throws ElementoNoEncontradoException si el equipo no existe
     */
    public void eliminar(String nombre) {
        equipoRepository.eliminar(nombre);
    }

    /**
     * Busca un equipo por nombre.
     * @param nombre nombre del equipo
     * @return equipo encontrado
     * @throws ElementoNoEncontradoException si no existe
     */
    public Equipo buscar(String nombre) { return equipoRepository.buscarPorNombre(nombre); }

    /** @return todos los equipos */
    public Collection<Equipo> listar() { return equipoRepository.listar(); }

    /**
     * Describe un equipo con los nombres de sus pilotos resueltos desde el
     * HashMap de pilotos (HU-3).
     * @param equipo equipo a describir
     * @return línea formateada equipo + pilotos
     */
    public String describirConPilotos(Equipo equipo) {
        StringBuilder pilotos = new StringBuilder();
        for (Integer id : equipo.getIdsPilotos()) {
            if (pilotoRepository.existe(id)) {
                if (pilotos.length() > 0) pilotos.append(", ");
                pilotos.append(pilotoRepository.buscarPorId(id).getNombre());
            }
        }
        return String.format("%-14s | País: %-14s | Motor: %-12s | Pilotos: %s",
                equipo.getNombre(), equipo.getPais(), equipo.getMotor(),
                pilotos.length() == 0 ? "(sin pilotos)" : pilotos);
    }
}
