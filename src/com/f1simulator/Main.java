package com.f1simulator;

import com.f1simulator.repository.AsignacionRepository;
import com.f1simulator.repository.CircuitoRepository;
import com.f1simulator.repository.ConfiguracionRepository;
import com.f1simulator.repository.EquipoRepository;
import com.f1simulator.repository.HistorialRepository;
import com.f1simulator.repository.PilotoRepository;
import com.f1simulator.service.ConfiguradorVehiculo;
import com.f1simulator.service.ContextoSimulacion;
import com.f1simulator.service.GestionCircuitos;
import com.f1simulator.service.GestionEquipos;
import com.f1simulator.service.GestionPilotos;
import com.f1simulator.service.GestionVehiculos;
import com.f1simulator.service.HistorialService;
import com.f1simulator.service.SimuladorClasificacion;
import com.f1simulator.ui.LectorConsola;
import com.f1simulator.ui.MenuCircuitos;
import com.f1simulator.ui.MenuConfiguracion;
import com.f1simulator.ui.MenuEquiposPilotos;
import com.f1simulator.ui.MenuHistorial;
import com.f1simulator.ui.MenuPrincipal;
import com.f1simulator.ui.MenuSimulacion;
import com.f1simulator.ui.MenuVehiculos;
import com.f1simulator.repository.VehiculoRepository;
import com.f1simulator.util.DataSeeder;

import java.util.Scanner;

/**
 * Punto de entrada de la Simulación de Fórmula 1. Ensambla manualmente las
 * capas (repositorios → servicios → UI), precarga los datos oficiales y
 * lanza el menú principal. El try-catch global garantiza que el programa
 * nunca termina con una traza sin controlar.
 * @author Equipo F1 Simulator
 */
public final class Main {

    private Main() { }

    /**
     * Arranque de la aplicación.
     * @param args sin uso
     */
    public static void main(String[] args) {
        // Capa de persistencia temporal en memoria (Map/HashMap)
        PilotoRepository pilotoRepository = new PilotoRepository();
        EquipoRepository equipoRepository = new EquipoRepository();
        CircuitoRepository circuitoRepository = new CircuitoRepository();
        VehiculoRepository vehiculoRepository = new VehiculoRepository();
        AsignacionRepository asignacionRepository = new AsignacionRepository();
        HistorialRepository historialRepository = new HistorialRepository();
        ConfiguracionRepository configuracionRepository = new ConfiguracionRepository();

        // Datos oficiales precargados
        DataSeeder.cargar(pilotoRepository, equipoRepository, circuitoRepository,
                vehiculoRepository, asignacionRepository);

        // Capa de servicios
        ContextoSimulacion contexto = new ContextoSimulacion();
        GestionEquipos gestionEquipos = new GestionEquipos(equipoRepository, pilotoRepository);
        GestionPilotos gestionPilotos = new GestionPilotos(pilotoRepository, equipoRepository, asignacionRepository);
        GestionCircuitos gestionCircuitos = new GestionCircuitos(circuitoRepository, pilotoRepository);
        GestionVehiculos gestionVehiculos = new GestionVehiculos(vehiculoRepository, pilotoRepository, asignacionRepository);
        ConfiguradorVehiculo configurador = new ConfiguradorVehiculo(configuracionRepository, contexto);
        SimuladorClasificacion simulador = new SimuladorClasificacion(pilotoRepository, vehiculoRepository,
                asignacionRepository, historialRepository, gestionCircuitos, contexto);
        HistorialService historialService = new HistorialService(historialRepository,
                configuracionRepository, pilotoRepository);

        // Capa de presentación
        try (Scanner scanner = new Scanner(System.in)) {
            LectorConsola lector = new LectorConsola(scanner);
            MenuPrincipal menu = new MenuPrincipal(lector,
                    new MenuEquiposPilotos(lector, gestionEquipos, gestionPilotos),
                    new MenuVehiculos(lector, gestionVehiculos, contexto),
                    new MenuCircuitos(lector, gestionCircuitos, contexto),
                    new MenuConfiguracion(lector, configurador, contexto),
                    new MenuSimulacion(lector, simulador, contexto),
                    new MenuHistorial(lector, historialService),
                    contexto);
            menu.iniciar();
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        }
    }
}
