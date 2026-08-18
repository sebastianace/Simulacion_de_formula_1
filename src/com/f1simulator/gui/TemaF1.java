package com.f1simulator.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Paleta y utilidades visuales del tema "pit wall" de Fórmula 1 (carbono y
 * rojo racing). Centraliza colores y tipografías para que toda la interfaz
 * gráfica tenga una identidad coherente, igual que {@code Constantes}
 * centraliza los coeficientes de la simulación.
 * @author Equipo F1 Simulator
 */
public final class TemaF1 {

    /** Fondo principal de la aplicación (carbono). */
    public static final Color FONDO = new Color(0x15, 0x15, 0x1E);
    /** Fondo de tarjetas y paneles secundarios. */
    public static final Color PANEL = new Color(0x20, 0x20, 0x2C);
    /** Fondo de campos y filas alternas. */
    public static final Color PANEL_CLARO = new Color(0x2A, 0x2A, 0x38);
    /** Rojo racing distintivo de F1. */
    public static final Color ROJO = new Color(0xE1, 0x06, 0x00);
    /** Rojo más oscuro para estados presionados. */
    public static final Color ROJO_OSCURO = new Color(0xA5, 0x04, 0x00);
    /** Texto principal (casi blanco). */
    public static final Color TEXTO = new Color(0xEC, 0xEC, 0xF2);
    /** Texto secundario atenuado. */
    public static final Color TEXTO_TENUE = new Color(0x9A, 0x9A, 0xA5);
    /** Verde para deltas favorables / confirmaciones. */
    public static final Color VERDE = new Color(0x35, 0xC7, 0x59);
    /** Amarillo para la fila de pole. */
    public static final Color ORO = new Color(0xF5, 0xC5, 0x18);

    /** Tipografía base para texto de interfaz. */
    public static final Font FUENTE = new Font("SansSerif", Font.PLAIN, 14);
    /** Tipografía en negrita para títulos y encabezados. */
    public static final Font FUENTE_BOLD = new Font("SansSerif", Font.BOLD, 14);
    /** Tipografía monoespaciada para tiempos y tablas técnicas. */
    public static final Font FUENTE_MONO = new Font("Monospaced", Font.PLAIN, 13);

    private TemaF1() { }

    /**
     * Crea un título de sección con el estilo de la aplicación.
     * @param texto texto del título
     * @return etiqueta estilizada
     */
    public static JLabel titulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 20));
        etiqueta.setForeground(TEXTO);
        return etiqueta;
    }

    /**
     * Crea una etiqueta secundaria (texto atenuado).
     * @param texto texto a mostrar
     * @return etiqueta estilizada
     */
    public static JLabel subtitulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(FUENTE);
        etiqueta.setForeground(TEXTO_TENUE);
        return etiqueta;
    }

    /**
     * Estiliza un botón como acción primaria (fondo rojo racing).
     * @param texto texto del botón
     * @return botón estilizado
     */
    public static JButton botonPrimario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOLD);
        boton.setForeground(Color.WHITE);
        boton.setBackground(ROJO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        return boton;
    }

    /**
     * Estiliza un botón como acción secundaria (contorno sobrio).
     * @param texto texto del botón
     * @return botón estilizado
     */
    public static JButton botonSecundario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE);
        boton.setForeground(TEXTO);
        boton.setBackground(PANEL_CLARO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        return boton;
    }

    /**
     * Aplica un borde con relleno interno a un componente.
     * @param componente componente a decorar
     * @param margen     margen interno en píxeles
     */
    public static void conMargen(JComponent componente, int margen) {
        componente.setBorder(BorderFactory.createEmptyBorder(margen, margen, margen, margen));
    }

    /**
     * Crea un borde de tarjeta con línea sutil y relleno interior.
     * @return borde compuesto listo para paneles
     */
    public static Border bordeTarjeta() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PANEL_CLARO, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14));
    }
}
