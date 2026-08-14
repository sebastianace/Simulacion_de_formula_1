package com.f1simulator.util;

/**
 * Utilidad para formatear tiempos de vuelta en el formato oficial m:ss.mmm.
 * @author Equipo F1 Simulator
 */
public final class FormateadorTiempo {

    private FormateadorTiempo() { }

    /**
     * Convierte segundos a formato m:ss.mmm (ej. 71.234 → "1:11.234").
     * @param segundos tiempo en segundos
     * @return cadena formateada m:ss.mmm
     */
    public static String formatear(double segundos) {
        int minutos = (int) (segundos / 60);
        double resto = segundos - minutos * 60;
        return String.format("%d:%06.3f", minutos, resto).replace(',', '.');
    }

    /**
     * Diferencia respecto a un tiempo de referencia (ej. "+0.312").
     * @param tiempo     tiempo del piloto en segundos
     * @param referencia tiempo de referencia (pole) en segundos
     * @return delta con signo y 3 decimales
     */
    public static String delta(double tiempo, double referencia) {
        return String.format("%+.3f", tiempo - referencia).replace(',', '.');
    }
}
