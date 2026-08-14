package com.f1simulator.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Monoplaza de Fórmula 1 con sus especificaciones técnicas, pilotos
 * asignados y tabla de rendimiento por modo de conducción.
 * @author Equipo F1 Simulator
 */
public class Vehiculo {

    private String equipo;
    private String modelo;
    private String motor;
    private int velocidadMaximaKmh;
    private double aceleracion0a100;   // segundos
    private List<Integer> idsPilotosAsignados;
    private Rendimiento rendimiento;

    /**
     * Constructor completo.
     * @param equipo             escudería propietaria
     * @param modelo             modelo del chasis (clave del HashMap de vehículos)
     * @param motor              proveedor del motor
     * @param velocidadMaximaKmh velocidad punta en km/h
     * @param aceleracion0a100   aceleración 0-100 km/h en segundos
     * @param rendimiento        tabla de rendimiento por modo y clima
     */
    public Vehiculo(String equipo, String modelo, String motor,
                    int velocidadMaximaKmh, double aceleracion0a100,
                    Rendimiento rendimiento) {
        this.equipo = equipo;
        this.modelo = modelo;
        this.motor = motor;
        this.velocidadMaximaKmh = velocidadMaximaKmh;
        this.aceleracion0a100 = aceleracion0a100;
        this.rendimiento = rendimiento;
        this.idsPilotosAsignados = new ArrayList<>();
    }

    public String getEquipo() { return equipo; }
    public String getModelo() { return modelo; }
    public String getMotor() { return motor; }
    public int getVelocidadMaximaKmh() { return velocidadMaximaKmh; }
    public double getAceleracion0a100() { return aceleracion0a100; }
    public List<Integer> getIdsPilotosAsignados() { return idsPilotosAsignados; }
    public Rendimiento getRendimiento() { return rendimiento; }

    public void setMotor(String motor) { this.motor = motor; }
    public void setVelocidadMaximaKmh(int velocidadMaximaKmh) { this.velocidadMaximaKmh = velocidadMaximaKmh; }
    public void setAceleracion0a100(double aceleracion0a100) { this.aceleracion0a100 = aceleracion0a100; }

    /**
     * Asigna un piloto al vehículo (sin duplicados).
     * @param idPiloto id del piloto
     */
    public void asignarPiloto(int idPiloto) {
        if (!idsPilotosAsignados.contains(idPiloto)) {
            idsPilotosAsignados.add(idPiloto);
        }
    }

    /** Igualdad basada en el modelo: clave natural del HashMap de vehículos. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehiculo vehiculo)) return false;
        return modelo.equalsIgnoreCase(vehiculo.modelo);
    }

    @Override
    public int hashCode() { return Objects.hash(modelo.toLowerCase()); }

    @Override
    public String toString() {
        return String.format("%-10s | %-14s | Motor: %-12s | V.máx: %d km/h | 0-100: %.1f s | Pilotos: %s",
                modelo, equipo, motor, velocidadMaximaKmh, aceleracion0a100, idsPilotosAsignados);
    }
}
