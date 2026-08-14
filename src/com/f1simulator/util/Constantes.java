package com.f1simulator.util;

/**
 * Constantes de la simulación. Centralizarlas evita "números mágicos"
 * dispersos por el código y documenta la fórmula del tiempo de vuelta.
 * @author Equipo F1 Simulator
 */
public final class Constantes {

    private Constantes() { }   // clase de utilidades: no instanciable

    // ── Conversión física ────────────────────────────────────────────────
    /** Segundos por hora, para convertir km/h → segundos por vuelta. */
    public static final double SEGUNDOS_POR_HORA = 3600.0;

    // ── Factores por clima (penalización sobre el tiempo base) ───────────
    public static final double FACTOR_CLIMA_SECO = 1.00;
    public static final double FACTOR_CLIMA_LLUVIOSO = 1.12;
    public static final double FACTOR_CLIMA_EXTREMO = 1.25;

    // ── Factores por carga aerodinámica (dependen del clima) ─────────────
    // En seco, poca carga = menos arrastre (más rápido). Con lluvia, poca
    // carga = poco agarre (penaliza) y mucha carga ayuda.
    public static final double AERO_BAJA_SECO = 0.997;
    public static final double AERO_MEDIA_SECO = 1.000;
    public static final double AERO_ALTA_SECO = 1.006;
    public static final double AERO_BAJA_MOJADO = 1.020;
    public static final double AERO_MEDIA_MOJADO = 1.005;
    public static final double AERO_ALTA_MOJADO = 0.995;

    // ── Factores por presión de neumáticos ───────────────────────────────
    public static final double PRESION_BAJA = 0.998;      // más agarre, más desgaste
    public static final double PRESION_ESTANDAR = 1.000;
    public static final double PRESION_ALTA = 1.004;      // menos agarre

    // ── Factores por estrategia de combustible ───────────────────────────
    public static final double COMBUSTIBLE_AGRESIVA = 0.995;   // coche más ligero
    public static final double COMBUSTIBLE_BALANCEADA = 1.000;
    public static final double COMBUSTIBLE_AHORRO = 1.008;     // motor conservador

    // ── Impacto del trazado del circuito (historia de usuario 14) ────────
    // La longitud aproxima la cantidad de curvas por km: un circuito corto y
    // callejero (Mónaco) obliga a rodar mucho más lento que la media; uno
    // largo y fluido (Spa) permite sostener velocidades altas.
    public static final double LIMITE_CIRCUITO_CALLEJERO_KM = 4.0;
    public static final double LIMITE_CIRCUITO_RAPIDO_KM = 6.5;
    public static final double FACTOR_TRAZADO_CALLEJERO = 1.35;
    public static final double FACTOR_TRAZADO_MEDIO = 0.97;
    public static final double FACTOR_TRAZADO_RAPIDO = 0.95;

    // Impacto del trazado sobre desgaste y consumo (informativo, HU-14)
    public static final double DESGASTE_CALLEJERO = 1.25;
    public static final double DESGASTE_MEDIO = 1.10;
    public static final double DESGASTE_RAPIDO = 0.95;
    public static final double CONSUMO_CALLEJERO = 0.90;
    public static final double CONSUMO_MEDIO = 1.00;
    public static final double CONSUMO_RAPIDO = 1.15;

    // ── Piloto y aleatoriedad ────────────────────────────────────────────
    /** Habilidad de referencia: por cada punto por encima, el piloto gana 0.05%. */
    public static final int HABILIDAD_REFERENCIA = 80;
    public static final double PESO_HABILIDAD = 0.0005;
    /** Variación aleatoria controlada: entre -0.3% y +0.5% del tiempo. */
    public static final double ALEATORIO_MIN = -0.003;
    public static final double ALEATORIO_MAX = 0.005;
}
