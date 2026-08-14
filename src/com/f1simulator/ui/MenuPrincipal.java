package com.f1simulator.ui;

import com.f1simulator.service.ContextoSimulacion;

/**
 * Menú principal de la aplicación: orquesta los submenús por módulo y
 * muestra el estado de la sesión (circuito y vehículo seleccionados).
 * @author Equipo F1 Simulator
 */
public class MenuPrincipal {

    private final LectorConsola lector;
    private final MenuEquiposPilotos menuEquiposPilotos;
    private final MenuVehiculos menuVehiculos;
    private final MenuCircuitos menuCircuitos;
    private final MenuConfiguracion menuConfiguracion;
    private final MenuSimulacion menuSimulacion;
    private final MenuHistorial menuHistorial;
    private final ContextoSimulacion contexto;

    /**
     * @param lector             lector seguro de consola
     * @param menuEquiposPilotos submenú de equipos y pilotos
     * @param menuVehiculos      submenú de vehículos
     * @param menuCircuitos      submenú de circuitos
     * @param menuConfiguracion  submenú de configuración
     * @param menuSimulacion     submenú de simulación
     * @param menuHistorial      submenú de historial
     * @param contexto           estado de la sesión
     */
    public MenuPrincipal(LectorConsola lector, MenuEquiposPilotos menuEquiposPilotos,
                         MenuVehiculos menuVehiculos, MenuCircuitos menuCircuitos,
                         MenuConfiguracion menuConfiguracion, MenuSimulacion menuSimulacion,
                         MenuHistorial menuHistorial, ContextoSimulacion contexto) {
        this.lector = lector;
        this.menuEquiposPilotos = menuEquiposPilotos;
        this.menuVehiculos = menuVehiculos;
        this.menuCircuitos = menuCircuitos;
        this.menuConfiguracion = menuConfiguracion;
        this.menuSimulacion = menuSimulacion;
        this.menuHistorial = menuHistorial;
        this.contexto = contexto;
    }

    /** Bucle principal de la aplicación. */
    public void iniciar() {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║        🏎  SIMULACIÓN DE FÓRMULA 1 — QUALIFYING       ║");
        System.out.println("║   Gestión y clasificación con persistencia en memoria ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        int opcion;
        do {
            System.out.println();
            System.out.println("╔══════════════════════════════════════════════╗");
            System.out.println("║               MENÚ PRINCIPAL                 ║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║ 1. Gestión de equipos y pilotos              ║");
            System.out.println("║ 2. Gestión de vehículos                      ║");
            System.out.println("║ 3. Gestión de circuitos                      ║");
            System.out.println("║ 4. Configuración del vehículo                ║");
            System.out.println("║ 5. Simular sesión de clasificación           ║");
            System.out.println("║ 6. Almacenamiento y datos (historial)        ║");
            System.out.println("║ 0. Salir                                     ║");
            System.out.println("╚══════════════════════════════════════════════╝");
            System.out.printf("Estado: circuito = %s | vehículo = %s%n",
                    contexto.getCircuitoSeleccionado() == null ? "(sin seleccionar)"
                            : contexto.getCircuitoSeleccionado().getNombre(),
                    contexto.getVehiculoSeleccionado() == null ? "(sin seleccionar)"
                            : contexto.getVehiculoSeleccionado().getModelo());
            opcion = lector.leerEntero("Opción: ", 0, 6);
            switch (opcion) {
                case 1 -> menuEquiposPilotos.mostrar();
                case 2 -> menuVehiculos.mostrar();
                case 3 -> menuCircuitos.mostrar();
                case 4 -> menuConfiguracion.mostrar();
                case 5 -> menuSimulacion.mostrar();
                case 6 -> menuHistorial.mostrar();
                default -> { }
            }
        } while (opcion != 0);
        System.out.println("\n¡Gracias por usar el simulador! Bandera a cuadros. 🏁");
    }
}
