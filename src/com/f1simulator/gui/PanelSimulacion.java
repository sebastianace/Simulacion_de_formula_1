package com.f1simulator.gui;

import com.f1simulator.model.Clima;
import com.f1simulator.model.RegistroTiempo;
import com.f1simulator.model.ResultadoClasificacion;
import com.f1simulator.service.ContextoSimulacion;
import com.f1simulator.service.SimuladorClasificacion;
import com.f1simulator.util.FormateadorTiempo;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Panel gráfico de simulación (HU-21 a HU-24). Sortea el clima, procesa la
 * <b>cola de salida a pista</b> (Queue/ArrayDeque) piloto por piloto y va
 * mostrando cada tiempo en cuanto se marca, gracias al patrón observador
 * del simulador. Al terminar presenta la tabla ordenada con la pole
 * resaltada. La simulación corre en un {@link SwingWorker} para no
 * congelar la interfaz durante la animación.
 * @author Equipo F1 Simulator
 */
public class PanelSimulacion extends JPanel {

    private final SimuladorClasificacion simulador;
    private final ContextoSimulacion contexto;

    private final JLabel estadoCircuito = new JLabel();
    private final JLabel estadoClima = new JLabel();
    private final JLabel estadoPole = new JLabel();
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JButton botonSimular;

    /**
     * @param simulador motor de simulación con cola de salida a pista
     * @param contexto  estado de la sesión
     */
    public PanelSimulacion(SimuladorClasificacion simulador, ContextoSimulacion contexto) {
        this.simulador = simulador;
        this.contexto = contexto;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaF1.FONDO);
        TemaF1.conMargen(this, 20);

        add(construirCabecera(), BorderLayout.NORTH);

        modelo = ComponentesF1.modelo("Pos", "Piloto", "Equipo", "Tiempo", "Delta");
        tabla = ComponentesF1.tabla(modelo);
        for (int col = 0; col < tabla.getColumnCount(); col++) {
            tabla.getColumnModel().getColumn(col)
                    .setCellRenderer(ComponentesF1.rendererClasificacion(0));
        }
        add(ComponentesF1.conScroll(tabla), BorderLayout.CENTER);

        botonSimular = TemaF1.botonPrimario("🏁  Lanzar clasificación");
        botonSimular.addActionListener(e -> lanzar());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pie.setBackground(TemaF1.FONDO);
        pie.add(botonSimular);
        add(pie, BorderLayout.SOUTH);
    }

    private JPanel construirCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(0, 10));
        cabecera.setBackground(TemaF1.FONDO);

        JPanel titulos = new JPanel(new BorderLayout());
        titulos.setBackground(TemaF1.FONDO);
        titulos.add(TemaF1.titulo("Sesión de clasificación"), BorderLayout.NORTH);
        titulos.add(TemaF1.subtitulo("Los pilotos salen del pit lane uno a uno (cola FIFO) y marcan su tiempo"),
                BorderLayout.SOUTH);
        cabecera.add(titulos, BorderLayout.NORTH);

        JPanel tarjeta = new JPanel(new java.awt.GridLayout(3, 1, 0, 6));
        tarjeta.setBackground(TemaF1.PANEL);
        tarjeta.setBorder(TemaF1.bordeTarjeta());
        estadoCircuito.setFont(TemaF1.FUENTE_BOLD);
        estadoCircuito.setForeground(TemaF1.TEXTO);
        estadoClima.setFont(TemaF1.FUENTE);
        estadoClima.setForeground(TemaF1.TEXTO_TENUE);
        estadoPole.setFont(TemaF1.FUENTE_BOLD);
        estadoPole.setForeground(TemaF1.ORO);
        tarjeta.add(estadoCircuito);
        tarjeta.add(estadoClima);
        tarjeta.add(estadoPole);
        cabecera.add(tarjeta, BorderLayout.SOUTH);

        return cabecera;
    }

    /** Refresca la cabecera con el estado actual de la sesión. */
    public void refrescar() {
        estadoCircuito.setText(contexto.getCircuitoSeleccionado() == null
                ? "⚠ Selecciona un circuito en la pestaña Circuitos antes de simular."
                : "Circuito: " + contexto.getCircuitoSeleccionado().getNombre());
        estadoClima.setText(contexto.getVehiculoSeleccionado() == null
                ? "Sin vehículo propio seleccionado: toda la parrilla usará configuración por defecto."
                : "Tu vehículo: " + contexto.getVehiculoSeleccionado().getModelo()
                  + (contexto.getConfiguracionActiva() != null
                     ? " · " + contexto.getConfiguracionActiva() : " · sin configurar"));
        estadoPole.setText("");
    }

    private void lanzar() {
        if (contexto.getCircuitoSeleccionado() == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un circuito en la pestaña Circuitos antes de simular.",
                    "Falta el circuito", JOptionPane.WARNING_MESSAGE);
            return;
        }
        modelo.setRowCount(0);
        botonSimular.setEnabled(false);

        Clima clima = simulador.generarClimaAleatorio();   // HU-21
        estadoClima.setText("Clima sorteado para la sesión: " + clima.getEtiqueta());
        estadoPole.setText("Los pilotos están saliendo a pista...");

        // La simulación (y su animación) corre fuera del hilo de la interfaz.
        new SwingWorker<ResultadoClasificacion, Object[]>() {
            @Override
            protected ResultadoClasificacion doInBackground() {
                return simulador.simular(clima, (piloto, tiempo, pendientes) -> {
                    publish(new Object[]{piloto.getNombre(), piloto.getEquipo(), tiempo, pendientes});
                    try {
                        Thread.sleep(70);   // ritmo de salida a pista para que se vea la cola
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                });
            }

            @Override
            protected void process(List<Object[]> salidas) {
                // Muestra el "boletín" en vivo: cada piloto que sale del pit lane.
                Object[] ultima = salidas.get(salidas.size() - 1);
                estadoPole.setText(String.format("En pista: %s (%s) marcó %s · %d en el pit lane",
                        ultima[0], ultima[1],
                        FormateadorTiempo.formatear((double) ultima[2]), ultima[3]));
            }

            @Override
            protected void done() {
                try {
                    mostrarResultado(get());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PanelSimulacion.this,
                            "No se pudo completar la simulación: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    botonSimular.setEnabled(true);
                }
            }
        }.execute();
    }

    private void mostrarResultado(ResultadoClasificacion resultado) {
        double pole = resultado.getPole().getTiempoSegundos();
        modelo.setRowCount(0);
        for (RegistroTiempo r : resultado.getTabla()) {
            String delta = r.getPosicion() == 1 ? "POLE"
                    : FormateadorTiempo.delta(r.getTiempoSegundos(), pole);
            modelo.addRow(new Object[]{
                    r.getPosicion(), r.getNombrePiloto(), r.getEquipo(),
                    FormateadorTiempo.formatear(r.getTiempoSegundos()), delta
            });
        }
        estadoPole.setText("POLE POSITION: " + resultado.getPole().getNombrePiloto()
                + " (" + resultado.getPole().getEquipo() + ") con "
                + FormateadorTiempo.formatear(pole)
                + "  ·  Clima: " + resultado.getClima().getEtiqueta());
    }
}
