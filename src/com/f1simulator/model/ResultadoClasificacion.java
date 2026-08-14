package com.f1simulator.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Resultado completo de una sesión de clasificación: circuito, fecha, clima
 * y tabla ordenada de tiempos. Se persiste en el HashMap de historial
 * (clave: nombre del circuito → lista de sesiones).
 * @author Equipo F1 Simulator
 */
public class ResultadoClasificacion {

    private String circuito;
    private LocalDateTime fecha;
    private Clima clima;
    private List<RegistroTiempo> tabla;

    /**
     * @param circuito nombre del circuito
     * @param fecha    fecha y hora de la sesión
     * @param clima    clima generado aleatoriamente para la sesión
     * @param tabla    tabla de tiempos ya ordenada (posición 1 = pole)
     */
    public ResultadoClasificacion(String circuito, LocalDateTime fecha,
                                  Clima clima, List<RegistroTiempo> tabla) {
        this.circuito = circuito;
        this.fecha = fecha;
        this.clima = clima;
        this.tabla = tabla;
    }

    public String getCircuito() { return circuito; }
    public LocalDateTime getFecha() { return fecha; }
    public Clima getClima() { return clima; }
    public List<RegistroTiempo> getTabla() { return tabla; }

    /** @return registro del piloto en pole position (posición 1) */
    public RegistroTiempo getPole() { return tabla.get(0); }
}
