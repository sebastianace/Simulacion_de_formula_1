package com.f1simulator.model;

import java.util.Objects;

/**
 * Representa a un piloto de Fórmula 1 con su identificación, equipo, rol
 * y estadísticas/habilidades que influyen en la simulación.
 * @author Equipo F1 Simulator
 */
public class Piloto {

    private int id;
    private String nombre;
    private String equipo;
    private Rol rol;
    private int habilidad;      // 0-100: talento puro (afecta el tiempo de vuelta)
    private int experiencia;    // temporadas completas en F1
    private int agresividad;    // 0-100: estilo de conducción

    /**
     * Constructor completo.
     * @param id          identificador único (clave del HashMap de pilotos)
     * @param nombre      nombre completo
     * @param equipo      nombre de la escudería
     * @param rol         rol dentro del equipo (líder/escudero)
     * @param habilidad   habilidad 0-100
     * @param experiencia temporadas en F1
     * @param agresividad agresividad 0-100
     */
    public Piloto(int id, String nombre, String equipo, Rol rol,
                  int habilidad, int experiencia, int agresividad) {
        this.id = id;
        this.nombre = nombre;
        this.equipo = equipo;
        this.rol = rol;
        this.habilidad = habilidad;
        this.experiencia = experiencia;
        this.agresividad = agresividad;
    }

    /**
     * Constructor sobrecargado con estadísticas por defecto (piloto nuevo).
     * @param id     identificador único
     * @param nombre nombre completo
     * @param equipo escudería
     * @param rol    rol dentro del equipo
     */
    public Piloto(int id, String nombre, String equipo, Rol rol) {
        this(id, nombre, equipo, rol, 80, 0, 50);
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEquipo() { return equipo; }
    public Rol getRol() { return rol; }
    public int getHabilidad() { return habilidad; }
    public int getExperiencia() { return experiencia; }
    public int getAgresividad() { return agresividad; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setEquipo(String equipo) { this.equipo = equipo; }
    public void setRol(Rol rol) { this.rol = rol; }
    public void setHabilidad(int habilidad) { this.habilidad = habilidad; }
    public void setExperiencia(int experiencia) { this.experiencia = experiencia; }
    public void setAgresividad(int agresividad) { this.agresividad = agresividad; }

    /**
     * Dos pilotos son iguales si comparten id. Sobrescribir equals/hashCode es
     * ESENCIAL al trabajar con HashMap: hashCode determina el "bucket" donde se
     * guarda el objeto y equals resuelve colisiones; sin ellos, dos instancias
     * lógicamente iguales se tratarían como claves/valores distintos.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piloto piloto)) return false;
        return id == piloto.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("[%2d] %-22s | %-12s | %-8s | Hab: %3d | Exp: %2d años | Agr: %3d",
                id, nombre, equipo, rol.getEtiqueta(), habilidad, experiencia, agresividad);
    }
}
