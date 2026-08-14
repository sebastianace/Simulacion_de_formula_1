package com.f1simulator.service;

import com.f1simulator.exception.AsignacionInvalidaException;
import com.f1simulator.exception.ElementoNoEncontradoException;
import com.f1simulator.model.ModoConduccion;
import com.f1simulator.model.ModoRendimiento;
import com.f1simulator.model.Piloto;
import com.f1simulator.model.Vehiculo;
import com.f1simulator.repository.AsignacionRepository;
import com.f1simulator.repository.PilotoRepository;
import com.f1simulator.repository.VehiculoRepository;

import java.util.Collection;
import java.util.List;

/**
 * Casos de uso de vehículos: CRUD, asignación validada de pilotos,
 * especificaciones y comparación (HU-5 a HU-8).
 * @author Equipo F1 Simulator
 */
public class GestionVehiculos {

    private final VehiculoRepository vehiculoRepository;
    private final PilotoRepository pilotoRepository;
    private final AsignacionRepository asignacionRepository;

    /**
     * @param vehiculoRepository   repositorio de vehículos
     * @param pilotoRepository     repositorio de pilotos
     * @param asignacionRepository asignaciones piloto → vehículo
     */
    public GestionVehiculos(VehiculoRepository vehiculoRepository,
                            PilotoRepository pilotoRepository,
                            AsignacionRepository asignacionRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.pilotoRepository = pilotoRepository;
        this.asignacionRepository = asignacionRepository;
    }

    /**
     * Registra un vehículo nuevo.
     * @param vehiculo vehículo a registrar
     * @throws IllegalArgumentException si ya existe ese modelo
     */
    public void registrar(Vehiculo vehiculo) {
        if (vehiculoRepository.existe(vehiculo.getModelo())) {
            throw new IllegalArgumentException("Ya existe el vehículo \"" + vehiculo.getModelo() + "\"");
        }
        vehiculoRepository.guardar(vehiculo);
    }

    /**
     * Edita las especificaciones básicas de un vehículo.
     * @param modelo       modelo a editar
     * @param motor        nuevo motor (vacío = conservar)
     * @param velocidadMax nueva velocidad máxima (<=0 = conservar)
     * @param aceleracion  nueva aceleración 0-100 (<=0 = conservar)
     * @return vehículo actualizado
     * @throws ElementoNoEncontradoException si no existe
     */
    public Vehiculo editar(String modelo, String motor, int velocidadMax, double aceleracion) {
        Vehiculo vehiculo = vehiculoRepository.buscarPorModelo(modelo);
        if (motor != null && !motor.isBlank()) vehiculo.setMotor(motor);
        if (velocidadMax > 0) vehiculo.setVelocidadMaximaKmh(velocidadMax);
        if (aceleracion > 0) vehiculo.setAceleracion0a100(aceleracion);
        return vehiculo;
    }

    /**
     * Elimina un vehículo y las asignaciones de sus pilotos.
     * @param modelo modelo del vehículo
     * @throws ElementoNoEncontradoException si no existe
     */
    public void eliminar(String modelo) {
        Vehiculo vehiculo = vehiculoRepository.buscarPorModelo(modelo);
        vehiculo.getIdsPilotosAsignados().forEach(asignacionRepository::eliminar);
        vehiculoRepository.eliminar(modelo);
    }

    /**
     * Busca un vehículo por modelo.
     * @param modelo modelo del vehículo
     * @return vehículo encontrado
     * @throws ElementoNoEncontradoException si no existe
     */
    public Vehiculo buscarPorModelo(String modelo) { return vehiculoRepository.buscarPorModelo(modelo); }

    /** @return todos los vehículos */
    public Collection<Vehiculo> listar() { return vehiculoRepository.listar(); }

    /**
     * Asigna un piloto a un vehículo VALIDANDO que pertenezca al mismo
     * equipo (HU-6). Regla de negocio central del módulo.
     * @param modelo   modelo del vehículo
     * @param idPiloto id del piloto
     * @throws AsignacionInvalidaException si el piloto es de otro equipo
     * @throws ElementoNoEncontradoException si piloto o vehículo no existen
     */
    public void asignarPiloto(String modelo, int idPiloto) {
        Vehiculo vehiculo = vehiculoRepository.buscarPorModelo(modelo);
        Piloto piloto = pilotoRepository.buscarPorId(idPiloto);
        if (!piloto.getEquipo().equalsIgnoreCase(vehiculo.getEquipo())) {
            throw new AsignacionInvalidaException(String.format(
                    "%s pertenece a %s y el %s es de %s: la asignación viola las reglas del campeonato.",
                    piloto.getNombre(), piloto.getEquipo(), vehiculo.getModelo(), vehiculo.getEquipo()));
        }
        vehiculo.asignarPiloto(idPiloto);
        asignacionRepository.asignar(idPiloto, vehiculo.getModelo());
    }

    /**
     * Ficha técnica completa: especificaciones + rendimiento por modo y
     * clima (HU-7).
     * @param vehiculo vehículo a describir
     * @return texto multilinea con la ficha
     */
    public String especificaciones(Vehiculo vehiculo) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Modelo: %s (%s) | Motor: %s%n", vehiculo.getModelo(),
                vehiculo.getEquipo(), vehiculo.getMotor()));
        sb.append(String.format("Velocidad máxima: %d km/h | 0-100 km/h: %.1f s%n",
                vehiculo.getVelocidadMaximaKmh(), vehiculo.getAceleracion0a100()));
        for (ModoConduccion modo : ModoConduccion.values()) {
            ModoRendimiento r = vehiculo.getRendimiento().getModo(modo);
            sb.append(String.format("  %s → %s%n", modo.getEtiqueta(), r));
        }
        return sb.toString();
    }

    /**
     * Compara dos o más vehículos lado a lado en una tabla formateada
     * (HU-8): velocidad, consumo y desgaste en modo normal / clima seco.
     * @param modelos modelos a comparar (mínimo 2)
     * @return tabla comparativa
     * @throws ElementoNoEncontradoException si algún modelo no existe
     */
    public String comparar(List<String> modelos) {
        List<Vehiculo> lista = modelos.stream().map(vehiculoRepository::buscarPorModelo).toList();
        StringBuilder sb = new StringBuilder();
        String formato = "%-28s";
        String celda = "%-16s";

        sb.append(String.format(formato, "CARACTERÍSTICA"));
        lista.forEach(v -> sb.append(String.format(celda, v.getModelo())));
        sb.append(System.lineSeparator());

        agregarFila(sb, formato, celda, "Equipo", lista, v -> v.getEquipo());
        agregarFila(sb, formato, celda, "Motor", lista, v -> v.getMotor());
        agregarFila(sb, formato, celda, "Vel. máxima (km/h)", lista, v -> String.valueOf(v.getVelocidadMaximaKmh()));
        agregarFila(sb, formato, celda, "0-100 km/h (s)", lista, v -> String.format("%.1f", v.getAceleracion0a100()));
        agregarFila(sb, formato, celda, "Vel. prom. normal (km/h)", lista,
                v -> String.format("%.0f", v.getRendimiento().getConduccionNormal().getVelocidadPromedioKmh()));
        agregarFila(sb, formato, celda, "Vel. prom. agresiva (km/h)", lista,
                v -> String.format("%.0f", v.getRendimiento().getConduccionAgresiva().getVelocidadPromedioKmh()));
        agregarFila(sb, formato, celda, "Consumo normal-seco (kg/v)", lista,
                v -> String.format("%.2f", v.getRendimiento().getConduccionNormal().getConsumoCombustible().getSeco()));
        agregarFila(sb, formato, celda, "Desgaste normal-seco (%/v)", lista,
                v -> String.format("%.2f", v.getRendimiento().getConduccionNormal().getDesgasteNeumaticos().getSeco()));
        return sb.toString();
    }

    private void agregarFila(StringBuilder sb, String formato, String celda, String titulo,
                             List<Vehiculo> lista, java.util.function.Function<Vehiculo, String> extractor) {
        sb.append(String.format(formato, titulo));
        lista.forEach(v -> sb.append(String.format(celda, extractor.apply(v))));
        sb.append(System.lineSeparator());
    }
}
