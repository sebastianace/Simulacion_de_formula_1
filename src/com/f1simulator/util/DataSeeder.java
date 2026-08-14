package com.f1simulator.util;

import com.f1simulator.model.Circuito;
import com.f1simulator.model.Clima;
import com.f1simulator.model.Equipo;
import com.f1simulator.model.ModoRendimiento;
import com.f1simulator.model.Piloto;
import com.f1simulator.model.RecordVuelta;
import com.f1simulator.model.Rendimiento;
import com.f1simulator.model.Rol;
import com.f1simulator.model.ValoresPorClima;
import com.f1simulator.model.Vehiculo;
import com.f1simulator.repository.AsignacionRepository;
import com.f1simulator.repository.CircuitoRepository;
import com.f1simulator.repository.EquipoRepository;
import com.f1simulator.repository.PilotoRepository;
import com.f1simulator.repository.VehiculoRepository;

/**
 * Carga inicial de los datos oficiales del proyecto: 10 escuderías,
 * 20 pilotos, 7 circuitos (con récords y ganadores 2021-2023) y los
 * 10 vehículos de la parrilla, incluidos RB20 y W15 con sus tablas
 * completas de rendimiento.
 * @author Equipo F1 Simulator
 */
public final class DataSeeder {

    private DataSeeder() { }

    /**
     * Puebla todos los repositorios en memoria.
     * @param pilotos      repositorio de pilotos
     * @param equipos      repositorio de equipos
     * @param circuitos    repositorio de circuitos
     * @param vehiculos    repositorio de vehículos
     * @param asignaciones asignaciones piloto → vehículo
     */
    public static void cargar(PilotoRepository pilotos, EquipoRepository equipos,
                              CircuitoRepository circuitos, VehiculoRepository vehiculos,
                              AsignacionRepository asignaciones) {
        cargarEquiposYPilotos(pilotos, equipos);
        cargarCircuitos(circuitos);
        cargarVehiculos(vehiculos, asignaciones, pilotos);
    }

    // ──────────────────────────────────────────────────────────────────────
    private static void cargarEquiposYPilotos(PilotoRepository pilotos, EquipoRepository equipos) {
        equipos.guardar(new Equipo("Red Bull", "Austria", "Honda RBPT"));
        equipos.guardar(new Equipo("Mercedes", "Alemania", "Mercedes"));
        equipos.guardar(new Equipo("Ferrari", "Italia", "Ferrari"));
        equipos.guardar(new Equipo("McLaren", "Reino Unido", "Mercedes"));
        equipos.guardar(new Equipo("Aston Martin", "Reino Unido", "Mercedes"));
        equipos.guardar(new Equipo("Alpine", "Francia", "Renault"));
        equipos.guardar(new Equipo("Sauber", "Suiza", "Ferrari"));
        equipos.guardar(new Equipo("Haas", "Estados Unidos", "Ferrari"));
        equipos.guardar(new Equipo("RB", "Italia", "Honda RBPT"));
        equipos.guardar(new Equipo("Williams", "Reino Unido", "Mercedes"));

        piloto(pilotos, equipos, 1, "Max Verstappen", "Red Bull", Rol.LIDER, 98, 9, 90);
        piloto(pilotos, equipos, 2, "Sergio Pérez", "Red Bull", Rol.ESCUDERO, 88, 13, 60);
        piloto(pilotos, equipos, 3, "Lewis Hamilton", "Mercedes", Rol.LIDER, 96, 17, 70);
        piloto(pilotos, equipos, 4, "George Russell", "Mercedes", Rol.ESCUDERO, 91, 5, 65);
        piloto(pilotos, equipos, 5, "Charles Leclerc", "Ferrari", Rol.LIDER, 93, 6, 75);
        piloto(pilotos, equipos, 6, "Carlos Sainz", "Ferrari", Rol.ESCUDERO, 90, 9, 60);
        piloto(pilotos, equipos, 7, "Lando Norris", "McLaren", Rol.LIDER, 94, 5, 70);
        piloto(pilotos, equipos, 8, "Oscar Piastri", "McLaren", Rol.ESCUDERO, 90, 1, 65);
        piloto(pilotos, equipos, 9, "Fernando Alonso", "Aston Martin", Rol.LIDER, 95, 20, 80);
        piloto(pilotos, equipos, 10, "Lance Stroll", "Aston Martin", Rol.ESCUDERO, 82, 7, 55);
        piloto(pilotos, equipos, 11, "Esteban Ocon", "Alpine", Rol.LIDER, 85, 7, 70);
        piloto(pilotos, equipos, 12, "Pierre Gasly", "Alpine", Rol.ESCUDERO, 86, 7, 65);
        piloto(pilotos, equipos, 13, "Valtteri Bottas", "Sauber", Rol.LIDER, 84, 11, 50);
        piloto(pilotos, equipos, 14, "Guanyu Zhou", "Sauber", Rol.ESCUDERO, 79, 2, 55);
        piloto(pilotos, equipos, 15, "Nico Hülkenberg", "Haas", Rol.LIDER, 84, 11, 60);
        piloto(pilotos, equipos, 16, "Kevin Magnussen", "Haas", Rol.ESCUDERO, 81, 9, 85);
        piloto(pilotos, equipos, 17, "Yuki Tsunoda", "RB", Rol.LIDER, 83, 3, 80);
        piloto(pilotos, equipos, 18, "Daniel Ricciardo", "RB", Rol.ESCUDERO, 85, 12, 65);
        piloto(pilotos, equipos, 19, "Alexander Albon", "Williams", Rol.LIDER, 86, 4, 60);
        piloto(pilotos, equipos, 20, "Logan Sargeant", "Williams", Rol.ESCUDERO, 74, 1, 55);
    }

    private static void piloto(PilotoRepository pilotos, EquipoRepository equipos, int id,
                               String nombre, String equipo, Rol rol,
                               int habilidad, int experiencia, int agresividad) {
        pilotos.guardar(new Piloto(id, nombre, equipo, rol, habilidad, experiencia, agresividad));
        equipos.buscarPorNombre(equipo).agregarPiloto(id);
    }

    // ──────────────────────────────────────────────────────────────────────
    private static void cargarCircuitos(CircuitoRepository circuitos) {
        Circuito monaco = new Circuito("Mónaco", "Mónaco", 3.337, 78,
                "Circuito callejero de Montecarlo: lento, estrecho y sin margen de error.",
                new RecordVuelta("1:12.909", "Lewis Hamilton", 2021), Clima.SECO);
        monaco.agregarGanador(2021, 1);   // Verstappen
        monaco.agregarGanador(2022, 2);   // Pérez
        monaco.agregarGanador(2023, 1);   // Verstappen
        circuitos.guardar(monaco);

        Circuito silverstone = new Circuito("Silverstone", "Reino Unido", 5.891, 52,
                "Cuna de la F1: curvas rápidas históricas como Maggotts y Becketts.",
                new RecordVuelta("1:27.097", "Max Verstappen", 2020), Clima.SECO);
        silverstone.agregarGanador(2021, 3);   // Hamilton
        silverstone.agregarGanador(2022, 6);   // Sainz
        silverstone.agregarGanador(2023, 1);   // Verstappen
        circuitos.guardar(silverstone);

        Circuito spa = new Circuito("Spa-Francorchamps", "Bélgica", 7.004, 44,
                "El más largo del calendario: Eau Rouge y clima impredecible de las Ardenas.",
                new RecordVuelta("1:46.286", "Valtteri Bottas", 2018), Clima.LLUVIOSO);
        spa.agregarGanador(2021, 1);
        spa.agregarGanador(2022, 1);
        spa.agregarGanador(2023, 1);
        circuitos.guardar(spa);

        Circuito monza = new Circuito("Monza", "Italia", 5.793, 53,
                "El templo de la velocidad: rectas larguísimas y mínima carga aerodinámica.",
                new RecordVuelta("1:21.046", "Rubens Barrichello", 2004), Clima.SECO);
        monza.agregarGanador(2021, 18);   // Ricciardo
        monza.agregarGanador(2022, 1);
        monza.agregarGanador(2023, 1);
        circuitos.guardar(monza);

        Circuito interlagos = new Circuito("Interlagos", "Brasil", 4.309, 71,
                "Trazado corto y ondulado en São Paulo, famoso por sus carreras bajo lluvia.",
                new RecordVuelta("1:10.540", "Valtteri Bottas", 2018), Clima.LLUVIOSO);
        interlagos.agregarGanador(2021, 3);   // Hamilton
        interlagos.agregarGanador(2022, 4);   // Russell
        interlagos.agregarGanador(2023, 1);
        circuitos.guardar(interlagos);

        Circuito yasMarina = new Circuito("Yas Marina", "Emiratos Árabes Unidos", 5.281, 58,
                "Cierre del campeonato en Abu Dabi: sesión al atardecer bajo las luces.",
                new RecordVuelta("1:26.103", "Max Verstappen", 2021), Clima.SECO);
        yasMarina.agregarGanador(2021, 1);
        yasMarina.agregarGanador(2022, 1);
        yasMarina.agregarGanador(2023, 1);
        circuitos.guardar(yasMarina);

        Circuito suzuka = new Circuito("Suzuka", "Japón", 5.807, 53,
                "Trazado en forma de 8, técnico y veloz; el favorito de los pilotos.",
                new RecordVuelta("1:30.983", "Lewis Hamilton", 2019), Clima.LLUVIOSO);
        suzuka.agregarGanador(2022, 1);
        suzuka.agregarGanador(2023, 1);
        circuitos.guardar(suzuka);
    }

    // ──────────────────────────────────────────────────────────────────────
    private static void cargarVehiculos(VehiculoRepository vehiculos,
                                        AsignacionRepository asignaciones,
                                        PilotoRepository pilotos) {
        // RB20 (Red Bull): tabla completa de rendimiento oficial del documento
        Rendimiento rb20 = new Rendimiento(
                new ModoRendimiento(228,
                        new ValoresPorClima(1.60, 1.40, 1.30),
                        new ValoresPorClima(2.50, 2.00, 3.50)),
                new ModoRendimiento(238,
                        new ValoresPorClima(1.90, 1.70, 1.60),
                        new ValoresPorClima(3.40, 2.80, 4.50)),
                new ModoRendimiento(215,
                        new ValoresPorClima(1.30, 1.20, 1.10),
                        new ValoresPorClima(1.80, 1.40, 2.60)));
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("Red Bull", "RB20", "Honda RBPT", 352, 2.6, rb20), 1, 2);

        // W15 (Mercedes): tabla completa de rendimiento oficial del documento
        Rendimiento w15 = new Rendimiento(
                new ModoRendimiento(225,
                        new ValoresPorClima(1.62, 1.42, 1.32),
                        new ValoresPorClima(2.55, 2.05, 3.55)),
                new ModoRendimiento(234,
                        new ValoresPorClima(1.92, 1.72, 1.62),
                        new ValoresPorClima(3.45, 2.85, 4.55)),
                new ModoRendimiento(212,
                        new ValoresPorClima(1.32, 1.22, 1.12),
                        new ValoresPorClima(1.85, 1.45, 2.65)));
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("Mercedes", "W15", "Mercedes", 349, 2.7, w15), 3, 4);

        // Resto de la parrilla: rendimientos coherentes generados con el helper
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("Ferrari", "SF-24", "Ferrari", 351, 2.6, rendimiento(226, 236, 213)), 5, 6);
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("McLaren", "MCL38", "Mercedes", 350, 2.7, rendimiento(227, 237, 214)), 7, 8);
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("Aston Martin", "AMR24", "Mercedes", 347, 2.8, rendimiento(222, 231, 209)), 9, 10);
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("Alpine", "A524", "Renault", 345, 2.9, rendimiento(219, 228, 206)), 11, 12);
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("Sauber", "C44", "Ferrari", 344, 2.9, rendimiento(218, 226, 205)), 13, 14);
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("Haas", "VF-24", "Ferrari", 345, 2.9, rendimiento(219, 227, 206)), 15, 16);
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("RB", "VCARB 01", "Honda RBPT", 346, 2.8, rendimiento(221, 229, 208)), 17, 18);
        registrar(vehiculos, asignaciones, pilotos,
                new Vehiculo("Williams", "FW46", "Mercedes", 346, 2.8, rendimiento(220, 229, 207)), 19, 20);
    }

    /** Genera una tabla de rendimiento coherente a partir de las velocidades por modo. */
    private static Rendimiento rendimiento(double velNormal, double velAgresiva, double velAhorro) {
        return new Rendimiento(
                new ModoRendimiento(velNormal,
                        new ValoresPorClima(1.65, 1.45, 1.35),
                        new ValoresPorClima(2.60, 2.10, 3.60)),
                new ModoRendimiento(velAgresiva,
                        new ValoresPorClima(1.95, 1.75, 1.65),
                        new ValoresPorClima(3.50, 2.90, 4.60)),
                new ModoRendimiento(velAhorro,
                        new ValoresPorClima(1.35, 1.25, 1.15),
                        new ValoresPorClima(1.90, 1.50, 2.70)));
    }

    private static void registrar(VehiculoRepository vehiculos, AsignacionRepository asignaciones,
                                  PilotoRepository pilotos, Vehiculo vehiculo, int... idsPilotos) {
        for (int id : idsPilotos) {
            if (pilotos.existe(id)) {
                vehiculo.asignarPiloto(id);
                asignaciones.asignar(id, vehiculo.getModelo());
            }
        }
        vehiculos.guardar(vehiculo);
    }
}
