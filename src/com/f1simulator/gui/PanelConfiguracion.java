package com.f1simulator.gui;

import com.f1simulator.model.CargaAerodinamica;
import com.f1simulator.model.ConfiguracionVehiculo;
import com.f1simulator.model.EstrategiaCombustible;
import com.f1simulator.model.ModoConduccion;
import com.f1simulator.model.PresionNeumaticos;
import com.f1simulator.service.ConfiguradorVehiculo;
import com.f1simulator.service.ContextoSimulacion;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Optional;

/**
 * Panel gráfico de configuración del vehículo (HU-16 a HU-20): expone el
 * modo de conducción, la carga aerodinámica, la presión de neumáticos y la
 * estrategia de combustible como listas desplegables, guarda la
 * configuración automáticamente y ofrece reutilizar la última guardada.
 * @author Equipo F1 Simulator
 */
public class PanelConfiguracion extends JPanel {

    private final ConfiguradorVehiculo configurador;
    private final ContextoSimulacion contexto;
    private final Runnable alConfigurar;

    private final JComboBox<ModoConduccion> comboModo = new JComboBox<>(ModoConduccion.values());
    private final JComboBox<CargaAerodinamica> comboAero = new JComboBox<>(CargaAerodinamica.values());
    private final JComboBox<PresionNeumaticos> comboPresion = new JComboBox<>(PresionNeumaticos.values());
    private final JComboBox<EstrategiaCombustible> comboCombustible = new JComboBox<>(EstrategiaCombustible.values());
    private final JLabel etiquetaVehiculo = new JLabel();
    private final JLabel etiquetaActiva = new JLabel();

    /**
     * @param configurador servicio de configuración
     * @param contexto     estado de la sesión
     * @param alConfigurar callback para refrescar la barra de estado
     */
    public PanelConfiguracion(ConfiguradorVehiculo configurador, ContextoSimulacion contexto,
                              Runnable alConfigurar) {
        this.configurador = configurador;
        this.contexto = contexto;
        this.alConfigurar = alConfigurar;
        setLayout(new BorderLayout(0, 16));
        setBackground(TemaF1.FONDO);
        TemaF1.conMargen(this, 20);

        JPanel titulos = new JPanel(new BorderLayout());
        titulos.setBackground(TemaF1.FONDO);
        titulos.add(TemaF1.titulo("Configuración del vehículo"), BorderLayout.NORTH);
        titulos.add(TemaF1.subtitulo("Se guarda automáticamente y se aplica a tu vehículo en la clasificación"),
                BorderLayout.SOUTH);
        add(titulos, BorderLayout.NORTH);

        add(construirFormulario(), BorderLayout.CENTER);
        add(construirPie(), BorderLayout.SOUTH);
    }

    private JPanel construirFormulario() {
        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(TemaF1.PANEL);
        tarjeta.setBorder(TemaF1.bordeTarjeta());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        estilizarCombo(comboModo);
        estilizarCombo(comboAero);
        estilizarCombo(comboPresion);
        estilizarCombo(comboCombustible);

        agregarFila(tarjeta, c, 0, "Modo de conducción", comboModo);
        agregarFila(tarjeta, c, 1, "Carga aerodinámica", comboAero);
        agregarFila(tarjeta, c, 2, "Presión de neumáticos", comboPresion);
        agregarFila(tarjeta, c, 3, "Estrategia de combustible", comboCombustible);

        return tarjeta;
    }

    private void agregarFila(JPanel panel, GridBagConstraints c, int fila, String texto,
                             JComboBox<?> combo) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(TemaF1.TEXTO);
        etiqueta.setFont(TemaF1.FUENTE_BOLD);
        c.gridx = 0; c.gridy = fila; c.weightx = 0.35;
        panel.add(etiqueta, c);
        c.gridx = 1; c.weightx = 0.65;
        panel.add(combo, c);
    }

    private void estilizarCombo(JComboBox<?> combo) {
        combo.setBackground(TemaF1.PANEL_CLARO);
        combo.setForeground(TemaF1.TEXTO);
        combo.setFont(TemaF1.FUENTE);
        combo.setPreferredSize(new Dimension(240, 32));
        // Muestra la etiqueta legible del enum (p. ej. "Conducción agresiva")
        // en lugar de su nombre en crudo (AGRESIVA).
        combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> lista, Object valor,
                                                                   int indice, boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                setText(etiquetaDe(valor));
                return this;
            }
        });
    }

    /**
     * Obtiene la etiqueta legible de cualquiera de los enums de
     * configuración mediante su método {@code getEtiqueta()}.
     * @param valor valor del enum
     * @return etiqueta legible, o el texto por defecto si no aplica
     */
    private static String etiquetaDe(Object valor) {
        if (valor instanceof ModoConduccion v) return v.getEtiqueta();
        if (valor instanceof CargaAerodinamica v) return v.getEtiqueta();
        if (valor instanceof PresionNeumaticos v) return v.getEtiqueta();
        if (valor instanceof EstrategiaCombustible v) return v.getEtiqueta();
        return String.valueOf(valor);
    }

    private JPanel construirPie() {
        JPanel pie = new JPanel(new BorderLayout(0, 12));
        pie.setBackground(TemaF1.FONDO);

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 4));
        info.setBackground(TemaF1.FONDO);
        etiquetaVehiculo.setFont(TemaF1.FUENTE);
        etiquetaVehiculo.setForeground(TemaF1.TEXTO_TENUE);
        etiquetaActiva.setFont(TemaF1.FUENTE_BOLD);
        etiquetaActiva.setForeground(TemaF1.VERDE);
        info.add(etiquetaVehiculo);
        info.add(etiquetaActiva);
        pie.add(info, BorderLayout.NORTH);

        JPanel botones = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        botones.setBackground(TemaF1.FONDO);

        JButton usarUltima = TemaF1.botonSecundario("Usar última configuración");
        usarUltima.addActionListener(e -> usarUltima());
        botones.add(usarUltima);

        JButton aplicar = TemaF1.botonPrimario("Guardar y activar");
        aplicar.addActionListener(e -> aplicar());
        botones.add(aplicar);

        pie.add(botones, BorderLayout.SOUTH);
        return pie;
    }

    /** Refresca las etiquetas de estado al mostrar el panel. */
    public void refrescar() {
        var vehiculo = contexto.getVehiculoSeleccionado();
        etiquetaVehiculo.setText(vehiculo == null
                ? "⚠ Aún no has seleccionado un vehículo (ve a la pestaña Vehículos)."
                : "Vehículo a configurar: " + vehiculo.getModelo() + " (" + vehiculo.getEquipo() + ")");
        var activa = contexto.getConfiguracionActiva();
        etiquetaActiva.setText(activa == null ? "" : "Configuración activa → " + activa);
    }

    private void aplicar() {
        if (contexto.getVehiculoSeleccionado() == null) {
            JOptionPane.showMessageDialog(this,
                    "Primero selecciona un vehículo en la pestaña Vehículos.",
                    "Sin vehículo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ConfiguracionVehiculo config = configurador.configurar(
                (ModoConduccion) comboModo.getSelectedItem(),
                (CargaAerodinamica) comboAero.getSelectedItem(),
                (PresionNeumaticos) comboPresion.getSelectedItem(),
                (EstrategiaCombustible) comboCombustible.getSelectedItem());
        if (alConfigurar != null) alConfigurar.run();
        refrescar();
        JOptionPane.showMessageDialog(this,
                "Configuración guardada y activada:\n" + config,
                "Configuración", JOptionPane.INFORMATION_MESSAGE);
    }

    private void usarUltima() {
        if (contexto.getVehiculoSeleccionado() == null) {
            JOptionPane.showMessageDialog(this,
                    "Primero selecciona un vehículo en la pestaña Vehículos.",
                    "Sin vehículo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Optional<ConfiguracionVehiculo> ultima = configurador.ultimaConfiguracion();
        if (ultima.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Todavía no hay ninguna configuración guardada.",
                    "Sin historial", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        configurador.usarUltimaConfiguracion();
        ConfiguracionVehiculo config = ultima.get();
        comboModo.setSelectedItem(config.getModoConduccion());
        comboAero.setSelectedItem(config.getCargaAerodinamica());
        comboPresion.setSelectedItem(config.getPresionNeumaticos());
        comboCombustible.setSelectedItem(config.getEstrategiaCombustible());
        if (alConfigurar != null) alConfigurar.run();
        refrescar();
        JOptionPane.showMessageDialog(this,
                "Se reutilizó la última configuración:\n" + config,
                "Configuración", JOptionPane.INFORMATION_MESSAGE);
    }
}
