package com.f1simulator.service;

import com.f1simulator.model.CargaAerodinamica;
import com.f1simulator.model.ConfiguracionVehiculo;
import com.f1simulator.model.EstrategiaCombustible;
import com.f1simulator.model.ModoConduccion;
import com.f1simulator.model.PresionNeumaticos;
import com.f1simulator.model.Vehiculo;
import com.f1simulator.repository.ConfiguracionRepository;

import java.util.Optional;

/**
 * Casos de uso de configuración del vehículo (HU-16 a HU-20): crear la
 * configuración de la sesión y guardarla automáticamente en el HashMap de
 * configuraciones para reutilizarla ("usar última configuración").
 * @author Equipo F1 Simulator
 */
public class ConfiguradorVehiculo {

    private final ConfiguracionRepository configuracionRepository;
    private final ContextoSimulacion contexto;

    /**
     * @param configuracionRepository historial de configuraciones por piloto
     * @param contexto                estado de la sesión de usuario
     */
    public ConfiguradorVehiculo(ConfiguracionRepository configuracionRepository,
                                ContextoSimulacion contexto) {
        this.configuracionRepository = configuracionRepository;
        this.contexto = contexto;
    }

    /**
     * Crea la configuración de la sesión, la activa en el contexto y la
     * PERSISTE automáticamente para cada piloto del vehículo seleccionado
     * (HU-20).
     * @param modo        modo de conducción elegido
     * @param aero        carga aerodinámica elegida
     * @param presion     presión de neumáticos elegida
     * @param combustible estrategia de combustible elegida
     * @return configuración creada
     */
    public ConfiguracionVehiculo configurar(ModoConduccion modo, CargaAerodinamica aero,
                                            PresionNeumaticos presion, EstrategiaCombustible combustible) {
        ConfiguracionVehiculo configuracion = new ConfiguracionVehiculo(modo, aero, presion, combustible);
        contexto.setConfiguracionActiva(configuracion);
        Vehiculo vehiculo = contexto.getVehiculoSeleccionado();
        if (vehiculo != null) {
            vehiculo.getIdsPilotosAsignados()
                    .forEach(id -> configuracionRepository.guardar(id, configuracion));
        }
        return configuracion;
    }

    /**
     * Recupera la última configuración guardada del primer piloto del
     * vehículo seleccionado, para ofrecer "usar última configuración".
     * @return configuración previa si existe
     */
    public Optional<ConfiguracionVehiculo> ultimaConfiguracion() {
        Vehiculo vehiculo = contexto.getVehiculoSeleccionado();
        if (vehiculo == null || vehiculo.getIdsPilotosAsignados().isEmpty()) {
            return Optional.empty();
        }
        return configuracionRepository.ultimaDe(vehiculo.getIdsPilotosAsignados().get(0));
    }

    /**
     * Reactiva la última configuración guardada como configuración de sesión.
     * @return configuración reutilizada si existía
     */
    public Optional<ConfiguracionVehiculo> usarUltimaConfiguracion() {
        Optional<ConfiguracionVehiculo> ultima = ultimaConfiguracion();
        ultima.ifPresent(contexto::setConfiguracionActiva);
        return ultima;
    }
}
