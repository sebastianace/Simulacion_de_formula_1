package com.f1simulator;

import com.f1simulator.gui.VentanaPrincipal;
import com.f1simulator.repository.AsignacionRepository;
import com.f1simulator.repository.CircuitoRepository;
import com.f1simulator.repository.ConfiguracionRepository;
import com.f1simulator.repository.EquipoRepository;
import com.f1simulator.repository.HistorialRepository;
import com.f1simulator.repository.PilotoRepository;
import com.f1simulator.repository.VehiculoRepository;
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
import com.f1simulator.util.DataSeeder;

import java.util.Scanner;

/**
 * Punto de entrada de la Simulación de Fórmula 1. Ensambla manualmente las
 * capas (repositorios -> servicios -> presentación), precarga los datos
 * oficiales y lanza la interfaz elegida.
 *
 * <p>Por defecto arranca la <b>interfaz gráfica</b> (Swing). Con el
 * argumento {@code --consola} usa la interfaz de texto original. Ambas
 * comparten exactamente los mismos servicios: la lógica de negocio es la
 * misma y solo cambia la capa de presentación, lo que evidencia el valor
 * de la arquitectura en capas.</p>
 * @author Equipo F1 Simulator
 */
public final class Main {

    private Main() { }

    /** Contenedor de servicios ya ensamblados y listos para cualquier interfaz. */
    private static final class Servicios {
        GestionEquipos gestionEquipos;
        GestionPilotos gestionPilotos;
        GestionCircuitos gestionCircuitos;
        GestionVehiculos gestionVehiculos;
        ConfiguradorVehiculo configurador;
        SimuladorClasificacion simulador;
        HistorialService historialService;
        ContextoSimulacion contexto;
    }

    /**
     * Arranque de la aplicación.
     * @param args {@code --consola} para la interfaz de texto; sin argumentos, interfaz gráfica
     */
    public static void main(String[] args) {
        Servicios s = ensamblar();
        boolean consola = args.length > 0 && args[0].equalsIgnoreCase("--consola");
        if (consola) {
            iniciarConsola(s);
        } else {
            iniciarInterfazGrafica(s);
        }
    }

    /** Construye repositorios y servicios y precarga los datos oficiales. */
    private static Servicios ensamblar() {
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
        Servicios s = new Servicios();
        s.contexto = new ContextoSimulacion();
        s.gestionEquipos = new GestionEquipos(equipoRepository, pilotoRepository);
        s.gestionPilotos = new GestionPilotos(pilotoRepository, equipoRepository, asignacionRepository);
        s.gestionCircuitos = new GestionCircuitos(circuitoRepository, pilotoRepository);
        s.gestionVehiculos = new GestionVehiculos(vehiculoRepository, pilotoRepository, asignacionRepository);
        s.configurador = new ConfiguradorVehiculo(configuracionRepository, s.contexto);
        s.simulador = new SimuladorClasificacion(pilotoRepository, vehiculoRepository,
                asignacionRepository, historialRepository, s.gestionCircuitos, s.contexto);
        s.historialService = new HistorialService(historialRepository,
                configuracionRepository, pilotoRepository);
        return s;
    }

    /** Lanza la interfaz gráfica (Swing) en el hilo de despacho de eventos. */
    private static void iniciarInterfazGrafica(Servicios s) {
        VentanaPrincipal.lanzar(() -> new VentanaPrincipal(
                s.gestionEquipos, s.gestionPilotos, s.gestionVehiculos, s.gestionCircuitos,
                s.configurador, s.simulador, s.historialService, s.contexto));
    }

    /** Lanza la interfaz de consola con menús de texto. */
    private static void iniciarConsola(Servicios s) {
        try (Scanner scanner = new Scanner(System.in)) {
            LectorConsola lector = new LectorConsola(scanner);
            MenuPrincipal menu = new MenuPrincipal(lector,
                    new MenuEquiposPilotos(lector, s.gestionEquipos, s.gestionPilotos),
                    new MenuVehiculos(lector, s.gestionVehiculos, s.contexto),
                    new MenuCircuitos(lector, s.gestionCircuitos, s.contexto),
                    new MenuConfiguracion(lector, s.configurador, s.contexto),
                    new MenuSimulacion(lector, s.simulador, s.contexto),
                    new MenuHistorial(lector, s.historialService),
                    s.contexto);
            menu.iniciar();
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e.getMessage());
        }
    }
}
