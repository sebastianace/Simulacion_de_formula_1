package com.f1simulator.ui;

import com.f1simulator.model.ResultadoClasificacion;
import com.f1simulator.service.HistorialService;
import com.f1simulator.util.FormateadorTiempo;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Submenú de Almacenamiento y Datos (HU-25 a HU-27): historial de
 * clasificaciones, configuraciones previas y comparación entre sesiones.
 * @author Equipo F1 Simulator
 */
public class MenuHistorial {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final LectorConsola lector;
    private final HistorialService historialService;

    /**
     * @param lector           lector seguro de consola
     * @param historialService servicio de consultas de historial
     */
    public MenuHistorial(LectorConsola lector, HistorialService historialService) {
        this.lector = lector;
        this.historialService = historialService;
    }

    /** Bucle del submenú. */
    public void mostrar() {
        int opcion;
        do {
            System.out.println();
            System.out.println("╔══════════════════════════════════════════════╗");
            System.out.println("║          ALMACENAMIENTO Y DATOS              ║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║ 1. Historial de clasificaciones por circuito ║");
            System.out.println("║ 2. Historial de configuraciones previas      ║");
            System.out.println("║ 3. Comparar sesiones del mismo circuito      ║");
            System.out.println("║ 0. Volver                                    ║");
            System.out.println("╚══════════════════════════════════════════════╝");
            opcion = lector.leerEntero("Opción: ", 0, 3);
            try {
                switch (opcion) {
                    case 1 -> historialCircuito();
                    case 2 -> System.out.println("\n── CONFIGURACIONES PREVIAS ──\n"
                            + historialService.resumenConfiguraciones());
                    case 3 -> compararSesiones();
                    default -> { }
                }
            } catch (RuntimeException e) {
                System.out.println("  ✘ " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void historialCircuito() {
        String circuito = lector.leerTextoObligatorio("Nombre del circuito: ");
        List<ResultadoClasificacion> sesiones = historialService.sesionesDe(circuito);
        if (sesiones.isEmpty()) {
            System.out.println("  Aún no hay sesiones registradas en \"" + circuito + "\".");
            return;
        }
        int numero = 1;
        for (ResultadoClasificacion sesion : sesiones) {
            System.out.printf("%n── Sesión %d | %s | Clima: %s ──%n", numero++,
                    sesion.getFecha().format(FORMATO_FECHA), sesion.getClima().getEtiqueta());
            sesion.getTabla().stream().limit(3).forEach(r ->
                    System.out.printf("  P%d %-22s %s%n", r.getPosicion(), r.getNombrePiloto(),
                            FormateadorTiempo.formatear(r.getTiempoSegundos())));
        }
    }

    private void compararSesiones() {
        String circuito = lector.leerTextoObligatorio("Nombre del circuito: ");
        System.out.println();
        System.out.println(historialService.compararSesiones(circuito));
    }
}
