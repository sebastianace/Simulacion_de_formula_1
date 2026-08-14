package com.f1simulator.ui;

import com.f1simulator.model.Circuito;
import com.f1simulator.model.Clima;
import com.f1simulator.service.ContextoSimulacion;
import com.f1simulator.service.GestionCircuitos;

import java.util.List;

/**
 * Submenú de Gestión de Circuitos (HU-10 a HU-15).
 * @author Equipo F1 Simulator
 */
public class MenuCircuitos {

    private final LectorConsola lector;
    private final GestionCircuitos gestionCircuitos;
    private final ContextoSimulacion contexto;

    /**
     * @param lector           lector seguro de consola
     * @param gestionCircuitos servicio de circuitos
     * @param contexto         estado de la sesión (selección de circuito)
     */
    public MenuCircuitos(LectorConsola lector, GestionCircuitos gestionCircuitos,
                         ContextoSimulacion contexto) {
        this.lector = lector;
        this.gestionCircuitos = gestionCircuitos;
        this.contexto = contexto;
    }

    /** Bucle del submenú. */
    public void mostrar() {
        int opcion;
        do {
            System.out.println();
            System.out.println("╔══════════════════════════════════════════════╗");
            System.out.println("║           GESTIÓN DE CIRCUITOS               ║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║ 1. Listar circuitos (con clima promedio)     ║");
            System.out.println("║ 2. Buscar por nombre o país                  ║");
            System.out.println("║ 3. Estadísticas de un circuito               ║");
            System.out.println("║ 4. Historial de ganadores por temporada      ║");
            System.out.println("║ 5. Impacto del circuito (desgaste/consumo)   ║");
            System.out.println("║ 6. Seleccionar circuito para la simulación   ║");
            System.out.println("║ 7. Registrar circuito                        ║");
            System.out.println("║ 8. Editar circuito                           ║");
            System.out.println("║ 9. Eliminar circuito                         ║");
            System.out.println("║ 0. Volver                                    ║");
            System.out.println("╚══════════════════════════════════════════════╝");
            opcion = lector.leerEntero("Opción: ", 0, 9);
            try {
                switch (opcion) {
                    case 1 -> gestionCircuitos.listar().forEach(System.out::println);
                    case 2 -> buscar();
                    case 3 -> estadisticas();
                    case 4 -> ganadores();
                    case 5 -> impacto();
                    case 6 -> seleccionar();
                    case 7 -> registrar();
                    case 8 -> editar();
                    case 9 -> eliminar();
                    default -> { }
                }
            } catch (RuntimeException e) {
                System.out.println("  ✘ " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void buscar() {
        String texto = lector.leerTextoObligatorio("Nombre o país a buscar: ");
        List<Circuito> resultados = gestionCircuitos.buscar(texto);
        if (resultados.isEmpty()) {
            System.out.println("  Sin coincidencias para \"" + texto + "\".");
        } else {
            resultados.forEach(System.out::println);
        }
    }

    private void estadisticas() {
        Circuito circuito = pedirCircuito();
        System.out.println("\n── ESTADÍSTICAS: " + circuito.getNombre().toUpperCase() + " ──");
        System.out.printf("País: %s%n", circuito.getPais());
        System.out.printf("Longitud: %.3f km | Vueltas de carrera: %d | Distancia total: %.1f km%n",
                circuito.getLongitudKm(), circuito.getVueltas(),
                circuito.getLongitudKm() * circuito.getVueltas());
        System.out.printf("Descripción: %s%n", circuito.getDescripcion());
        System.out.printf("Récord de vuelta: %s%n",
                circuito.getRecordVuelta() != null ? circuito.getRecordVuelta() : "Sin registrar");
        System.out.printf("Clima promedio: %s%n", circuito.getClimaPromedio().getEtiqueta());
    }

    private void ganadores() {
        Circuito circuito = pedirCircuito();
        System.out.println("\n── GANADORES EN " + circuito.getNombre().toUpperCase() + " ──");
        List<String> historial = gestionCircuitos.historialGanadores(circuito);
        if (historial.isEmpty()) {
            System.out.println("  Sin ganadores registrados.");
        } else {
            historial.forEach(System.out::println);
        }
    }

    private void impacto() {
        Circuito circuito = pedirCircuito();
        System.out.println("\n── IMPACTO DEL CIRCUITO: " + circuito.getNombre().toUpperCase() + " ──");
        System.out.println(gestionCircuitos.explicarImpacto(circuito));
    }

    private void seleccionar() {
        Circuito circuito = pedirCircuito();
        contexto.setCircuitoSeleccionado(circuito);
        System.out.println("  ✔ Circuito seleccionado: " + circuito.getNombre());
    }

    private void registrar() {
        String nombre = lector.leerTextoObligatorio("Nombre del circuito: ");
        String pais = lector.leerTextoObligatorio("País: ");
        double longitud = lector.leerDoubleOpcional("Longitud en km (vacío = 5.0): ", 5.0);
        int vueltas = lector.leerEntero("Vueltas de carrera (1-100): ", 1, 100);
        Circuito circuito = new Circuito(nombre, pais, longitud, vueltas);
        circuito.setClimaPromedio(lector.elegirOpcion("Clima promedio:", Clima.values()));
        gestionCircuitos.registrar(circuito);
        System.out.println("  ✔ Circuito registrado: " + nombre);
    }

    private void editar() {
        String nombre = lector.leerTextoObligatorio("Circuito a editar: ");
        String pais = lector.leerTexto("Nuevo país (vacío = conservar): ");
        double longitud = lector.leerDoubleOpcional("Nueva longitud km (vacío = conservar): ", -1);
        int vueltas = lector.leerEnteroOpcional("Nuevas vueltas (vacío = conservar): ", -1);
        System.out.println("  ✔ Actualizado: " + gestionCircuitos.editar(nombre, pais, longitud, vueltas));
    }

    private void eliminar() {
        String nombre = lector.leerTextoObligatorio("Circuito a eliminar: ");
        gestionCircuitos.eliminar(nombre);
        System.out.println("  ✔ Circuito eliminado.");
    }

    private Circuito pedirCircuito() {
        return gestionCircuitos.buscarPorNombre(lector.leerTextoObligatorio("Nombre del circuito: "));
    }
}
