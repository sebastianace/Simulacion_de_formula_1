package com.f1simulator.gui;

import com.f1simulator.model.Vehiculo;
import com.f1simulator.service.ContextoSimulacion;
import com.f1simulator.service.GestionVehiculos;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel gráfico de vehículos (HU-5 a HU-9): lista los monoplazas, permite
 * seleccionar dos o más para compararlos lado a lado y fijar el vehículo
 * que competirá con la configuración del usuario en la clasificación.
 * @author Equipo F1 Simulator
 */
public class PanelVehiculos extends JPanel {

    private final GestionVehiculos gestionVehiculos;
    private final ContextoSimulacion contexto;
    private final Runnable alSeleccionar;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JTextArea areaComparacion;

    /**
     * @param gestionVehiculos servicio de vehículos
     * @param contexto         estado de la sesión
     * @param alSeleccionar    callback para refrescar la barra de estado
     */
    public PanelVehiculos(GestionVehiculos gestionVehiculos, ContextoSimulacion contexto,
                          Runnable alSeleccionar) {
        this.gestionVehiculos = gestionVehiculos;
        this.contexto = contexto;
        this.alSeleccionar = alSeleccionar;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaF1.FONDO);
        TemaF1.conMargen(this, 20);

        JPanel titulos = new JPanel(new BorderLayout());
        titulos.setBackground(TemaF1.FONDO);
        titulos.add(TemaF1.titulo("Vehículos"), BorderLayout.NORTH);
        titulos.add(TemaF1.subtitulo("Selecciona varias filas (Ctrl+clic) para comparar, o una para llevarla a la simulación"),
                BorderLayout.SOUTH);
        add(titulos, BorderLayout.NORTH);

        modelo = ComponentesF1.modelo("Modelo", "Equipo", "Motor", "Vel. máx (km/h)", "0-100 (s)");
        tabla = ComponentesF1.tabla(modelo);
        tabla.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        add(ComponentesF1.conScroll(tabla), BorderLayout.CENTER);

        areaComparacion = new JTextArea(9, 20);
        areaComparacion.setEditable(false);
        areaComparacion.setBackground(TemaF1.PANEL);
        areaComparacion.setForeground(TemaF1.TEXTO);
        areaComparacion.setFont(TemaF1.FUENTE_MONO);
        areaComparacion.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane scrollComparacion = new JScrollPane(areaComparacion);
        scrollComparacion.setPreferredSize(new Dimension(0, 190));
        scrollComparacion.setBorder(javax.swing.BorderFactory.createLineBorder(TemaF1.PANEL_CLARO, 1));

        JPanel sur = new JPanel(new BorderLayout(0, 10));
        sur.setBackground(TemaF1.FONDO);
        sur.add(construirBotones(), BorderLayout.NORTH);
        sur.add(scrollComparacion, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        recargar();
    }

    private JPanel construirBotones() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setBackground(TemaF1.FONDO);

        JButton especificaciones = TemaF1.botonSecundario("Ver especificaciones");
        especificaciones.addActionListener(e -> verEspecificaciones());
        barra.add(especificaciones);

        JButton comparar = TemaF1.botonSecundario("Comparar seleccionados");
        comparar.addActionListener(e -> comparar());
        barra.add(comparar);

        JButton seleccionar = TemaF1.botonPrimario("Usar en la simulación");
        seleccionar.addActionListener(e -> seleccionar());
        barra.add(seleccionar);

        return barra;
    }

    private void verEspecificaciones() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { avisoSeleccion(); return; }
        String modeloSel = String.valueOf(modelo.getValueAt(fila, 0));
        areaComparacion.setText(gestionVehiculos.especificaciones(
                gestionVehiculos.buscarPorModelo(modeloSel)));
        areaComparacion.setCaretPosition(0);
    }

    private void comparar() {
        int[] filas = tabla.getSelectedRows();
        if (filas.length < 2) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona al menos dos vehículos (Ctrl+clic) para compararlos.",
                    "Comparación", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        List<String> modelos = new ArrayList<>();
        for (int fila : filas) {
            modelos.add(String.valueOf(modelo.getValueAt(fila, 0)));
        }
        areaComparacion.setText(gestionVehiculos.comparar(modelos));
        areaComparacion.setCaretPosition(0);
    }

    private void seleccionar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { avisoSeleccion(); return; }
        String modeloSel = String.valueOf(modelo.getValueAt(fila, 0));
        Vehiculo vehiculo = gestionVehiculos.buscarPorModelo(modeloSel);
        contexto.setVehiculoSeleccionado(vehiculo);
        if (alSeleccionar != null) alSeleccionar.run();
        JOptionPane.showMessageDialog(this,
                "Vehículo seleccionado para la simulación:\n" + vehiculo.getModelo()
                        + " (" + vehiculo.getEquipo() + ")",
                "Selección", JOptionPane.INFORMATION_MESSAGE);
    }

    private void avisoSeleccion() {
        JOptionPane.showMessageDialog(this, "Primero selecciona un vehículo en la tabla.",
                "Sin selección", JOptionPane.WARNING_MESSAGE);
    }

    private void recargar() {
        modelo.setRowCount(0);
        for (Vehiculo v : gestionVehiculos.listar()) {
            modelo.addRow(new Object[]{
                    v.getModelo(), v.getEquipo(), v.getMotor(),
                    v.getVelocidadMaximaKmh(), String.format("%.1f", v.getAceleracion0a100())
            });
        }
    }
}
