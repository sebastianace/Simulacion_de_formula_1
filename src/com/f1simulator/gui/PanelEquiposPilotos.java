package com.f1simulator.gui;

import com.f1simulator.model.Piloto;
import com.f1simulator.service.GestionEquipos;
import com.f1simulator.service.GestionPilotos;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.Comparator;
import java.util.List;

/**
 * Panel gráfico de gestión de equipos y pilotos (HU-1 a HU-4): lista los
 * pilotos con su equipo, rol y estadísticas, y permite buscarlos por
 * nombre o equipo. Consume los mismos servicios que la interfaz de
 * consola: la lógica de negocio no se duplica.
 * @author Equipo F1 Simulator
 */
public class PanelEquiposPilotos extends JPanel {

    private final GestionEquipos gestionEquipos;
    private final GestionPilotos gestionPilotos;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private JTextField campoBusqueda;
    private final JLabel contador;

    /**
     * @param gestionEquipos servicio de equipos
     * @param gestionPilotos servicio de pilotos
     */
    public PanelEquiposPilotos(GestionEquipos gestionEquipos, GestionPilotos gestionPilotos) {
        this.gestionEquipos = gestionEquipos;
        this.gestionPilotos = gestionPilotos;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaF1.FONDO);
        TemaF1.conMargen(this, 20);

        add(construirCabecera(), BorderLayout.NORTH);

        modelo = ComponentesF1.modelo("ID", "Piloto", "Equipo", "Rol", "Habilidad", "Experiencia", "Agresividad");
        tabla = ComponentesF1.tabla(modelo);
        add(ComponentesF1.conScroll(tabla), BorderLayout.CENTER);

        contador = TemaF1.subtitulo("");
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pie.setBackground(TemaF1.FONDO);
        pie.add(contador);
        add(pie, BorderLayout.SOUTH);

        recargar();
    }

    private JPanel construirCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(0, 10));
        cabecera.setBackground(TemaF1.FONDO);

        JPanel titulos = new JPanel(new BorderLayout());
        titulos.setBackground(TemaF1.FONDO);
        titulos.add(TemaF1.titulo("Equipos y pilotos"), BorderLayout.NORTH);
        titulos.add(TemaF1.subtitulo("Parrilla completa con rol, habilidad, experiencia y agresividad"), BorderLayout.SOUTH);
        cabecera.add(titulos, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barra.setBackground(TemaF1.PANEL);
        barra.setBorder(TemaF1.bordeTarjeta());

        JLabel etiqueta = new JLabel("Buscar:");
        etiqueta.setForeground(TemaF1.TEXTO);
        etiqueta.setFont(TemaF1.FUENTE);
        barra.add(etiqueta);

        campoBusqueda = new JTextField(18);
        campoBusqueda.setBackground(TemaF1.PANEL_CLARO);
        campoBusqueda.setForeground(TemaF1.TEXTO);
        campoBusqueda.setCaretColor(TemaF1.TEXTO);
        campoBusqueda.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        barra.add(campoBusqueda);

        JButton porNombre = TemaF1.botonSecundario("Por nombre");
        porNombre.addActionListener(e -> buscar(false));
        barra.add(porNombre);

        JButton porEquipo = TemaF1.botonSecundario("Por equipo");
        porEquipo.addActionListener(e -> buscar(true));
        barra.add(porEquipo);

        JButton verTodos = TemaF1.botonPrimario("Ver todos");
        verTodos.addActionListener(e -> { campoBusqueda.setText(""); recargar(); });
        barra.add(verTodos);

        cabecera.add(barra, BorderLayout.SOUTH);
        return cabecera;
    }

    private void buscar(boolean porEquipo) {
        String texto = campoBusqueda.getText().trim();
        if (texto.isEmpty()) { recargar(); return; }
        List<Piloto> resultados = gestionPilotos.buscar(texto, porEquipo);
        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Sin coincidencias para \"" + texto + "\".", "Búsqueda",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        poblar(resultados);
    }

    private void recargar() {
        poblar(gestionPilotos.listar().stream()
                .sorted(Comparator.comparingInt(Piloto::getId))
                .toList());
    }

    private void poblar(List<Piloto> pilotos) {
        modelo.setRowCount(0);
        for (Piloto p : pilotos) {
            modelo.addRow(new Object[]{
                    p.getId(), p.getNombre(), p.getEquipo(), p.getRol().getEtiqueta(),
                    p.getHabilidad(), p.getExperiencia() + " años", p.getAgresividad()
            });
        }
        contador.setText(pilotos.size() + " pilotos · "
                + gestionEquipos.listar().size() + " escuderías");
    }
}
