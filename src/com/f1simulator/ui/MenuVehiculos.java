package com.f1simulator.ui;

import com.f1simulator.model.Vehiculo;
import com.f1simulator.service.ContextoSimulacion;
import com.f1simulator.service.GestionVehiculos;

import java.util.ArrayList;
import java.util.List;

/**
 * Submenú de Gestión de Vehículos (HU-5 a HU-9).
 * @author Equipo F1 Simulator
 */
public class MenuVehiculos {

    private final LectorConsola lector;
    private final GestionVehiculos gestionVehiculos;
    private final ContextoSimulacion contexto;

    /**
     * @param lector           lector seguro de consola
     * @param gestionVehiculos servicio de vehículos
     * @param contexto         estado de la sesión (selección de vehículo)
     */
    public MenuVehiculos(LectorConsola lector, GestionVehiculos gestionVehiculos,
                         ContextoSimulacion contexto) {
        this.lector = lector;
        this.gestionVehiculos = gestionVehiculos;
        this.contexto = contexto;
    }

    /** Bucle del submenú. */
    public void mostrar() {
        int opcion;
        do {
            System.out.println();
            System.out.println("╔══════════════════════════════════════════════╗");
            System.out.println("║           GESTIÓN DE VEHÍCULOS               ║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║ 1. Listar vehículos                          ║");
            System.out.println("║ 2. Ver especificaciones completas            ║");
            System.out.println("║ 3. Comparar vehículos lado a lado            ║");
            System.out.println("║ 4. Asignar piloto a vehículo (valida equipo) ║");
            System.out.println("║ 5. Seleccionar vehículo para la simulación   ║");
            System.out.println("║ 6. Registrar vehículo                        ║");
            System.out.println("║ 7. Editar vehículo                           ║");
            System.out.println("║ 8. Eliminar vehículo                         ║");
            System.out.println("║ 0. Volver                                    ║");
            System.out.println("╚══════════════════════════════════════════════╝");
            opcion = lector.leerEntero("Opción: ", 0, 8);
            try {
                switch (opcion) {
                    case 1 -> gestionVehiculos.listar().forEach(System.out::println);
                    case 2 -> verEspecificaciones();
                    case 3 -> comparar();
                    case 4 -> asignarPiloto();
                    case 5 -> seleccionar();
                    case 6 -> registrar();
                    case 7 -> editar();
                    case 8 -> eliminar();
                    default -> { }
                }
            } catch (RuntimeException e) {
                System.out.println("  ✘ " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void verEspecificaciones() {
        String modelo = lector.leerTextoObligatorio("Modelo: ");
        System.out.println(gestionVehiculos.especificaciones(gestionVehiculos.buscarPorModelo(modelo)));
    }

    private void comparar() {
        int cantidad = lector.leerEntero("¿Cuántos vehículos desea comparar? (2-4): ", 2, 4);
        List<String> modelos = new ArrayList<>();
        for (int i = 1; i <= cantidad; i++) {
            modelos.add(lector.leerTextoObligatorio("Modelo " + i + ": "));
        }
        System.out.println();
        System.out.println(gestionVehiculos.comparar(modelos));
    }

    private void asignarPiloto() {
        String modelo = lector.leerTextoObligatorio("Modelo del vehículo: ");
        int idPiloto = lector.leerEntero("Id del piloto: ", 1, Integer.MAX_VALUE);
        gestionVehiculos.asignarPiloto(modelo, idPiloto);
        System.out.println("  ✔ Piloto asignado correctamente.");
    }

    private void seleccionar() {
        String modelo = lector.leerTextoObligatorio("Modelo a seleccionar para simular: ");
        Vehiculo vehiculo = gestionVehiculos.buscarPorModelo(modelo);
        contexto.setVehiculoSeleccionado(vehiculo);
        System.out.println("  ✔ Vehículo seleccionado: " + vehiculo.getModelo()
                + " (" + vehiculo.getEquipo() + ")");
    }

    private void registrar() {
        String equipo = lector.leerTextoObligatorio("Equipo propietario: ");
        String modelo = lector.leerTextoObligatorio("Modelo: ");
        String motor = lector.leerTextoObligatorio("Motor: ");
        int velocidadMax = lector.leerEntero("Velocidad máxima (km/h): ", 200, 400);
        double aceleracion = lector.leerDoubleOpcional("Aceleración 0-100 en s (vacío = 2.8): ", 2.8);
        double velNormal = lector.leerDoubleOpcional("Vel. promedio modo NORMAL (vacío = 220): ", 220);
        double velAgresiva = lector.leerDoubleOpcional("Vel. promedio modo AGRESIVA (vacío = 229): ", 229);
        double velAhorro = lector.leerDoubleOpcional("Vel. promedio modo AHORRO (vacío = 207): ", 207);
        Vehiculo vehiculo = new Vehiculo(equipo, modelo, motor, velocidadMax, aceleracion,
                com.f1simulator.ui.FabricaRendimiento.crear(velNormal, velAgresiva, velAhorro));
        gestionVehiculos.registrar(vehiculo);
        System.out.println("  ✔ Vehículo registrado: " + modelo);
    }

    private void editar() {
        String modelo = lector.leerTextoObligatorio("Modelo a editar: ");
        String motor = lector.leerTexto("Nuevo motor (vacío = conservar): ");
        int velocidadMax = lector.leerEnteroOpcional("Nueva velocidad máxima (vacío = conservar): ", -1);
        double aceleracion = lector.leerDoubleOpcional("Nueva aceleración 0-100 (vacío = conservar): ", -1);
        System.out.println("  ✔ Actualizado: " + gestionVehiculos.editar(modelo, motor, velocidadMax, aceleracion));
    }

    private void eliminar() {
        String modelo = lector.leerTextoObligatorio("Modelo a eliminar: ");
        gestionVehiculos.eliminar(modelo);
        System.out.println("  ✔ Vehículo eliminado.");
    }
}
