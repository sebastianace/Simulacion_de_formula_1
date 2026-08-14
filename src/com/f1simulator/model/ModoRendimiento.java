package com.f1simulator.model;

/**
 * Rendimiento del vehículo en UN modo de conducción concreto:
 * velocidad promedio, consumo de combustible y desgaste de neumáticos,
 * estos dos últimos discriminados por clima.
 * @author Equipo F1 Simulator
 */
public class ModoRendimiento {

    private double velocidadPromedioKmh;
    private ValoresPorClima consumoCombustible;   // kg por vuelta
    private ValoresPorClima desgasteNeumaticos;   // % por vuelta

    /**
     * @param velocidadPromedioKmh velocidad promedio en km/h
     * @param consumoCombustible   consumo por clima (kg/vuelta)
     * @param desgasteNeumaticos   desgaste por clima (%/vuelta)
     */
    public ModoRendimiento(double velocidadPromedioKmh,
                           ValoresPorClima consumoCombustible,
                           ValoresPorClima desgasteNeumaticos) {
        this.velocidadPromedioKmh = velocidadPromedioKmh;
        this.consumoCombustible = consumoCombustible;
        this.desgasteNeumaticos = desgasteNeumaticos;
    }

    public double getVelocidadPromedioKmh() { return velocidadPromedioKmh; }
    public ValoresPorClima getConsumoCombustible() { return consumoCombustible; }
    public ValoresPorClima getDesgasteNeumaticos() { return desgasteNeumaticos; }

    @Override
    public String toString() {
        return String.format("vel. prom.=%.0f km/h%n    consumo (kg/vuelta): %s%n    desgaste (%%/vuelta): %s",
                velocidadPromedioKmh, consumoCombustible, desgasteNeumaticos);
    }
}
