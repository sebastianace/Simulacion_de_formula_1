package com.f1simulator.service;

import com.f1simulator.model.CargaAerodinamica;
import com.f1simulator.model.Circuito;
import com.f1simulator.model.Clima;
import com.f1simulator.model.ConfiguracionVehiculo;
import com.f1simulator.model.EstrategiaCombustible;
import com.f1simulator.model.ModoRendimiento;
import com.f1simulator.model.Piloto;
import com.f1simulator.model.PresionNeumaticos;
import com.f1simulator.model.RegistroTiempo;
import com.f1simulator.model.ResultadoClasificacion;
import com.f1simulator.model.Vehiculo;
import com.f1simulator.repository.AsignacionRepository;
import com.f1simulator.repository.HistorialRepository;
import com.f1simulator.repository.PilotoRepository;
import com.f1simulator.repository.VehiculoRepository;
import com.f1simulator.util.Constantes;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;

/**
 * Motor de la simulación de clasificación (HU-21 a HU-25).
 *
 * <p><b>FÓRMULA DEL TIEMPO DE VUELTA</b> (documentada también en el README):</p>
 * <pre>
 * tiempoBase = (longitudKm / velocidadPromedioModo) * 3600
 * tiempo     = tiempoBase
 *              * factorTrazado(circuito)        // impacto de las curvas (HU-14)
 *              * factorClima                    // seco 1.00 | lluvia 1.12 | extremo 1.25
 *              * factorAerodinamica(clima)      // interacción carga aero ↔ clima
 *              * factorPresionNeumaticos
 *              * factorEstrategiaCombustible
 *              * factorPiloto                   // 1 - (habilidad - 80) * 0.0005
 *              * factorAleatorio                // 1 + U(-0.003, +0.005)
 * </pre>
 * Todos los coeficientes viven en {@link Constantes} (sin números mágicos).
 * @author Equipo F1 Simulator
 */
public class SimuladorClasificacion {

    private final PilotoRepository pilotoRepository;
    private final VehiculoRepository vehiculoRepository;
    private final AsignacionRepository asignacionRepository;
    private final HistorialRepository historialRepository;
    private final GestionCircuitos gestionCircuitos;
    private final ContextoSimulacion contexto;
    private final Random random = new Random();

    /**
     * @param pilotoRepository     repositorio de pilotos
     * @param vehiculoRepository   repositorio de vehículos
     * @param asignacionRepository asignaciones piloto → vehículo
     * @param historialRepository  historial de clasificaciones por circuito
     * @param gestionCircuitos     servicio de circuitos (factor de trazado)
     * @param contexto             estado de la sesión (selecciones del usuario)
     */
    public SimuladorClasificacion(PilotoRepository pilotoRepository,
                                  VehiculoRepository vehiculoRepository,
                                  AsignacionRepository asignacionRepository,
                                  HistorialRepository historialRepository,
                                  GestionCircuitos gestionCircuitos,
                                  ContextoSimulacion contexto) {
        this.pilotoRepository = pilotoRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.asignacionRepository = asignacionRepository;
        this.historialRepository = historialRepository;
        this.gestionCircuitos = gestionCircuitos;
        this.contexto = contexto;
    }

    /**
     * Genera un clima aleatorio para la sesión (HU-21).
     * @return clima sorteado entre SECO, LLUVIOSO y EXTREMO
     */
    public Clima generarClimaAleatorio() {
        Clima[] climas = Clima.values();
        return climas[random.nextInt(climas.length)];
    }

    /**
     * Ejecuta la sesión de clasificación completa en el circuito
     * seleccionado: calcula el tiempo de TODOS los pilotos con vehículo,
     * los ordena con un Comparator sobre los entries del Map de tiempos
     * (HU-23) y persiste el resultado en el historial (HU-25).
     * @param clima clima de la sesión (normalmente aleatorio)
     * @return resultado ordenado de la clasificación
     * @throws IllegalStateException si no hay circuito seleccionado
     */
    public ResultadoClasificacion simular(Clima clima) {
        return simular(clima, null);
    }

    /**
     * Construye la cola FIFO de salida a pista: como en una sesión real,
     * los pilotos abandonan el pit lane <b>uno por uno y en orden</b>
     * (orden de parrilla por id). Se eligió {@link ArrayDeque} como
     * implementación de {@link Queue} por ser la más eficiente para colas
     * sin bloqueo (mejor que LinkedList en memoria y localidad de caché).
     * Solo se encolan pilotos con vehículo asignado: sin coche no hay
     * salida a pista.
     * @return cola de pilotos en orden de salida
     */
    public Queue<Piloto> prepararColaSalida() {
        Queue<Piloto> colaSalida = new ArrayDeque<>();
        pilotoRepository.listar().stream()
                .sorted(Comparator.comparingInt(Piloto::getId))
                .filter(piloto -> asignacionRepository.tieneVehiculo(piloto.getId()))
                .forEach(colaSalida::offer);                       // encolar al final (FIFO)
        return colaSalida;
    }

    /**
     * Variante observable de {@link #simular(Clima)}: procesa la cola de
     * salida a pista atendiendo a cada piloto con {@code poll()} y
     * notifica al observador después de cada tiempo marcado (útil para
     * mostrar la sesión de forma progresiva en consola o en la GUI).
     * @param clima      clima de la sesión
     * @param observador receptor de cada salida a pista (puede ser null)
     * @return resultado ordenado de la clasificación
     * @throws IllegalStateException si no hay circuito seleccionado
     */
    public ResultadoClasificacion simular(Clima clima, ObservadorSalidaPista observador) {
        Circuito circuito = contexto.getCircuitoSeleccionado();
        if (circuito == null) {
            throw new IllegalStateException("Debe seleccionar un circuito antes de simular (menú Circuitos).");
        }

        // Cola FIFO de salida a pista: los pilotos esperan turno y se
        // atienden de a uno, exactamente la semántica de una Queue.
        Queue<Piloto> colaSalida = prepararColaSalida();

        // Map temporal id piloto → tiempo. HashMap: cada piloto marca un único tiempo.
        Map<Integer, Double> tiempos = new HashMap<>();
        while (!colaSalida.isEmpty()) {
            Piloto piloto = colaSalida.poll();                     // sale del pit lane
            Vehiculo vehiculo = vehiculoRepository.buscarPorModelo(asignacionRepository.vehiculoDe(piloto.getId()));
            ConfiguracionVehiculo configuracion = configuracionPara(piloto, vehiculo);
            double tiempo = calcularTiempoVuelta(piloto, vehiculo, configuracion, circuito, clima);
            tiempos.put(piloto.getId(), tiempo);
            if (observador != null) {
                observador.alMarcarTiempo(piloto, tiempo, colaSalida.size());
            }
        }

        // Ordenamiento con Comparator sobre entrySet del Map (HU-23)
        List<Map.Entry<Integer, Double>> ordenados = tiempos.entrySet().stream()
                .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                .toList();

        List<RegistroTiempo> tabla = new ArrayList<>();
        int posicion = 1;
        for (Map.Entry<Integer, Double> entry : ordenados) {
            Piloto piloto = pilotoRepository.buscarPorId(entry.getKey());
            tabla.add(new RegistroTiempo(posicion++, piloto.getId(), piloto.getNombre(),
                    piloto.getEquipo(), entry.getValue()));
        }

        ResultadoClasificacion resultado =
                new ResultadoClasificacion(circuito.getNombre(), LocalDateTime.now(), clima, tabla);
        historialRepository.guardar(resultado);   // HU-25: persistencia en el Map de historial
        return resultado;
    }

    /**
     * La configuración del usuario aplica a los pilotos de su vehículo
     * seleccionado; el resto compite con configuración por defecto.
     */
    private ConfiguracionVehiculo configuracionPara(Piloto piloto, Vehiculo vehiculo) {
        Vehiculo seleccionado = contexto.getVehiculoSeleccionado();
        if (seleccionado != null && contexto.getConfiguracionActiva() != null
                && seleccionado.getModelo().equalsIgnoreCase(vehiculo.getModelo())) {
            return contexto.getConfiguracionActiva();
        }
        return ConfiguracionVehiculo.porDefecto();
    }

    /**
     * Calcula el tiempo de vuelta estimado de un piloto (HU-22) aplicando
     * la fórmula documentada en el JavaDoc de la clase.
     * @param piloto        piloto que marca el tiempo
     * @param vehiculo      vehículo que conduce
     * @param configuracion configuración aplicada
     * @param circuito      circuito de la sesión
     * @param clima         clima de la sesión
     * @return tiempo de vuelta en segundos
     */
    public double calcularTiempoVuelta(Piloto piloto, Vehiculo vehiculo,
                                       ConfiguracionVehiculo configuracion,
                                       Circuito circuito, Clima clima) {
        ModoRendimiento modo = vehiculo.getRendimiento().getModo(configuracion.getModoConduccion());
        double tiempoBase = circuito.getLongitudKm() / modo.getVelocidadPromedioKmh()
                * Constantes.SEGUNDOS_POR_HORA;

        return tiempoBase
                * gestionCircuitos.factorTrazado(circuito)
                * factorClima(clima)
                * factorAerodinamica(configuracion.getCargaAerodinamica(), clima)
                * factorPresion(configuracion.getPresionNeumaticos())
                * factorCombustible(configuracion.getEstrategiaCombustible())
                * factorPiloto(piloto)
                * factorAleatorio();
    }

    private double factorClima(Clima clima) {
        return switch (clima) {
            case SECO -> Constantes.FACTOR_CLIMA_SECO;
            case LLUVIOSO -> Constantes.FACTOR_CLIMA_LLUVIOSO;
            case EXTREMO -> Constantes.FACTOR_CLIMA_EXTREMO;
        };
    }

    private double factorAerodinamica(CargaAerodinamica aero, Clima clima) {
        boolean mojado = clima != Clima.SECO;
        return switch (aero) {
            case BAJA -> mojado ? Constantes.AERO_BAJA_MOJADO : Constantes.AERO_BAJA_SECO;
            case MEDIA -> mojado ? Constantes.AERO_MEDIA_MOJADO : Constantes.AERO_MEDIA_SECO;
            case ALTA -> mojado ? Constantes.AERO_ALTA_MOJADO : Constantes.AERO_ALTA_SECO;
        };
    }

    private double factorPresion(PresionNeumaticos presion) {
        return switch (presion) {
            case BAJA -> Constantes.PRESION_BAJA;
            case ESTANDAR -> Constantes.PRESION_ESTANDAR;
            case ALTA -> Constantes.PRESION_ALTA;
        };
    }

    private double factorCombustible(EstrategiaCombustible estrategia) {
        return switch (estrategia) {
            case AGRESIVA -> Constantes.COMBUSTIBLE_AGRESIVA;
            case BALANCEADA -> Constantes.COMBUSTIBLE_BALANCEADA;
            case AHORRO -> Constantes.COMBUSTIBLE_AHORRO;
        };
    }

    private double factorPiloto(Piloto piloto) {
        return 1.0 - (piloto.getHabilidad() - Constantes.HABILIDAD_REFERENCIA) * Constantes.PESO_HABILIDAD;
    }

    private double factorAleatorio() {
        double rango = Constantes.ALEATORIO_MAX - Constantes.ALEATORIO_MIN;
        return 1.0 + Constantes.ALEATORIO_MIN + random.nextDouble() * rango;
    }
}
