package com.f1simulator.service;

import com.f1simulator.model.ConfiguracionVehiculo;
import com.f1simulator.model.ResultadoClasificacion;
import com.f1simulator.repository.ConfiguracionRepository;
import com.f1simulator.repository.HistorialRepository;
import com.f1simulator.repository.PilotoRepository;
import com.f1simulator.util.FormateadorTiempo;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Consultas sobre los datos persistidos en memoria (HU-25 a HU-27):
 * historial de sesiones por circuito, configuraciones previas y comparación
 * de progreso entre sesiones del mismo circuito.
 * @author Equipo F1 Simulator
 */
public class HistorialService {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final HistorialRepository historialRepository;
    private final ConfiguracionRepository configuracionRepository;
    private final PilotoRepository pilotoRepository;

    /**
     * @param historialRepository     historial de sesiones por circuito
     * @param configuracionRepository historial de configuraciones por piloto
     * @param pilotoRepository        repositorio de pilotos (resolver nombres)
     */
    public HistorialService(HistorialRepository historialRepository,
                            ConfiguracionRepository configuracionRepository,
                            PilotoRepository pilotoRepository) {
        this.historialRepository = historialRepository;
        this.configuracionRepository = configuracionRepository;
        this.pilotoRepository = pilotoRepository;
    }

    /**
     * Sesiones guardadas de un circuito (HU-25).
     * @param circuito nombre del circuito
     * @return sesiones registradas (vacío si no hay)
     */
    public List<ResultadoClasificacion> sesionesDe(String circuito) {
        return historialRepository.porCircuito(circuito);
    }

    /**
     * Resumen del historial de configuraciones previas (HU-26). Recorrido
     * idiomático del Map con forEach sobre sus entradas.
     * @return texto con piloto → última configuración
     */
    public String resumenConfiguraciones() {
        Map<Integer, ConfiguracionVehiculo> todas = configuracionRepository.todas();
        if (todas.isEmpty()) {
            return "Aún no se ha guardado ninguna configuración.";
        }
        StringBuilder sb = new StringBuilder();
        todas.forEach((idPiloto, configuracion) -> {
            String nombre = pilotoRepository.existe(idPiloto)
                    ? pilotoRepository.buscarPorId(idPiloto).getNombre()
                    : "Piloto id " + idPiloto;
            sb.append(String.format("  %-22s → %s%n", nombre, configuracion));
        });
        return sb.toString();
    }

    /**
     * Compara las poles de todas las sesiones de un circuito para analizar
     * el progreso (HU-27).
     * @param circuito nombre del circuito
     * @return tabla de sesiones con delta respecto a la sesión anterior
     */
    public String compararSesiones(String circuito) {
        List<ResultadoClasificacion> sesiones = historialRepository.porCircuito(circuito);
        if (sesiones.size() < 2) {
            return "Se necesitan al menos 2 sesiones en \"" + circuito + "\" para comparar (hay "
                    + sesiones.size() + ").";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-4s %-21s %-11s %-22s %-11s %s%n",
                "Nº", "Fecha", "Clima", "Pole", "Tiempo", "Δ vs anterior"));
        Double anterior = null;
        int numero = 1;
        for (ResultadoClasificacion sesion : sesiones) {
            double pole = sesion.getPole().getTiempoSegundos();
            String delta = (anterior == null) ? "—" : FormateadorTiempo.delta(pole, anterior) + " s";
            sb.append(String.format("%-4d %-21s %-11s %-22s %-11s %s%n",
                    numero++, sesion.getFecha().format(FORMATO_FECHA), sesion.getClima().getEtiqueta(),
                    sesion.getPole().getNombrePiloto(),
                    FormateadorTiempo.formatear(pole), delta));
            anterior = pole;
        }
        return sb.toString();
    }
}
