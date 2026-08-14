package com.f1simulator.service;

import com.f1simulator.model.Circuito;
import com.f1simulator.model.ConfiguracionVehiculo;
import com.f1simulator.model.Vehiculo;

/**
 * Estado compartido de la sesión de usuario: circuito seleccionado (HU-15),
 * vehículo seleccionado (HU-9) y configuración activa (HU-16 a HU-19).
 * @author Equipo F1 Simulator
 */
public class ContextoSimulacion {

    private Circuito circuitoSeleccionado;
    private Vehiculo vehiculoSeleccionado;
    private ConfiguracionVehiculo configuracionActiva;

    public Circuito getCircuitoSeleccionado() { return circuitoSeleccionado; }
    public Vehiculo getVehiculoSeleccionado() { return vehiculoSeleccionado; }
    public ConfiguracionVehiculo getConfiguracionActiva() { return configuracionActiva; }

    public void setCircuitoSeleccionado(Circuito circuito) { this.circuitoSeleccionado = circuito; }
    public void setVehiculoSeleccionado(Vehiculo vehiculo) { this.vehiculoSeleccionado = vehiculo; }
    public void setConfiguracionActiva(ConfiguracionVehiculo configuracion) { this.configuracionActiva = configuracion; }

    /** @return true si hay circuito y vehículo listos para simular */
    public boolean listoParaSimular() {
        return circuitoSeleccionado != null && vehiculoSeleccionado != null;
    }
}
