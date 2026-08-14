package com.f1simulator.model;

/**
 * Agrupa el rendimiento del vehículo en sus TRES modos de conducción:
 * normal, agresiva y ahorro de combustible.
 * @author Equipo F1 Simulator
 */
public class Rendimiento {

    private ModoRendimiento conduccionNormal;
    private ModoRendimiento conduccionAgresiva;
    private ModoRendimiento ahorroCombustible;

    /**
     * @param conduccionNormal   rendimiento en modo normal
     * @param conduccionAgresiva rendimiento en modo agresivo
     * @param ahorroCombustible  rendimiento en modo ahorro
     */
    public Rendimiento(ModoRendimiento conduccionNormal,
                       ModoRendimiento conduccionAgresiva,
                       ModoRendimiento ahorroCombustible) {
        this.conduccionNormal = conduccionNormal;
        this.conduccionAgresiva = conduccionAgresiva;
        this.ahorroCombustible = ahorroCombustible;
    }

    /**
     * Devuelve el rendimiento asociado a un modo de conducción.
     * @param modo modo elegido por el usuario
     * @return rendimiento correspondiente
     */
    public ModoRendimiento getModo(ModoConduccion modo) {
        return switch (modo) {
            case NORMAL -> conduccionNormal;
            case AGRESIVA -> conduccionAgresiva;
            case AHORRO -> ahorroCombustible;
        };
    }

    public ModoRendimiento getConduccionNormal() { return conduccionNormal; }
    public ModoRendimiento getConduccionAgresiva() { return conduccionAgresiva; }
    public ModoRendimiento getAhorroCombustible() { return ahorroCombustible; }
}
