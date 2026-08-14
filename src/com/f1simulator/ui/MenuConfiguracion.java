package com.f1simulator.ui;

import com.f1simulator.model.CargaAerodinamica;
import com.f1simulator.model.ConfiguracionVehiculo;
import com.f1simulator.model.EstrategiaCombustible;
import com.f1simulator.model.ModoConduccion;
import com.f1simulator.model.PresionNeumaticos;
import com.f1simulator.service.ConfiguradorVehiculo;
import com.f1simulator.service.ContextoSimulacion;

import java.util.Optional;

/**
 * Submenú de Configuración del Vehículo (HU-16 a HU-20): modo de
 * conducción, carga aerodinámica, presión, estrategia de combustible y
 * reutilización de la última configuración guardada.
 * @author Equipo F1 Simulator
 */
public class MenuConfiguracion {

    private final LectorConsola lector;
    private final ConfiguradorVehiculo configurador;
    private final ContextoSimulacion contexto;

    /**
     * @param lector       lector seguro de consola
     * @param configurador servicio de configuración
     * @param contexto     estado de la sesión
     */
    public MenuConfiguracion(LectorConsola lector, ConfiguradorVehiculo configurador,
                             ContextoSimulacion contexto) {
        this.lector = lector;
        this.configurador = configurador;
        this.contexto = contexto;
    }

    /** Bucle del submenú. */
    public void mostrar() {
        if (contexto.getVehiculoSeleccionado() == null) {
            System.out.println("  ⚠ Primero seleccione un vehículo en el menú de Vehículos (opción 5).");
            return;
        }
        System.out.println("\nVehículo a configurar: " + contexto.getVehiculoSeleccionado().getModelo());

        // Ofrecer "usar última configuración" si existe (HU-20)
        Optional<ConfiguracionVehiculo> ultima = configurador.ultimaConfiguracion();
        if (ultima.isPresent()) {
            System.out.println("Última configuración guardada → " + ultima.get());
            int usar = lector.leerEntero("¿Usar la última configuración? 1) Sí  2) No, crear nueva: ", 1, 2);
            if (usar == 1) {
                configurador.usarUltimaConfiguracion();
                System.out.println("  ✔ Configuración reutilizada y activa para la simulación.");
                return;
            }
        }

        ModoConduccion modo = lector.elegirOpcion("Modo de conducción:", ModoConduccion.values());
        CargaAerodinamica aero = lector.elegirOpcion("Carga aerodinámica:", CargaAerodinamica.values());
        PresionNeumaticos presion = lector.elegirOpcion("Presión de neumáticos:", PresionNeumaticos.values());
        EstrategiaCombustible combustible = lector.elegirOpcion("Estrategia de combustible:", EstrategiaCombustible.values());

        ConfiguracionVehiculo configuracion = configurador.configurar(modo, aero, presion, combustible);
        System.out.println("  ✔ Configuración activa y guardada automáticamente: " + configuracion);
    }
}
