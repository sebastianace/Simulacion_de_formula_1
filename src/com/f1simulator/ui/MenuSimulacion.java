package com.f1simulator.ui;

import com.f1simulator.model.Clima;
import com.f1simulator.model.RegistroTiempo;
import com.f1simulator.model.ResultadoClasificacion;
import com.f1simulator.service.ContextoSimulacion;
import com.f1simulator.service.SimuladorClasificacion;
import com.f1simulator.util.FormateadorTiempo;

/**
 * Submenú de Simulación de Clasificación (HU-21 a HU-24): genera el clima
 * aleatorio, calcula los tiempos de todos los pilotos y muestra la tabla
 * final destacando la pole position.
 * @author Equipo F1 Simulator
 */
public class MenuSimulacion {

    private final LectorConsola lector;
    private final SimuladorClasificacion simulador;
    private final ContextoSimulacion contexto;

    /**
     * @param lector    lector seguro de consola
     * @param simulador motor de simulación
     * @param contexto  estado de la sesión
     */
    public MenuSimulacion(LectorConsola lector, SimuladorClasificacion simulador,
                          ContextoSimulacion contexto) {
        this.lector = lector;
        this.simulador = simulador;
        this.contexto = contexto;
    }

    /** Ejecuta una sesión de clasificación completa. */
    public void mostrar() {
        if (contexto.getCircuitoSeleccionado() == null) {
            System.out.println("  ⚠ Primero seleccione un circuito (menú Circuitos, opción 6).");
            return;
        }
        if (contexto.getVehiculoSeleccionado() == null) {
            System.out.println("  ⚠ Sugerencia: seleccione y configure su vehículo para aplicar su configuración.");
        }

        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.printf("║  SESIÓN DE CLASIFICACIÓN — %-33s ║%n",
                contexto.getCircuitoSeleccionado().getNombre().toUpperCase());
        System.out.println("╚══════════════════════════════════════════════════════════════╝");

        Clima clima = simulador.generarClimaAleatorio();   // HU-21
        System.out.println("Clima generado aleatoriamente para la sesión: " + clima.getEtiqueta());
        if (contexto.getConfiguracionActiva() != null) {
            System.out.println("Configuración aplicada a su vehículo ("
                    + contexto.getVehiculoSeleccionado().getModelo() + "): "
                    + contexto.getConfiguracionActiva());
        }
        lector.leerTexto("Presione ENTER para lanzar la sesión...");

        // La cola de salida a pista (Queue/ArrayDeque) se procesa piloto a
        // piloto; el observador narra cada salida como en una sesión real.
        System.out.println("\n── SALIDA A PISTA (cola FIFO del pit lane) ──");
        ResultadoClasificacion resultado = simulador.simular(clima,
                (piloto, tiempo, pendientes) -> System.out.printf(
                        "  → %-22s (%-13s) marca %s   [%2d en pit lane]%n",
                        piloto.getNombre(), piloto.getEquipo(),
                        FormateadorTiempo.formatear(tiempo), pendientes));
        imprimirTabla(resultado);
        System.out.println("  ✔ Resultado guardado en el historial del circuito.");
    }

    /** Imprime la tabla de clasificación final con la pole destacada (HU-24). */
    private void imprimirTabla(ResultadoClasificacion resultado) {
        double pole = resultado.getPole().getTiempoSegundos();
        System.out.println();
        System.out.println("┌─────┬────────────────────────┬───────────────┬───────────┬──────────┐");
        System.out.println("│ POS │ PILOTO                 │ EQUIPO        │ TIEMPO    │ DELTA    │");
        System.out.println("├─────┼────────────────────────┼───────────────┼───────────┼──────────┤");
        for (RegistroTiempo registro : resultado.getTabla()) {
            String marca = registro.getPosicion() == 1 ? "🏁 POLE" :
                    FormateadorTiempo.delta(registro.getTiempoSegundos(), pole);
            System.out.printf("│ %3d │ %-22s │ %-13s │ %9s │ %-8s │%n",
                    registro.getPosicion(), registro.getNombrePiloto(), registro.getEquipo(),
                    FormateadorTiempo.formatear(registro.getTiempoSegundos()), marca);
        }
        System.out.println("└─────┴────────────────────────┴───────────────┴───────────┴──────────┘");
        System.out.printf("POLE POSITION: %s (%s) con %s%n",
                resultado.getPole().getNombrePiloto(), resultado.getPole().getEquipo(),
                FormateadorTiempo.formatear(pole));
    }
}
