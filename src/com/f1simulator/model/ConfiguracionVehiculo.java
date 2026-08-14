package com.f1simulator.model;

/**
 * Configuración elegida por el usuario antes de una sesión de clasificación:
 * modo de conducción, carga aerodinámica, presión de neumáticos y estrategia
 * de combustible. Se persiste en un HashMap para poder reutilizarla.
 * @author Equipo F1 Simulator
 */
public class ConfiguracionVehiculo {

    private ModoConduccion modoConduccion;
    private CargaAerodinamica cargaAerodinamica;
    private PresionNeumaticos presionNeumaticos;
    private EstrategiaCombustible estrategiaCombustible;

    /**
     * @param modoConduccion        modo de conducción
     * @param cargaAerodinamica     nivel de carga aerodinámica
     * @param presionNeumaticos     nivel de presión de neumáticos
     * @param estrategiaCombustible estrategia de combustible
     */
    public ConfiguracionVehiculo(ModoConduccion modoConduccion,
                                 CargaAerodinamica cargaAerodinamica,
                                 PresionNeumaticos presionNeumaticos,
                                 EstrategiaCombustible estrategiaCombustible) {
        this.modoConduccion = modoConduccion;
        this.cargaAerodinamica = cargaAerodinamica;
        this.presionNeumaticos = presionNeumaticos;
        this.estrategiaCombustible = estrategiaCombustible;
    }

    /**
     * Configuración neutral usada por los pilotos que el usuario no configuró.
     * @return configuración por defecto (NORMAL / MEDIA / ESTÁNDAR / BALANCEADA)
     */
    public static ConfiguracionVehiculo porDefecto() {
        return new ConfiguracionVehiculo(ModoConduccion.NORMAL, CargaAerodinamica.MEDIA,
                PresionNeumaticos.ESTANDAR, EstrategiaCombustible.BALANCEADA);
    }

    public ModoConduccion getModoConduccion() { return modoConduccion; }
    public CargaAerodinamica getCargaAerodinamica() { return cargaAerodinamica; }
    public PresionNeumaticos getPresionNeumaticos() { return presionNeumaticos; }
    public EstrategiaCombustible getEstrategiaCombustible() { return estrategiaCombustible; }

    @Override
    public String toString() {
        return String.format("Modo: %s | Aero: %s | Presión: %s | Combustible: %s",
                modoConduccion.getEtiqueta(), cargaAerodinamica.getEtiqueta(),
                presionNeumaticos.getEtiqueta(), estrategiaCombustible.getEtiqueta());
    }
}
