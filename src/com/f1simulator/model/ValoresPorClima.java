package com.f1simulator.model;

/**
 * Tripleta de valores numéricos indexados por clima (seco, lluvioso, extremo).
 * Se reutiliza para consumo de combustible (kg/vuelta) y desgaste de
 * neumáticos (%/vuelta).
 * @author Equipo F1 Simulator
 */
public class ValoresPorClima {

    private double seco;
    private double lluvioso;
    private double extremo;

    /**
     * @param seco     valor en clima seco
     * @param lluvioso valor en clima lluvioso
     * @param extremo  valor en clima extremo
     */
    public ValoresPorClima(double seco, double lluvioso, double extremo) {
        this.seco = seco;
        this.lluvioso = lluvioso;
        this.extremo = extremo;
    }

    /**
     * Devuelve el valor correspondiente al clima indicado.
     * @param clima clima de la sesión
     * @return valor asociado a ese clima
     */
    public double obtener(Clima clima) {
        return switch (clima) {
            case SECO -> seco;
            case LLUVIOSO -> lluvioso;
            case EXTREMO -> extremo;
        };
    }

    public double getSeco() { return seco; }
    public double getLluvioso() { return lluvioso; }
    public double getExtremo() { return extremo; }

    @Override
    public String toString() {
        return String.format("seco=%.2f | lluvioso=%.2f | extremo=%.2f", seco, lluvioso, extremo);
    }
}
