package com.f1simulator.gui;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Fábrica de componentes visuales reutilizables (tablas con el tema F1)
 * para evitar duplicar configuración de estilos en cada panel.
 * @author Equipo F1 Simulator
 */
public final class ComponentesF1 {

    private ComponentesF1() { }

    /**
     * Crea un modelo de tabla no editable con las columnas indicadas.
     * @param columnas nombres de columna
     * @return modelo de tabla de solo lectura
     */
    public static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;   // las tablas de datos son de solo lectura
            }
        };
    }

    /**
     * Crea una tabla estilizada con el tema F1 (fondo oscuro, filas
     * alternas, cabecera roja) a partir de un modelo.
     * @param modelo modelo de datos de la tabla
     * @return tabla estilizada
     */
    public static JTable tabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setBackground(TemaF1.PANEL);
        tabla.setForeground(TemaF1.TEXTO);
        tabla.setFont(TemaF1.FUENTE);
        tabla.setRowHeight(28);
        tabla.setGridColor(TemaF1.PANEL_CLARO);
        tabla.setSelectionBackground(TemaF1.ROJO_OSCURO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setShowVerticalLines(false);

        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setBackground(TemaF1.ROJO);
        cabecera.setOpaque(true);
        ((javax.swing.table.DefaultTableCellRenderer) cabecera.getDefaultRenderer())
                .setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cabecera.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object valor,
                    boolean sel, boolean foco, int fila, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                c.setBackground(TemaF1.ROJO);
                c.setForeground(java.awt.Color.WHITE);
                c.setFont(TemaF1.FUENTE_BOLD);
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                return c;
            }
        });
        cabecera.setForeground(Color.WHITE);
        cabecera.setFont(TemaF1.FUENTE_BOLD);
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new java.awt.Dimension(0, 34));

        // Filas alternas para legibilidad
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccion,
                                                           boolean foco, int fila, int columna) {
                Component c = super.getTableCellRendererComponent(t, valor, seleccion, foco, fila, columna);
                if (!seleccion) {
                    c.setBackground(fila % 2 == 0 ? TemaF1.PANEL : TemaF1.PANEL_CLARO);
                    c.setForeground(TemaF1.TEXTO);
                }
                return c;
            }
        });
        return tabla;
    }

    /**
     * Envuelve una tabla en un panel con barra de desplazamiento estilizado.
     * @param tabla tabla a envolver
     * @return panel con scroll
     */
    public static JScrollPane conScroll(JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(TemaF1.PANEL);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(TemaF1.PANEL_CLARO, 1));
        return scroll;
    }

    /**
     * Renderer especial para la tabla de clasificación: resalta la fila de
     * la pole (posición 1) con fondo dorado y texto oscuro.
     * @param columnaPosicion índice de la columna que contiene la posición
     * @return renderer configurado
     */
    public static DefaultTableCellRenderer rendererClasificacion(int columnaPosicion) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccion,
                                                           boolean foco, int fila, int columna) {
                Component c = super.getTableCellRendererComponent(t, valor, seleccion, foco, fila, columna);
                Object pos = t.getValueAt(fila, columnaPosicion);
                boolean esPole = "1".equals(String.valueOf(pos));
                if (esPole && !seleccion) {
                    c.setBackground(TemaF1.ORO);
                    c.setForeground(new Color(0x1A, 0x1A, 0x24));
                    c.setFont(TemaF1.FUENTE_BOLD);
                } else if (!seleccion) {
                    c.setBackground(fila % 2 == 0 ? TemaF1.PANEL : TemaF1.PANEL_CLARO);
                    c.setForeground(TemaF1.TEXTO);
                    c.setFont(columna >= 3 ? TemaF1.FUENTE_MONO : TemaF1.FUENTE);
                }
                return c;
            }
        };
    }
}
