package com.f1simulator.ui;

import com.f1simulator.model.Equipo;
import com.f1simulator.model.Piloto;
import com.f1simulator.model.Rol;
import com.f1simulator.service.GestionEquipos;
import com.f1simulator.service.GestionPilotos;

import java.util.List;

/**
 * Submenú de Gestión de Equipos y Pilotos (HU-1 a HU-4).
 * @author Equipo F1 Simulator
 */
public class MenuEquiposPilotos {

    private final LectorConsola lector;
    private final GestionEquipos gestionEquipos;
    private final GestionPilotos gestionPilotos;

    /**
     * @param lector         lector seguro de consola
     * @param gestionEquipos servicio de equipos
     * @param gestionPilotos servicio de pilotos
     */
    public MenuEquiposPilotos(LectorConsola lector, GestionEquipos gestionEquipos,
                              GestionPilotos gestionPilotos) {
        this.lector = lector;
        this.gestionEquipos = gestionEquipos;
        this.gestionPilotos = gestionPilotos;
    }

    /** Bucle del submenú hasta que el usuario vuelva al menú principal. */
    public void mostrar() {
        int opcion;
        do {
            System.out.println();
            System.out.println("╔══════════════════════════════════════════════╗");
            System.out.println("║       GESTIÓN DE EQUIPOS Y PILOTOS           ║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║ 1. Listar pilotos (equipo, rol, estadísticas)║");
            System.out.println("║ 2. Listar equipos (motor y pilotos)          ║");
            System.out.println("║ 3. Buscar pilotos por nombre o equipo        ║");
            System.out.println("║ 4. Registrar equipo                          ║");
            System.out.println("║ 5. Registrar piloto                          ║");
            System.out.println("║ 6. Editar piloto                             ║");
            System.out.println("║ 7. Editar equipo                             ║");
            System.out.println("║ 8. Eliminar piloto                           ║");
            System.out.println("║ 9. Eliminar equipo                           ║");
            System.out.println("║ 0. Volver                                    ║");
            System.out.println("╚══════════════════════════════════════════════╝");
            opcion = lector.leerEntero("Opción: ", 0, 9);
            try {
                switch (opcion) {
                    case 1 -> listarPilotos();
                    case 2 -> listarEquipos();
                    case 3 -> buscarPilotos();
                    case 4 -> registrarEquipo();
                    case 5 -> registrarPiloto();
                    case 6 -> editarPiloto();
                    case 7 -> editarEquipo();
                    case 8 -> eliminarPiloto();
                    case 9 -> eliminarEquipo();
                    default -> { }
                }
            } catch (RuntimeException e) {
                System.out.println("  ✘ " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void listarPilotos() {
        System.out.println("\n── PILOTOS REGISTRADOS ──");
        gestionPilotos.listar().stream()
                .sorted((a, b) -> Integer.compare(a.getId(), b.getId()))
                .forEach(System.out::println);
    }

    private void listarEquipos() {
        System.out.println("\n── EQUIPOS REGISTRADOS ──");
        gestionEquipos.listar().forEach(e -> System.out.println(gestionEquipos.describirConPilotos(e)));
    }

    private void buscarPilotos() {
        int tipo = lector.leerEntero("Buscar por 1) Nombre  2) Equipo: ", 1, 2);
        String texto = lector.leerTextoObligatorio("Texto a buscar: ");
        List<Piloto> resultados = gestionPilotos.buscar(texto, tipo == 2);
        if (resultados.isEmpty()) {
            System.out.println("  Sin coincidencias para \"" + texto + "\".");
        } else {
            resultados.forEach(System.out::println);
        }
    }

    private void registrarEquipo() {
        String nombre = lector.leerTextoObligatorio("Nombre del equipo: ");
        String pais = lector.leerTextoObligatorio("País: ");
        String motor = lector.leerTextoObligatorio("Motor: ");
        Equipo equipo = gestionEquipos.registrar(nombre, pais, motor);
        System.out.println("  ✔ Equipo registrado: " + equipo.getNombre());
    }

    private void registrarPiloto() {
        String nombre = lector.leerTextoObligatorio("Nombre del piloto: ");
        String equipo = lector.leerTextoObligatorio("Equipo (debe existir): ");
        Rol rol = lector.elegirOpcion("Rol:", Rol.values());
        int habilidad = lector.leerEntero("Habilidad (0-100): ", 0, 100);
        int experiencia = lector.leerEntero("Años de experiencia (0-30): ", 0, 30);
        int agresividad = lector.leerEntero("Agresividad (0-100): ", 0, 100);
        Piloto piloto = gestionPilotos.registrar(nombre, equipo, rol, habilidad, experiencia, agresividad);
        System.out.println("  ✔ Piloto registrado con id " + piloto.getId());
    }

    private void editarPiloto() {
        int id = lector.leerEntero("Id del piloto a editar: ", 1, Integer.MAX_VALUE);
        System.out.println("  Actual: " + gestionPilotos.buscarPorId(id));
        String nombre = lector.leerTexto("Nuevo nombre (vacío = conservar): ");
        int habilidad = lector.leerEnteroOpcional("Nueva habilidad (vacío = conservar): ", -1);
        int experiencia = lector.leerEnteroOpcional("Nueva experiencia (vacío = conservar): ", -1);
        int agresividad = lector.leerEnteroOpcional("Nueva agresividad (vacío = conservar): ", -1);
        System.out.println("  ✔ Actualizado: " + gestionPilotos.editar(id, nombre, habilidad, experiencia, agresividad));
    }

    private void editarEquipo() {
        String nombre = lector.leerTextoObligatorio("Equipo a editar: ");
        String pais = lector.leerTexto("Nuevo país (vacío = conservar): ");
        String motor = lector.leerTexto("Nuevo motor (vacío = conservar): ");
        System.out.println("  ✔ Actualizado: " + gestionEquipos.editar(nombre, pais, motor));
    }

    private void eliminarPiloto() {
        int id = lector.leerEntero("Id del piloto a eliminar: ", 1, Integer.MAX_VALUE);
        gestionPilotos.eliminar(id);
        System.out.println("  ✔ Piloto eliminado.");
    }

    private void eliminarEquipo() {
        String nombre = lector.leerTextoObligatorio("Equipo a eliminar: ");
        gestionEquipos.eliminar(nombre);
        System.out.println("  ✔ Equipo eliminado.");
    }
}
