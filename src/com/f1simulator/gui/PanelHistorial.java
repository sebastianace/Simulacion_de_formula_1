package com.f1simulator.gui;

import com.f1simulator.model.Circuito;
import com.f1simulator.model.ResultadoClasificacion;
import com.f1simulator.service.GestionCircuitos;
import com.f1simulator.service.HistorialService;
import com.f1simulator.util.FormateadorTiempo;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel gráfico de almacenamiento y datos (HU-25 a HU-27): consulta el
 * historial de clasificaciones de un circuito, el resumen de
 * configuraciones previas y la comparación de tiempos entre sesiones.
 * @author Equipo F1 Simulator
 */
public class PanelHistorial extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final HistorialService historialService;
    private final GestionCircuitos gestionCircuitos;
    private final JComboBox<String> comboCircuito;
    private final JTextArea salida;

    /**
     * @param historialService servicio de historial
     * @param gestionCircuitos servicio de circuitos (para poblar el combo)
     */
    public PanelHistorial(HistorialService historialService, GestionCircuitos gestionCircuitos) {
        this.historialService = historialService;
        this.gestionCircuitos = gestionCircuitos;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaF1.FONDO);
        TemaF1.conMargen(this, 20);

        JPanel titulos = new JPanel(new BorderLayout());
        titulos.setBackground(TemaF1.FONDO);
        titulos.add(TemaF1.titulo("Historial y datos"), BorderLayout.NORTH);
        titulos.add(TemaF1.subtitulo("Sesiones guardadas por circuito, configuraciones previas y comparación entre sesiones"),
                BorderLayout.SOUTH);
        add(titulos, BorderLayout.NORTH);

        salida = new JTextArea();
        salida.setEditable(false);
        salida.setBackground(TemaF1.PANEL);
        salida.setForeground(TemaF1.TEXTO);
        salida.setFont(TemaF1.FUENTE_MONO);
        salida.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JScrollPane scroll = new JScrollPane(salida);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(TemaF1.PANEL_CLARO, 1));
        add(scroll, BorderLayout.CENTER);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barra.setBackground(TemaF1.PANEL);
        barra.setBorder(TemaF1.bordeTarjeta());

        JLabel etiqueta = new JLabel("Circuito:");
        etiqueta.setForeground(TemaF1.TEXTO);
        etiqueta.setFont(TemaF1.FUENTE);
        barra.add(etiqueta);

        comboCircuito = new JComboBox<>();
        comboCircuito.setBackground(TemaF1.PANEL_CLARO);
        comboCircuito.setForeground(TemaF1.TEXTO);
        comboCircuito.setPreferredSize(new Dimension(200, 30));
        for (Circuito c : gestionCircuitos.listar()) {
            comboCircuito.addItem(c.getNombre());
        }
        barra.add(comboCircuito);

        JButton verSesiones = TemaF1.botonSecundario("Ver sesiones");
        verSesiones.addActionListener(e -> verSesiones());
        barra.add(verSesiones);

        JButton comparar = TemaF1.botonSecundario("Comparar sesiones");
        comparar.addActionListener(e -> comparar());
        barra.add(comparar);

        JButton configuraciones = TemaF1.botonPrimario("Configuraciones previas");
        configuraciones.addActionListener(e -> verConfiguraciones());
        barra.add(configuraciones);

        add(barra, BorderLayout.SOUTH);
    }

    private String circuitoSeleccionado() {
        Object sel = comboCircuito.getSelectedItem();
        return sel == null ? "" : sel.toString();
    }

    private void verSesiones() {
        String circuito = circuitoSeleccionado();
        List<ResultadoClasificacion> sesiones = historialService.sesionesDe(circuito);
        if (sesiones.isEmpty()) {
            salida.setText("Aún no hay sesiones registradas en " + circuito
                    + ".\nLanza una clasificación en la pestaña Simulación.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        int numero = 1;
        for (ResultadoClasificacion sesion : sesiones) {
            sb.append(String.format("── Sesión %d | %s | Clima: %s ──%n", numero++,
                    sesion.getFecha().format(FORMATO_FECHA), sesion.getClima().getEtiqueta()));
            sesion.getTabla().stream().limit(5).forEach(r ->
                    sb.append(String.format("  P%-2d %-22s %s%n", r.getPosicion(),
                            r.getNombrePiloto(), FormateadorTiempo.formatear(r.getTiempoSegundos()))));
            sb.append('\n');
        }
        salida.setText(sb.toString());
        salida.setCaretPosition(0);
    }

    private void comparar() {
        String circuito = circuitoSeleccionado();
        salida.setText(historialService.compararSesiones(circuito));
        salida.setCaretPosition(0);
    }

    private void verConfiguraciones() {
        String resumen = historialService.resumenConfiguraciones();
        salida.setText(resumen == null || resumen.isBlank()
                ? "Todavía no se ha guardado ninguna configuración."
                : "CONFIGURACIONES PREVIAS\n\n" + resumen);
        salida.setCaretPosition(0);
    }
}
