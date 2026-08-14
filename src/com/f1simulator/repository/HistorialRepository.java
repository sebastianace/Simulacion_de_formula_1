package com.f1simulator.repository;

import com.f1simulator.model.ResultadoClasificacion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Historial de clasificaciones por circuito:
 * {@code Map<String, List<ResultadoClasificacion>>}. La clave es el nombre
 * del circuito y el valor la lista cronológica de sesiones simuladas.
 * @author Equipo F1 Simulator
 */
public class HistorialRepository {

    private final Map<String, List<ResultadoClasificacion>> historial = new HashMap<>();

    /**
     * Persiste el resultado de una sesión. Uso idiomático de computeIfAbsent:
     * crea la lista del circuito solo la primera vez que se simula en él.
     * @param resultado resultado de la sesión a guardar
     */
    public void guardar(ResultadoClasificacion resultado) {
        historial.computeIfAbsent(clave(resultado.getCircuito()), k -> new ArrayList<>())
                 .add(resultado);
    }

    /**
     * Sesiones registradas en un circuito.
     * @param circuito nombre del circuito
     * @return lista de sesiones (vacía si nunca se simuló allí)
     */
    public List<ResultadoClasificacion> porCircuito(String circuito) {
        return historial.getOrDefault(clave(circuito), Collections.emptyList());
    }

    /** @return mapa completo circuito → sesiones */
    public Map<String, List<ResultadoClasificacion>> todas() { return historial; }

    private String clave(String circuito) { return circuito.trim().toLowerCase(); }
}
