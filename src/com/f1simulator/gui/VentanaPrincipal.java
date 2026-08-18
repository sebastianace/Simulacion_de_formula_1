package com.f1simulator.gui;

import com.f1simulator.service.ConfiguradorVehiculo;
import com.f1simulator.service.ContextoSimulacion;
import com.f1simulator.service.GestionCircuitos;
import com.f1simulator.service.GestionEquipos;
import com.f1simulator.service.GestionPilotos;
import com.f1simulator.service.GestionVehiculos;
import com.f1simulator.service.HistorialService;
import com.f1simulator.service.SimuladorClasificacion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 * Ventana principal de la interfaz gráfica: organiza los seis módulos del
 * sistema en pestañas y mantiene una barra de estado con el circuito y el
 * vehículo seleccionados. Comparte exactamente los mismos servicios que la
 * interfaz de consola, demostrando que la arquitectura en capas permite
 * intercambiar la capa de presentación sin tocar la lógica de negocio.
 * @author Equipo F1 Simulator
 */
public class VentanaPrincipal extends JFrame {

    private final ContextoSimulacion contexto;
    private final JLabel barraEstado = new JLabel();
    private final PanelConfiguracion panelConfiguracion;
    private final PanelSimulacion panelSimulacion;

    /**
     * Construye la ventana ensamblando un panel por servicio.
     * @param gestionEquipos    servicio de equipos
     * @param gestionPilotos    servicio de pilotos
     * @param gestionVehiculos  servicio de vehículos
     * @param gestionCircuitos  servicio de circuitos
     * @param configurador      servicio de configuración
     * @param simulador         motor de simulación
     * @param historialService  servicio de historial
     * @param contexto          estado de la sesión
     */
    public VentanaPrincipal(GestionEquipos gestionEquipos, GestionPilotos gestionPilotos,
                            GestionVehiculos gestionVehiculos, GestionCircuitos gestionCircuitos,
                            ConfiguradorVehiculo configurador, SimuladorClasificacion simulador,
                            HistorialService historialService, ContextoSimulacion contexto) {
        super("Simulación de Fórmula 1 · Qualifying");
        this.contexto = contexto;

        this.panelConfiguracion = new PanelConfiguracion(configurador, contexto, this::actualizarEstado);
        this.panelSimulacion = new PanelSimulacion(simulador, contexto);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setBackground(TemaF1.FONDO);
        pestanas.setForeground(Color.WHITE);
        pestanas.setFont(TemaF1.FUENTE_BOLD);

        pestanas.addTab("Equipos y pilotos", new PanelEquiposPilotos(gestionEquipos, gestionPilotos));
        pestanas.addTab("Vehículos", new PanelVehiculos(gestionVehiculos, contexto, this::actualizarEstado));
        pestanas.addTab("Circuitos", new PanelCircuitos(gestionCircuitos, contexto, this::actualizarEstado));
        pestanas.addTab("Configuración", panelConfiguracion);
        pestanas.addTab("Clasificación", panelSimulacion);
        pestanas.addTab("Historial", new PanelHistorial(historialService, gestionCircuitos));

        // Refrescar los paneles dependientes del estado al entrar en ellos.
        pestanas.addChangeListener(e -> {
            java.awt.Component sel = pestanas.getSelectedComponent();
            if (sel == panelConfiguracion) panelConfiguracion.refrescar();
            if (sel == panelSimulacion) panelSimulacion.refrescar();
        });

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(TemaF1.FONDO);
        raiz.add(construirEncabezado(), BorderLayout.NORTH);
        raiz.add(pestanas, BorderLayout.CENTER);
        raiz.add(construirBarraEstado(), BorderLayout.SOUTH);

        setContentPane(raiz);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(960, 640));
        setSize(1120, 720);
        setLocationRelativeTo(null);
        actualizarEstado();
    }

    private JPanel construirEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(TemaF1.ROJO);
        encabezado.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel titulo = new JLabel("🏎  SIMULACIÓN DE FÓRMULA 1");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);
        JLabel lema = new JLabel("Qualifying · persistencia en memoria");
        lema.setFont(TemaF1.FUENTE);
        lema.setForeground(new Color(0xFF, 0xD9, 0xD6));
        lema.setHorizontalAlignment(JLabel.RIGHT);
        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(lema, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel construirBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(new Color(0x10, 0x10, 0x18));
        barra.setBorder(new EmptyBorder(8, 20, 8, 20));
        barraEstado.setFont(TemaF1.FUENTE);
        barraEstado.setForeground(TemaF1.TEXTO_TENUE);
        barra.add(barraEstado, BorderLayout.WEST);
        return barra;
    }

    private void actualizarEstado() {
        String circuito = contexto.getCircuitoSeleccionado() == null
                ? "(sin seleccionar)" : contexto.getCircuitoSeleccionado().getNombre();
        String vehiculo = contexto.getVehiculoSeleccionado() == null
                ? "(sin seleccionar)" : contexto.getVehiculoSeleccionado().getModelo();
        barraEstado.setText("Circuito: " + circuito + "     |     Vehículo: " + vehiculo);
    }

    /**
     * Aplica un aspecto uniforme (look and feel del sistema) y muestra la
     * ventana en el hilo de despacho de eventos de Swing.
     * @param fabrica proveedor de la ventana ya ensamblada con servicios
     */
    public static void lanzar(java.util.function.Supplier<VentanaPrincipal> fabrica) {
        // Se evita el look and feel nativo de Windows porque sobrescribe los
        // colores del tema oscuro (cabeceras y combos se pintaban en blanco).
        // Con el look and feel multiplataforma respetamos la paleta F1.
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorada) {
            // Si falla, se usa el look and feel por defecto de Swing.
        }
        UIManager.put("ComboBox.background", TemaF1.PANEL_CLARO);
        UIManager.put("ComboBox.foreground", TemaF1.TEXTO);
        UIManager.put("ComboBox.selectionBackground", TemaF1.ROJO_OSCURO);
        UIManager.put("ComboBox.selectionForeground", java.awt.Color.WHITE);
        UIManager.put("TableHeader.background", TemaF1.ROJO);
        UIManager.put("TableHeader.foreground", java.awt.Color.WHITE);
                try {
            SwingUtilities.invokeAndWait(() -> fabrica.get().setVisible(true));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
