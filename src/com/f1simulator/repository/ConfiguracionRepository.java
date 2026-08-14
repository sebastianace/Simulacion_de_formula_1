package com.f1simulator.repository;

import com.f1simulator.model.ConfiguracionVehiculo;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Historial de configuraciones previas por piloto/usuario:
 * {@code Map<Integer, ConfiguracionVehiculo>} donde la clave es el id del
 * piloto. Permite ofrecer "usar última configuración" en futuras sesiones.
 * @author Equipo F1 Simulator
 */
public class ConfiguracionRepository {

    private final Map<Integer, ConfiguracionVehiculo> configuraciones = new HashMap<>();

    /**
     * Guarda (o reemplaza) la última configuración usada por un piloto.
     * @param idPiloto      id del piloto
     * @param configuracion configuración a persistir
     */
    public void guardar(int idPiloto, ConfiguracionVehiculo configuracion) {
        configuraciones.put(idPiloto, configuracion);
    }

    /**
     * Última configuración guardada de un piloto.
     * @param idPiloto id del piloto
     * @return configuración previa (Optional vacío si nunca configuró)
     */
    public Optional<ConfiguracionVehiculo> ultimaDe(int idPiloto) {
        return Optional.ofNullable(configuraciones.get(idPiloto));
    }

    /** @return mapa completo id piloto → última configuración */
    public Map<Integer, ConfiguracionVehiculo> todas() { return configuraciones; }
}
