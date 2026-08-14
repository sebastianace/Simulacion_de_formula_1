package com.f1simulator.ui;

import com.f1simulator.model.ModoRendimiento;
import com.f1simulator.model.Rendimiento;
import com.f1simulator.model.ValoresPorClima;

/**
 * Fábrica de tablas de rendimiento estándar para vehículos registrados
 * desde la UI (evita pedir 18 valores al usuario).
 * @author Equipo F1 Simulator
 */
public final class FabricaRendimiento {

    private FabricaRendimiento() { }

    /**
     * Crea un rendimiento con consumo/desgaste estándar de la parrilla.
     * @param velNormal   velocidad promedio en modo normal (km/h)
     * @param velAgresiva velocidad promedio en modo agresivo (km/h)
     * @param velAhorro   velocidad promedio en modo ahorro (km/h)
     * @return rendimiento completo por modo y clima
     */
    public static Rendimiento crear(double velNormal, double velAgresiva, double velAhorro) {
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
}
