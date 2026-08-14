package com.f1simulator.ui;

import java.util.Scanner;

/**
 * Utilidad de lectura segura desde consola: valida números y rangos para
 * que ninguna entrada inválida pueda tumbar el programa.
 * @author Equipo F1 Simulator
 */
public class LectorConsola {

    private final Scanner scanner;

    /** @param scanner scanner compartido de la aplicación */
    public LectorConsola(Scanner scanner) { this.scanner = scanner; }

    /**
     * Lee una línea de texto (puede quedar vacía si se permite).
     * @param mensaje prompt a mostrar
     * @return texto ingresado (recortado)
     */
    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    /**
     * Lee un texto obligatorio (reintenta hasta que no esté vacío).
     * @param mensaje prompt a mostrar
     * @return texto no vacío
     */
    public String leerTextoObligatorio(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (!texto.isBlank()) return texto;
            System.out.println("  ⚠ El valor no puede estar vacío.");
        }
    }

    /**
     * Lee un entero validado dentro de un rango.
     * @param mensaje prompt a mostrar
     * @param min     mínimo permitido (inclusive)
     * @param max     máximo permitido (inclusive)
     * @return entero válido
     */
    public int leerEntero(String mensaje, int min, int max) {
        while (true) {
            try {
                String linea = leerTexto(mensaje);
                int valor = Integer.parseInt(linea);
                if (valor < min || valor > max) {
                    System.out.printf("  ⚠ Debe estar entre %d y %d.%n", min, max);
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Ingrese un número entero válido.");
            }
        }
    }

    /**
     * Lee un entero opcional: vacío devuelve el valor por defecto.
     * @param mensaje       prompt a mostrar
     * @param porDefecto    valor si el usuario deja vacío
     * @return entero ingresado o el valor por defecto
     */
    public int leerEnteroOpcional(String mensaje, int porDefecto) {
        while (true) {
            String linea = leerTexto(mensaje);
            if (linea.isBlank()) return porDefecto;
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Ingrese un número entero o deje vacío.");
            }
        }
    }

    /**
     * Lee un double validado y positivo (vacío devuelve el valor por defecto).
     * @param mensaje    prompt a mostrar
     * @param porDefecto valor si el usuario deja vacío
     * @return double válido
     */
    public double leerDoubleOpcional(String mensaje, double porDefecto) {
        while (true) {
            String linea = leerTexto(mensaje);
            if (linea.isBlank()) return porDefecto;
            try {
                return Double.parseDouble(linea.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Ingrese un número válido o deje vacío.");
            }
        }
    }

    /**
     * Muestra las opciones de un enum y devuelve la elegida.
     * @param titulo   título de la selección
     * @param opciones valores del enum
     * @param <T>      tipo del enum
     * @return valor seleccionado
     */
    public <T extends Enum<T>> T elegirOpcion(String titulo, T[] opciones) {
        System.out.println(titulo);
        for (int i = 0; i < opciones.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, opciones[i]);
        }
        int eleccion = leerEntero("Opción: ", 1, opciones.length);
        return opciones[eleccion - 1];
    }
}
