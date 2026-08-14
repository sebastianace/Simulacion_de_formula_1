package com.f1simulator.service;

import com.f1simulator.exception.ElementoNoEncontradoException;
import com.f1simulator.model.Circuito;
import com.f1simulator.model.GanadorTemporada;
import com.f1simulator.repository.CircuitoRepository;
import com.f1simulator.repository.PilotoRepository;
import com.f1simulator.util.Constantes;

import java.util.Collection;
import java.util.List;

/**
 * Casos de uso de circuitos: CRUD, búsqueda, estadísticas, historial de
 * ganadores e impacto del trazado (HU-10 a HU-14).
 * @author Equipo F1 Simulator
 */
public class GestionCircuitos {

    private final CircuitoRepository circuitoRepository;
    private final PilotoRepository pilotoRepository;

    /**
     * @param circuitoRepository repositorio de circuitos
     * @param pilotoRepository   repositorio de pilotos (resolver ganadores)
     */
    public GestionCircuitos(CircuitoRepository circuitoRepository, PilotoRepository pilotoRepository) {
        this.circuitoRepository = circuitoRepository;
        this.pilotoRepository = pilotoRepository;
    }

    /**
     * Registra un circuito nuevo.
     * @param circuito circuito a registrar
     * @throws IllegalArgumentException si ya existe uno con ese nombre
     */
    public void registrar(Circuito circuito) {
        if (circuitoRepository.existe(circuito.getNombre())) {
            throw new IllegalArgumentException("Ya existe el circuito \"" + circuito.getNombre() + "\"");
        }
        circuitoRepository.guardar(circuito);
    }

    /**
     * Edita los datos básicos de un circuito.
     * @param nombre     nombre del circuito a editar
     * @param pais       nuevo país (vacío = conservar)
     * @param longitudKm nueva longitud (<=0 = conservar)
     * @param vueltas    nuevas vueltas (<=0 = conservar)
     * @return circuito actualizado
     * @throws ElementoNoEncontradoException si no existe
     */
    public Circuito editar(String nombre, String pais, double longitudKm, int vueltas) {
        Circuito circuito = circuitoRepository.buscarPorNombre(nombre);
        if (pais != null && !pais.isBlank()) circuito.setPais(pais);
        if (longitudKm > 0) circuito.setLongitudKm(longitudKm);
        if (vueltas > 0) circuito.setVueltas(vueltas);
        return circuito;
    }

    /**
     * Elimina un circuito.
     * @param nombre nombre del circuito
     * @throws ElementoNoEncontradoException si no existe
     */
    public void eliminar(String nombre) { circuitoRepository.eliminar(nombre); }

    /**
     * Busca un circuito por nombre exacto.
     * @param nombre nombre del circuito
     * @return circuito encontrado
     * @throws ElementoNoEncontradoException si no existe
     */
    public Circuito buscarPorNombre(String nombre) { return circuitoRepository.buscarPorNombre(nombre); }

    /**
     * Búsqueda flexible por nombre o país (HU-10).
     * @param texto fragmento a buscar
     * @return circuitos coincidentes
     */
    public List<Circuito> buscar(String texto) { return circuitoRepository.buscar(texto); }

    /** @return todos los circuitos */
    public Collection<Circuito> listar() { return circuitoRepository.listar(); }

    /**
     * Historial de ganadores resolviendo cada id contra el HashMap de
     * pilotos (HU-13).
     * @param circuito circuito consultado
     * @return líneas "temporada → nombre del ganador"
     */
    public List<String> historialGanadores(Circuito circuito) {
        return circuito.getGanadores().stream()
                .map(this::describirGanador)
                .toList();
    }

    private String describirGanador(GanadorTemporada g) {
        String nombre = pilotoRepository.existe(g.getIdPiloto())
                ? pilotoRepository.buscarPorId(g.getIdPiloto()).getNombre()
                : "Piloto id " + g.getIdPiloto() + " (retirado)";
        return String.format("  %d → %s", g.getTemporada(), nombre);
    }

    /**
     * Factor del trazado usado en la fórmula del tiempo de vuelta (HU-14 y
     * HU-22): aproxima cuánto ralentizan las curvas según la longitud.
     * @param circuito circuito evaluado
     * @return multiplicador de tiempo del trazado
     */
    public double factorTrazado(Circuito circuito) {
        if (circuito.getLongitudKm() < Constantes.LIMITE_CIRCUITO_CALLEJERO_KM) {
            return Constantes.FACTOR_TRAZADO_CALLEJERO;
        }
        if (circuito.getLongitudKm() > Constantes.LIMITE_CIRCUITO_RAPIDO_KM) {
            return Constantes.FACTOR_TRAZADO_RAPIDO;
        }
        return Constantes.FACTOR_TRAZADO_MEDIO;
    }

    /**
     * Explica el impacto del circuito sobre desgaste de neumáticos y
     * consumo de combustible (HU-14).
     * @param circuito circuito evaluado
     * @return texto explicativo con los factores aplicables
     */
    public String explicarImpacto(Circuito circuito) {
        String tipo;
        double desgaste;
        double consumo;
        if (circuito.getLongitudKm() < Constantes.LIMITE_CIRCUITO_CALLEJERO_KM) {
            tipo = "CALLEJERO / REVIRADO (muchas curvas por km)";
            desgaste = Constantes.DESGASTE_CALLEJERO;
            consumo = Constantes.CONSUMO_CALLEJERO;
        } else if (circuito.getLongitudKm() > Constantes.LIMITE_CIRCUITO_RAPIDO_KM) {
            tipo = "RÁPIDO / FLUIDO (rectas largas)";
            desgaste = Constantes.DESGASTE_RAPIDO;
            consumo = Constantes.CONSUMO_RAPIDO;
        } else {
            tipo = "EQUILIBRADO (mezcla de rectas y curvas)";
            desgaste = Constantes.DESGASTE_MEDIO;
            consumo = Constantes.CONSUMO_MEDIO;
        }
        return String.format(
                "Tipo de trazado: %s%n" +
                "  · Desgaste de neumáticos: x%.2f sobre el valor base del vehículo%n" +
                "  · Consumo de combustible: x%.2f sobre el valor base del vehículo%n" +
                "  · Factor de trazado en el tiempo de vuelta: x%.2f",
                tipo, desgaste, consumo, factorTrazado(circuito));
    }
}
