package com.f1simulator.gui;

import com.f1simulator.model.Circuito;
import com.f1simulator.service.ContextoSimulacion;
import com.f1simulator.service.GestionCircuitos;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * Panel gráfico de circuitos (HU-10 a HU-15): lista los trazados con su
 * información, muestra estadísticas, récord, ganadores históricos y el
 * impacto del circuito en desgaste y consumo, y permite seleccionar el
 * circuito de la sesión.
 * @author Equipo F1 Simulator
 */
public class PanelCircuitos extends JPanel {

    private final GestionCircuitos gestionCircuitos;
    private final ContextoSimulacion contexto;
    private final Runnable alSeleccionar;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JTextArea detalle;

    /**
     * @param gestionCircuitos servicio de circuitos
     * @param contexto         estado de la sesión
     * @param alSeleccionar    callback para refrescar la barra de estado
     */
    public PanelCircuitos(GestionCircuitos gestionCircuitos, ContextoSimulacion contexto,
                          Runnable alSeleccionar) {
        this.gestionCircuitos = gestionCircuitos;
        this.contexto = contexto;
        this.alSeleccionar = alSeleccionar;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaF1.FONDO);
        TemaF1.conMargen(this, 20);

        JPanel titulos = new JPanel(new BorderLayout());
        titulos.setBackground(TemaF1.FONDO);
        titulos.add(TemaF1.titulo("Circuitos"), BorderLayout.NORTH);
        titulos.add(TemaF1.subtitulo("Selecciona un circuito para ver su información y usarlo en la clasificación"),
                BorderLayout.SOUTH);
        add(titulos, BorderLayout.NORTH);

        modelo = ComponentesF1.modelo("Circuito", "País", "Longitud (km)", "Vueltas", "Clima promedio");
        tabla = ComponentesF1.tabla(modelo);
        tabla.getSelectionModel().addListSelectionListener(this::alCambiarSeleccion);

        detalle = new JTextArea();
        detalle.setEditable(false);
        detalle.setBackground(TemaF1.PANEL);
        detalle.setForeground(TemaF1.TEXTO);
        detalle.setFont(TemaF1.FUENTE_MONO);
        detalle.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane scrollDetalle = new JScrollPane(detalle);
        scrollDetalle.setPreferredSize(new Dimension(0, 200));
        scrollDetalle.setBorder(javax.swing.BorderFactory.createLineBorder(TemaF1.PANEL_CLARO, 1));

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setBackground(TemaF1.FONDO);
        centro.add(ComponentesF1.conScroll(tabla), BorderLayout.CENTER);
        centro.add(scrollDetalle, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        add(construirBotones(), BorderLayout.SOUTH);
        recargar();
    }

    private JPanel construirBotones() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setBackground(TemaF1.FONDO);

        JButton ganadores = TemaF1.botonSecundario("Ganadores");
        ganadores.addActionListener(e -> mostrarGanadores());
        barra.add(ganadores);

        JButton impacto = TemaF1.botonSecundario("Impacto del trazado");
        impacto.addActionListener(e -> mostrarImpacto());
        barra.add(impacto);

        JButton seleccionar = TemaF1.botonPrimario("Usar en la simulación");
        seleccionar.addActionListener(e -> seleccionar());
        barra.add(seleccionar);

        return barra;
    }

    private Circuito circuitoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Primero selecciona un circuito en la tabla.",
                    "Sin selección", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return gestionCircuitos.buscarPorNombre(String.valueOf(modelo.getValueAt(fila, 0)));
    }

    private void alCambiarSeleccion(ListSelectionEvent evento) {
        if (evento.getValueIsAdjusting()) return;
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        Circuito c = gestionCircuitos.buscarPorNombre(String.valueOf(modelo.getValueAt(fila, 0)));
        StringBuilder sb = new StringBuilder();
        sb.append("ESTADÍSTICAS · ").append(c.getNombre().toUpperCase()).append('\n');
        sb.append(String.format("País: %s%n", c.getPais()));
        sb.append(String.format("Longitud: %.3f km | Vueltas: %d | Distancia total: %.1f km%n",
                c.getLongitudKm(), c.getVueltas(), c.getLongitudKm() * c.getVueltas()));
        sb.append(String.format("Descripción: %s%n", c.getDescripcion()));
        sb.append(String.format("Récord de vuelta: %s%n",
                c.getRecordVuelta() != null ? c.getRecordVuelta() : "Sin registrar"));
        sb.append(String.format("Clima promedio: %s", c.getClimaPromedio().getEtiqueta()));
        detalle.setText(sb.toString());
        detalle.setCaretPosition(0);
    }

    private void mostrarGanadores() {
        Circuito c = circuitoSeleccionado();
        if (c == null) return;
        var historial = gestionCircuitos.historialGanadores(c);
        String texto = historial.isEmpty() ? "Sin ganadores registrados."
                : String.join("\n", historial);
        detalle.setText("GANADORES · " + c.getNombre().toUpperCase() + "\n" + texto);
        detalle.setCaretPosition(0);
    }

    private void mostrarImpacto() {
        Circuito c = circuitoSeleccionado();
        if (c == null) return;
        detalle.setText("IMPACTO DEL CIRCUITO · " + c.getNombre().toUpperCase() + "\n"
                + gestionCircuitos.explicarImpacto(c));
        detalle.setCaretPosition(0);
    }

    private void seleccionar() {
        Circuito c = circuitoSeleccionado();
        if (c == null) return;
        contexto.setCircuitoSeleccionado(c);
        if (alSeleccionar != null) alSeleccionar.run();
        JOptionPane.showMessageDialog(this,
                "Circuito seleccionado para la simulación:\n" + c.getNombre(),
                "Selección", JOptionPane.INFORMATION_MESSAGE);
    }

    private void recargar() {
        modelo.setRowCount(0);
        for (Circuito c : gestionCircuitos.listar()) {
            modelo.addRow(new Object[]{
                    c.getNombre(), c.getPais(), String.format("%.3f", c.getLongitudKm()),
                    c.getVueltas(), c.getClimaPromedio().getEtiqueta()
            });
        }
    }
}
