package com.f1simulator.service;

import com.f1simulator.exception.ElementoNoEncontradoException;
import com.f1simulator.model.Piloto;
import com.f1simulator.model.Rol;
import com.f1simulator.repository.AsignacionRepository;
import com.f1simulator.repository.EquipoRepository;
import com.f1simulator.repository.PilotoRepository;

import java.util.Collection;
import java.util.List;

/**
 * Casos de uso de pilotos: CRUD, consultas y búsqueda (HU-1, HU-2, HU-4).
 * @author Equipo F1 Simulator
 */
public class GestionPilotos {

    private final PilotoRepository pilotoRepository;
    private final EquipoRepository equipoRepository;
    private final AsignacionRepository asignacionRepository;

    /**
     * @param pilotoRepository     repositorio de pilotos
     * @param equipoRepository     repositorio de equipos (validación de pertenencia)
     * @param asignacionRepository asignaciones piloto → vehículo
     */
    public GestionPilotos(PilotoRepository pilotoRepository,
                          EquipoRepository equipoRepository,
                          AsignacionRepository asignacionRepository) {
        this.pilotoRepository = pilotoRepository;
        this.equipoRepository = equipoRepository;
        this.asignacionRepository = asignacionRepository;
    }

    /**
     * Registra un piloto y lo vincula a su equipo.
     * @param nombre      nombre completo
     * @param equipo      escudería (debe existir)
     * @param rol         rol en el equipo
     * @param habilidad   habilidad 0-100
     * @param experiencia temporadas en F1
     * @param agresividad agresividad 0-100
     * @return piloto creado
     * @throws ElementoNoEncontradoException si el equipo no existe
     */
    public Piloto registrar(String nombre, String equipo, Rol rol,
                            int habilidad, int experiencia, int agresividad) {
        var equipoObj = equipoRepository.buscarPorNombre(equipo);
        Piloto piloto = new Piloto(pilotoRepository.siguienteId(), nombre,
                equipoObj.getNombre(), rol, habilidad, experiencia, agresividad);
        pilotoRepository.guardar(piloto);
        equipoObj.agregarPiloto(piloto.getId());
        return piloto;
    }

    /**
     * Edita los datos de un piloto existente.
     * @param id          id del piloto
     * @param nombre      nuevo nombre (vacío = conservar)
     * @param habilidad   nueva habilidad (-1 = conservar)
     * @param experiencia nueva experiencia (-1 = conservar)
     * @param agresividad nueva agresividad (-1 = conservar)
     * @return piloto actualizado
     * @throws ElementoNoEncontradoException si el piloto no existe
     */
    public Piloto editar(int id, String nombre, int habilidad, int experiencia, int agresividad) {
        Piloto piloto = pilotoRepository.buscarPorId(id);
        if (nombre != null && !nombre.isBlank()) piloto.setNombre(nombre);
        if (habilidad >= 0) piloto.setHabilidad(habilidad);
        if (experiencia >= 0) piloto.setExperiencia(experiencia);
        if (agresividad >= 0) piloto.setAgresividad(agresividad);
        return piloto;
    }

    /**
     * Elimina un piloto, lo desvincula de su equipo y borra su asignación
     * de vehículo para no dejar referencias colgantes en los HashMap.
     * @param id id del piloto
     * @throws ElementoNoEncontradoException si el piloto no existe
     */
    public void eliminar(int id) {
        Piloto piloto = pilotoRepository.buscarPorId(id);
        if (equipoRepository.existe(piloto.getEquipo())) {
            equipoRepository.buscarPorNombre(piloto.getEquipo()).quitarPiloto(id);
        }
        asignacionRepository.eliminar(id);
        pilotoRepository.eliminar(id);
    }

    /**
     * Busca un piloto por id.
     * @param id id del piloto
     * @return piloto encontrado
     * @throws ElementoNoEncontradoException si no existe
     */
    public Piloto buscarPorId(int id) { return pilotoRepository.buscarPorId(id); }

    /** @return todos los pilotos */
    public Collection<Piloto> listar() { return pilotoRepository.listar(); }

    /**
     * Búsqueda por nombre o equipo (HU-4).
     * @param texto     fragmento a buscar
     * @param porEquipo true = buscar por equipo, false = por nombre
     * @return pilotos coincidentes
     */
    public List<Piloto> buscar(String texto, boolean porEquipo) {
        return porEquipo ? pilotoRepository.buscarPorEquipo(texto)
                         : pilotoRepository.buscarPorNombre(texto);
    }
}
