package ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.SwingWorker;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
/**
 * Pantalla visual editable desde Eclipse WindowBuilder (Swing Designer).
 *
 * Esta versión usa únicamente componentes Swing estándar y layouts nulos
 * dentro de paneles normales para que WindowBuilder permita arrastrar,
 * redimensionar y renombrar los componentes desde la pestaña Design.
 *
 * No contiene reglas de negocio, cálculos, listeners ni persistencia.
 */
public class GrifoTurnoApp extends JFrame {

    private static final long serialVersionUID = 1L;

    /* Paleta visual: clara, suave y con suficiente contraste para leerla bien. */
    private static final Color COLOR_GREEN = new Color(105, 151, 91);
    private static final Color COLOR_ORANGE = new Color(194, 103, 61);
    private static final Color COLOR_PURPLE = new Color(122, 88, 164);
    private static final Color COLOR_BLUE = new Color(77, 119, 174);
    private static final Color COLOR_NAVY = new Color(49, 88, 128);
    private static final Color COLOR_LIME = new Color(222, 245, 176);
    private static final Color COLOR_PALE_GREEN = new Color(229, 242, 224);
    private static final Color COLOR_PEACH = new Color(248, 210, 183);
    private static final Color COLOR_LAVENDER = new Color(235, 226, 246);
    private static final Color COLOR_SOFT_GRAY = new Color(247, 249, 251);
    private static final Color COLOR_LIGHT_GRAY = new Color(228, 235, 241);
    private static final Color COLOR_YELLOW = new Color(255, 244, 169);
    private static final Color COLOR_RED = new Color(183, 62, 62);

    private static final Border CELL_BORDER =
            BorderFactory.createLineBorder(new Color(105, 116, 128), 1);

    private JPanel contentPane;
    private JPanel panelDatosGenerales;
    private JPanel panelSurtidores;
    private JPanel panelPagosDeudas;
    private JPanel panelVentaCombustibles;
    private JPanel panelAjustesCierre;
    private JPanel panelObservaciones;
    private JPanel panelKristalina;

    private JTextField txtFecha;
    private JTextField txtPrecioG90;
    private JTextField txtPrecioB5;
    private JTextField txtTurno;
    private JComboBox<String> cmbNombre;

    private JTextField txtG90InicioBloque1;
    private JTextField txtG90FinBloque1;
    private JTextField txtG90Totalbloque1;
    private JTextField txtPetroleoInicioBloque2;
    private JTextField txtPetroleoFinBloque2;
    private JTextField txtPetroleoTotalBloque2;
    private JTextField txtPetroleoInicioBloque3;
    private JTextField txtPetroleoFinBloque3;
    private JTextField txtPetroleoTotalBloque3;
    private JTextField txtG90InicioBloque4;
    private JTextField txtG90FinBloque4;
    private JTextField txtG90Totalbloque4;
    private JTextField txtG90InicioBloque5;
    private JTextField txtG90FinBloque5;
    private JTextField txtG90TotalBloque5;
    private JTextField txtPetroleoIncioBloque6;
    private JTextField txtPetroleoFinBloque6;
    private JTextField txtPetroleoTotalBloque6;

    private JTextField txtLubricanteStihlVendido;
    private JTextField txtLubricanteStihlQuedan;
    private JTextField txtLubricanteMobilVendido;
    private JTextField txtLubricanteMobilQuedan;
    private JTextField txtLubricanteHusqvarnaVendido;
    private JTextField txtLubricanteHusqvarnaQuedan;
    private JTextField txtLubricanteShellVendido;
    private JTextField txtLubricanteShellQuedan;
    private JLabel lblGalonesTotalG90;
    private JLabel lblGalonesTotalB5;

    private JTextField txtYapeTransferencia;
    private JTextField txtEfectivoEntregado;
    private JTextField txtPagoClienteNombre1;
    private JTextField txtPagoClienteMonto1;
    private JTextField txtPagoClienteNombre2;
    private JTextField txtPagoClienteMonto2;
    private JTextField txtPagoClienteNombre3;
    private JTextField txtPagoClienteMonto3;
    private JTextField txtPagoClienteNombre4;
    private JTextField txtPagoClienteMonto4;
    private JTextField txtPagoClienteNombre5;
    private JTextField txtPagoClienteMonto5;
    private JTextField txtPagoClienteNombre6;
    private JTextField txtPagoClienteMonto6;
    private JTextField txtClienteDebeNombre1;
    private JTextField txtClienteDebeMonto1;
    private JTextField txtClienteDebeNombre2;
    private JTextField txtClienteDebeMonto2;
    private JTextField txtClienteDebeNombre3;
    private JTextField txtClienteDebeMonto3;
    private JTextField txtClienteDebeNombre4;
    private JTextField txtClienteDebeMonto4;
    private JTextField txtClienteDebeNombre5;
    private JTextField txtClienteDebeMonto5;
    private JTextField txtClienteDebeNombre6;
    private JTextField txtClienteDebeMonto6;
    private JLabel lblTotalPagosClientes;
    private JLabel lblTotalClientesDeuda;

    private JTextField txtVentaG90Galones1;
    private JTextField txtVentaG90Precio1;
    private JTextField txtVentaG90Total1;
    private JTextField txtVentaG90Galones2;
    private JTextField txtVentaG90Precio2;
    private JTextField txtVentaG90Total2;
    private JTextField txtVentaG90Galones3;
    private JTextField txtVentaG90Precio3;
    private JTextField txtVentaG90Total3;
    private JTextField txtVentaG90Galones4;
    private JTextField txtVentaG90Precio4;
    private JTextField txtVentaG90Total4;
    private JTextField txtVentaG90Galones5;
    private JTextField txtVentaG90Precio5;
    private JTextField txtVentaG90Total5;
    private JTextField txtVentaG90Galones6;
    private JTextField txtVentaG90Precio6;
    private JTextField txtVentaG90Total6;
    private JTextField txtVentaG90Galones7;
    private JTextField txtVentaG90Precio7;
    private JTextField txtVentaG90Total7;
    private JTextField txtVentaG90Galones8;
    private JTextField txtVentaG90Precio8;
    private JTextField txtVentaG90Total8;
    private JTextField txtVentaG90Galones9;
    private JTextField txtVentaG90Precio9;
    private JTextField txtVentaG90Total9;

    private JTextField txtVentaB5Galones1;
    private JTextField txtVentaB5Precio1;
    private JTextField txtVentaB5Total1;
    private JTextField txtVentaB5Galones2;
    private JTextField txtVentaB5Precio2;
    private JTextField txtVentaB5Total2;
    private JTextField txtVentaB5Galones3;
    private JTextField txtVentaB5Precio3;
    private JTextField txtVentaB5Total3;
    private JTextField txtVentaB5Galones4;
    private JTextField txtVentaB5Precio4;
    private JTextField txtVentaB5Total4;
    private JTextField txtVentaB5Galones5;
    private JTextField txtVentaB5Precio5;
    private JTextField txtVentaB5Total5;
    private JTextField txtVentaB5Galones6;
    private JTextField txtVentaB5Precio6;
    private JTextField txtVentaB5Total6;
    private JTextField txtVentaB5Galones7;
    private JTextField txtVentaB5Precio7;
    private JTextField txtVentaB5Total7;
    private JTextField txtVentaB5Galones8;
    private JTextField txtVentaB5Precio8;
    private JTextField txtVentaB5Total8;
    private JTextField txtVentaB5Galones9;
    private JTextField txtVentaB5Precio9;
    private JTextField txtVentaB5Total9;
    private JLabel lblSolesG90;
    private JLabel lblSolesB5;
    private JLabel lblTotalGeneralCombustibles;
    private JTextField txtEfectivoEntregadoFinal;
    
    private JTextField txtAjusteTotalSolesSuma;
    private JTextField txtAjustePagosClientesSuma;
    private JTextField txtAjusteYapeTransferenciaSuma;
    private JTextField txtAjusteEfectivoEntregadoSuma;
    private JTextField txtAjusteClientesDebenSuma;
    private JTextField txtAjusteOtrosPagoLubricantessSuma;
    private JTextField txtAjusteDiferenciaSuma;
    private JLabel lblSubtotalCierre;

    private JTextArea txtObservaciones;
    private EstadoTurnoOperativo estadoTurnoActual;
    private JTextField txtKristalinaDetalle1;
    private JTextField txtKristalinaPago1;
    private JTextField txtKristalinaDebe1;
    private JTextField txtKristalinaDetalle2;
    private JTextField txtKristalinaPago2;
    private JTextField txtKristalinaDebe2;
    private JTextField txtKristalinaDetalle3;
    private JTextField txtKristalinaPago3;
    private JTextField txtKristalinaDebe3;
    private JTextField txtKristalinaDetalle4;
    private JTextField txtKristalinaPago4;
    private JTextField txtKristalinaDebe4;
    private JLabel lblTotalKristalina;
    private JTextField textLubricanteIngresoStihl;
    private JTextField textLubricanteIngresoMobil;
    private JTextField textLubricanteIngresoHusqvarna;
    private JTextField textLubricanteIngresoShell;
    private JTextField txtTotalLubricantesSoles;

    /*
     * Stock con el que empieza la captura actual.
     * null significa que todavia no existe un QUEDAN anterior en el TXT.
     */
    private BigDecimal stockInicialStihl;
    private BigDecimal stockInicialMobil;
    private BigDecimal stockInicialHusqvarna;
    private BigDecimal stockInicialShell;

  //------------------------------------------------------------------------
    private static final BigDecimal PRECIO_STIHL =
            new BigDecimal("3.50");

    private static final BigDecimal PRECIO_HUSQVARNA =
            new BigDecimal("3.50");

    private static final BigDecimal PRECIO_MOBIL =
            new BigDecimal("4.00");

    private static final BigDecimal PRECIO_SHELL =
            new BigDecimal("4.00");

    /*
     * Base temporal para arrancar las pruebas del historial.
     * Se eliminará cuando implementemos el motor definitivo de turnos.
     */
    private static final String FECHA_BASE_HOROMETROS = "31/07/2026";
    private static final String MARCADOR_BASE_HOROMETROS =
            "ID_BASE=HOROMETROS-31072026";

    private static final DateTimeFormatter FORMATO_FECHA_OPERATIVA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DateTimeFormatter FORMATO_FECHA_HORA_TXT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static final LocalTime HORA_INICIO_NOCHE =
            LocalTime.of(15, 0);

    /*
     * Las 15:00 marcan el inicio operativo de la NOCHE, pero el trabajador
     * tiene plazo hasta las 20:00 para registrar el cierre del turno DIA.
     * Son dos reglas distintas y no deben confundirse.
     */
    private static final LocalTime HORA_LIMITE_CIERRE_DIA =
            LocalTime.of(20, 0);

    /*
     * Integración externa de Nova. El script queda separado de Swing para no
     * tocar la lógica visual ni bloquear la interfaz durante el boleteo.
     */
    private static final BigDecimal TOLERANCIA_BOLETEO_GALONES =
            new BigDecimal("2.000");

    private static final DateTimeFormatter FORMATO_FECHA_NOVA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final class UltimoRegistroTurno {
        private LocalDate fechaOperativa;
        private LocalDateTime fechaHoraReal;
        private String turno;
    }

    private static final class EstadoTurnoOperativo {
        private LocalDate fechaOperativa;
        private String turno;
        private boolean cierrePendiente;
        private String detallePendiente;
        private UltimoRegistroTurno ultimoRegistro;
    }

    private static final class TotalesGalonesCierre {
        private BigDecimal g90 = BigDecimal.ZERO;
        private BigDecimal b5 = BigDecimal.ZERO;
    }

    private static final class ResultadoBoleteoNova {
        private boolean correcto;
        private int codigoSalida;
        private String resumen;

        private ResultadoBoleteoNova(
                boolean correcto,
                int codigoSalida,
                String resumen) {

            this.correcto = correcto;
            this.codigoSalida = codigoSalida;
            this.resumen = resumen == null ? "" : resumen;
        }
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    GrifoTurnoApp frame = new GrifoTurnoApp();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public GrifoTurnoApp() {

        setTitle("Estaciones Lucia S.A.C. - Sacar turno");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(0, 0, 1366, 728);
        setMinimumSize(new Dimension(1100, 680));

        contentPane = new JPanel();
        contentPane.setBackground(new Color(243, 247, 251));
        contentPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        /* ================================================================
         * DATOS GENERALES
         * ================================================================ */
        panelDatosGenerales = new JPanel();
        panelDatosGenerales.setBackground(new Color(239, 247, 252));
        panelDatosGenerales.setBounds(25, 6, 1300, 43);
        contentPane.add(panelDatosGenerales);
        panelDatosGenerales.setLayout(null);

        JLabel lblFecha = new JLabel("FECHA", SwingConstants.CENTER);
        lblFecha.setFont(new Font("Arial", Font.BOLD, 14));
        lblFecha.setOpaque(true);
        lblFecha.setBackground(COLOR_PALE_GREEN);
        lblFecha.setBorder(CELL_BORDER);
        lblFecha.setBounds(0, 0, 203, 20);
        panelDatosGenerales.add(lblFecha);

        JLabel lblNombre = new JLabel("NOMBRE", SwingConstants.CENTER);
        lblNombre.setFont(new Font("Arial", Font.BOLD, 14));
        lblNombre.setOpaque(true);
        lblNombre.setBackground(COLOR_SOFT_GRAY);
        lblNombre.setBorder(CELL_BORDER);
        lblNombre.setBounds(203, 0, 335, 20);
        panelDatosGenerales.add(lblNombre);

        JLabel lblPrecioG90 = new JLabel("G90", SwingConstants.CENTER);
        lblPrecioG90.setFont(new Font("Arial", Font.BOLD, 14));
        lblPrecioG90.setOpaque(true);
        lblPrecioG90.setBackground(COLOR_PALE_GREEN);
        lblPrecioG90.setBorder(CELL_BORDER);
        lblPrecioG90.setBounds(538, 0, 135, 20);
        panelDatosGenerales.add(lblPrecioG90);

        JLabel lblPrecioB5 = new JLabel("B-5", SwingConstants.CENTER);
        lblPrecioB5.setFont(new Font("Arial", Font.BOLD, 14));
        lblPrecioB5.setOpaque(true);
        lblPrecioB5.setBackground(COLOR_PALE_GREEN);
        lblPrecioB5.setBorder(CELL_BORDER);
        lblPrecioB5.setBounds(673, 0, 133, 20);
        panelDatosGenerales.add(lblPrecioB5);

        JLabel lblTurno = new JLabel("TURNO", SwingConstants.CENTER);
        lblTurno.setFont(new Font("Arial", Font.BOLD, 14));
        lblTurno.setOpaque(true);
        lblTurno.setBackground(COLOR_PALE_GREEN);
        lblTurno.setBorder(CELL_BORDER);
        lblTurno.setBounds(806, 0, 494, 20);
        panelDatosGenerales.add(lblTurno);

        txtFecha = new JTextField();
        txtFecha.setFont(new Font("Arial", Font.BOLD, 18));
        txtFecha.setHorizontalAlignment(SwingConstants.CENTER);
        txtFecha.setBorder(CELL_BORDER);
        txtFecha.setBounds(0, 20, 203, 23);
        panelDatosGenerales.add(txtFecha);

        txtPrecioG90 = new JTextField();
        txtPrecioG90.setFont(new Font("Arial", Font.BOLD, 18));
        txtPrecioG90.setHorizontalAlignment(SwingConstants.CENTER);
        txtPrecioG90.setBorder(CELL_BORDER);
        txtPrecioG90.setBounds(538, 20, 135, 23);
        panelDatosGenerales.add(txtPrecioG90);

        txtPrecioB5 = new JTextField();
        txtPrecioB5.setFont(new Font("Arial", Font.BOLD, 18));
        txtPrecioB5.setHorizontalAlignment(SwingConstants.CENTER);
        txtPrecioB5.setBorder(CELL_BORDER);
        txtPrecioB5.setBounds(673, 20, 133, 23);
        panelDatosGenerales.add(txtPrecioB5);

        txtTurno = new JTextField();
        txtTurno.setFont(new Font("Arial", Font.BOLD, 16));
        txtTurno.setHorizontalAlignment(SwingConstants.CENTER);
        txtTurno.setBorder(CELL_BORDER);
        txtTurno.setBounds(806, 20, 494, 23);
        panelDatosGenerales.add(txtTurno);
        
        cmbNombre = new JComboBox<String>();
        cmbNombre.setFont(new Font("Tahoma", Font.BOLD, 18));
        cmbNombre.setBackground(new Color(239, 247, 252));
        cmbNombre.setBounds(203, 20, 335, 23);
        cmbNombre.addItem("MANUEL");
        cmbNombre.addItem("HUGO");
        panelDatosGenerales.add(cmbNombre);

        /* ================================================================
         * SURTIDORES + LUBRICANTES
         * ================================================================ */

        panelSurtidores = new JPanel();
        panelSurtidores.setBackground(new Color(247, 251, 244));
        panelSurtidores.setBounds(20, 61, 806, 205);
        contentPane.add(panelSurtidores);
        panelSurtidores.setLayout(null);

        JLabel lblG90Principal = new JLabel("GASOLINA G90", SwingConstants.CENTER);
        lblG90Principal.setFont(new Font("Arial", Font.BOLD, 14));
        lblG90Principal.setForeground(Color.WHITE);
        lblG90Principal.setOpaque(true);
        lblG90Principal.setBackground(COLOR_GREEN);
        lblG90Principal.setBorder(CELL_BORDER);
        lblG90Principal.setBounds(0, 0, 203, 19);
        panelSurtidores.add(lblG90Principal);

        JLabel lblPetS1L1 = new JLabel("PETRÓLEO S1-L1", SwingConstants.CENTER);
        lblPetS1L1.setFont(new Font("Arial", Font.BOLD, 14));
        lblPetS1L1.setForeground(Color.WHITE);
        lblPetS1L1.setOpaque(true);
        lblPetS1L1.setBackground(COLOR_ORANGE);
        lblPetS1L1.setBorder(CELL_BORDER);
        lblPetS1L1.setBounds(203, 0, 201, 19);
        panelSurtidores.add(lblPetS1L1);

        JLabel lblPetS1L2 = new JLabel("PETRÓLEO S1-L2", SwingConstants.CENTER);
        lblPetS1L2.setFont(new Font("Arial", Font.BOLD, 14));
        lblPetS1L2.setForeground(Color.WHITE);
        lblPetS1L2.setOpaque(true);
        lblPetS1L2.setBackground(COLOR_ORANGE);
        lblPetS1L2.setBorder(CELL_BORDER);
        lblPetS1L2.setBounds(404, 0, 202, 19);
        panelSurtidores.add(lblPetS1L2);

        JLabel lblG90Secundario = new JLabel("GASOLINA G90", SwingConstants.CENTER);
        lblG90Secundario.setFont(new Font("Arial", Font.BOLD, 14));
        lblG90Secundario.setForeground(Color.WHITE);
        lblG90Secundario.setOpaque(true);
        lblG90Secundario.setBackground(COLOR_GREEN);
        lblG90Secundario.setBorder(CELL_BORDER);
        lblG90Secundario.setBounds(606, 0, 200, 19);
        panelSurtidores.add(lblG90Secundario);

        txtG90InicioBloque1 = new JTextField();
        txtG90InicioBloque1.setFont(new Font("Arial", Font.BOLD, 18));
        txtG90InicioBloque1.setHorizontalAlignment(SwingConstants.CENTER);
        txtG90InicioBloque1.setBorder(CELL_BORDER);
        txtG90InicioBloque1.setBounds(0, 19, 203, 21);
        panelSurtidores.add(txtG90InicioBloque1);

        txtG90FinBloque1 = new JTextField();
        txtG90FinBloque1.setFont(new Font("Arial", Font.BOLD, 18));
        txtG90FinBloque1.setHorizontalAlignment(SwingConstants.CENTER);
        txtG90FinBloque1.setBorder(CELL_BORDER);
        txtG90FinBloque1.setBounds(0, 40, 203, 20);
        panelSurtidores.add(txtG90FinBloque1);

        txtG90Totalbloque1 = new JTextField();
        txtG90Totalbloque1.setFont(new Font("Arial", Font.BOLD, 18));
        txtG90Totalbloque1.setHorizontalAlignment(SwingConstants.CENTER);
        txtG90Totalbloque1.setBorder(CELL_BORDER);
        txtG90Totalbloque1.setBounds(0, 60, 203, 20);
        panelSurtidores.add(txtG90Totalbloque1);

        txtPetroleoInicioBloque2 = new JTextField();
        txtPetroleoInicioBloque2.setFont(new Font("Arial", Font.BOLD, 18));
        txtPetroleoInicioBloque2.setHorizontalAlignment(SwingConstants.CENTER);
        txtPetroleoInicioBloque2.setBorder(CELL_BORDER);
        txtPetroleoInicioBloque2.setBounds(203, 19, 201, 21);
        panelSurtidores.add(txtPetroleoInicioBloque2);

        txtPetroleoFinBloque2 = new JTextField();
        txtPetroleoFinBloque2.setFont(new Font("Arial", Font.BOLD, 18));
        txtPetroleoFinBloque2.setHorizontalAlignment(SwingConstants.CENTER);
        txtPetroleoFinBloque2.setBorder(CELL_BORDER);
        txtPetroleoFinBloque2.setBounds(203, 40, 201, 20);
        panelSurtidores.add(txtPetroleoFinBloque2);

        txtPetroleoTotalBloque2 = new JTextField();
        txtPetroleoTotalBloque2.setFont(new Font("Arial", Font.BOLD, 18));
        txtPetroleoTotalBloque2.setHorizontalAlignment(SwingConstants.CENTER);
        txtPetroleoTotalBloque2.setBorder(CELL_BORDER);
        txtPetroleoTotalBloque2.setBounds(203, 60, 201, 20);
        panelSurtidores.add(txtPetroleoTotalBloque2);

        txtPetroleoInicioBloque3 = new JTextField();
        txtPetroleoInicioBloque3.setFont(new Font("Arial", Font.BOLD, 18));
        txtPetroleoInicioBloque3.setHorizontalAlignment(SwingConstants.CENTER);
        txtPetroleoInicioBloque3.setBorder(CELL_BORDER);
        txtPetroleoInicioBloque3.setBounds(404, 19, 202, 21);
        panelSurtidores.add(txtPetroleoInicioBloque3);

        txtPetroleoFinBloque3 = new JTextField();
        txtPetroleoFinBloque3.setFont(new Font("Arial", Font.BOLD, 18));
        txtPetroleoFinBloque3.setHorizontalAlignment(SwingConstants.CENTER);
        txtPetroleoFinBloque3.setBorder(CELL_BORDER);
        txtPetroleoFinBloque3.setBounds(404, 40, 202, 20);
        panelSurtidores.add(txtPetroleoFinBloque3);

        txtPetroleoTotalBloque3 = new JTextField();
        txtPetroleoTotalBloque3.setFont(new Font("Arial", Font.BOLD, 18));
        txtPetroleoTotalBloque3.setHorizontalAlignment(SwingConstants.CENTER);
        txtPetroleoTotalBloque3.setBorder(CELL_BORDER);
        txtPetroleoTotalBloque3.setBounds(404, 60, 202, 20);
        panelSurtidores.add(txtPetroleoTotalBloque3);

        txtG90InicioBloque4 = new JTextField();
        txtG90InicioBloque4.setFont(new Font("Arial", Font.BOLD, 18));
        txtG90InicioBloque4.setHorizontalAlignment(SwingConstants.CENTER);
        txtG90InicioBloque4.setBorder(CELL_BORDER);
        txtG90InicioBloque4.setBounds(606, 19, 200, 21);
        panelSurtidores.add(txtG90InicioBloque4);

        txtG90FinBloque4 = new JTextField();
        txtG90FinBloque4.setFont(new Font("Arial", Font.BOLD, 18));
        txtG90FinBloque4.setHorizontalAlignment(SwingConstants.CENTER);
        txtG90FinBloque4.setBorder(CELL_BORDER);
        txtG90FinBloque4.setBounds(606, 40, 200, 20);
        panelSurtidores.add(txtG90FinBloque4);

        txtG90Totalbloque4 = new JTextField();
        txtG90Totalbloque4.setFont(new Font("Arial", Font.BOLD, 18));
        txtG90Totalbloque4.setHorizontalAlignment(SwingConstants.CENTER);
        txtG90Totalbloque4.setBorder(CELL_BORDER);
        txtG90Totalbloque4.setBounds(606, 60, 200, 20);
        panelSurtidores.add(txtG90Totalbloque4);

        JLabel lblGasS2L1 = new JLabel("GASOLINA S2-L1", SwingConstants.CENTER);
        lblGasS2L1.setFont(new Font("Arial", Font.BOLD, 14));
        lblGasS2L1.setForeground(Color.WHITE);
        lblGasS2L1.setOpaque(true);
        lblGasS2L1.setBackground(COLOR_GREEN);
        lblGasS2L1.setBorder(CELL_BORDER);
        lblGasS2L1.setBounds(0, 97, 203, 18);
        panelSurtidores.add(lblGasS2L1);

        JLabel lblPetS2L2 = new JLabel("PETRÓLEO S2-L2", SwingConstants.CENTER);
        lblPetS2L2.setFont(new Font("Arial", Font.BOLD, 14));
        lblPetS2L2.setForeground(Color.WHITE);
        lblPetS2L2.setOpaque(true);
        lblPetS2L2.setBackground(COLOR_ORANGE);
        lblPetS2L2.setBorder(CELL_BORDER);
        lblPetS2L2.setBounds(203, 97, 201, 18);
        panelSurtidores.add(lblPetS2L2);

        JLabel lblLubricantes = new JLabel("LUBRICANTES", SwingConstants.CENTER);
        lblLubricantes.setFont(new Font("Arial", Font.BOLD, 14));
        lblLubricantes.setForeground(Color.WHITE);
        lblLubricantes.setOpaque(true);
        lblLubricantes.setBackground(COLOR_PURPLE);
        lblLubricantes.setBorder(CELL_BORDER);
        lblLubricantes.setBounds(404, 97, 402, 18);
        panelSurtidores.add(lblLubricantes);

        txtG90InicioBloque5 = new JTextField();
        txtG90InicioBloque5.setFont(new Font("Arial", Font.BOLD, 18));
        txtG90InicioBloque5.setHorizontalAlignment(SwingConstants.CENTER);
        txtG90InicioBloque5.setBorder(CELL_BORDER);
        txtG90InicioBloque5.setBounds(0, 115, 203, 18);
        panelSurtidores.add(txtG90InicioBloque5);

        txtG90FinBloque5 = new JTextField();
        txtG90FinBloque5.setFont(new Font("Arial", Font.BOLD, 18));
        txtG90FinBloque5.setHorizontalAlignment(SwingConstants.CENTER);
        txtG90FinBloque5.setBorder(CELL_BORDER);
        txtG90FinBloque5.setBounds(0, 133, 203, 18);
        panelSurtidores.add(txtG90FinBloque5);

        txtG90TotalBloque5 = new JTextField();
        txtG90TotalBloque5.setFont(new Font("Arial", Font.BOLD, 18));
        txtG90TotalBloque5.setHorizontalAlignment(SwingConstants.CENTER);
        txtG90TotalBloque5.setBorder(CELL_BORDER);
        txtG90TotalBloque5.setBounds(0, 151, 203, 18);
        panelSurtidores.add(txtG90TotalBloque5);

        txtPetroleoIncioBloque6 = new JTextField();
        txtPetroleoIncioBloque6.setFont(new Font("Arial", Font.BOLD, 18));
        txtPetroleoIncioBloque6.setHorizontalAlignment(SwingConstants.CENTER);
        txtPetroleoIncioBloque6.setBorder(CELL_BORDER);
        txtPetroleoIncioBloque6.setBounds(203, 115, 201, 18);
        panelSurtidores.add(txtPetroleoIncioBloque6);

        txtPetroleoFinBloque6 = new JTextField();
        txtPetroleoFinBloque6.setFont(new Font("Arial", Font.BOLD, 18));
        txtPetroleoFinBloque6.setHorizontalAlignment(SwingConstants.CENTER);
        txtPetroleoFinBloque6.setBorder(CELL_BORDER);
        txtPetroleoFinBloque6.setBounds(203, 133, 201, 18);
        panelSurtidores.add(txtPetroleoFinBloque6);

        txtPetroleoTotalBloque6 = new JTextField();
        txtPetroleoTotalBloque6.setFont(new Font("Arial", Font.BOLD, 18));
        txtPetroleoTotalBloque6.setHorizontalAlignment(SwingConstants.CENTER);
        txtPetroleoTotalBloque6.setBorder(CELL_BORDER);
        txtPetroleoTotalBloque6.setBounds(203, 151, 201, 18);
        panelSurtidores.add(txtPetroleoTotalBloque6);

        JLabel lblProducto = new JLabel("PRODUCTO", SwingConstants.CENTER);
        lblProducto.setFont(new Font("Arial", Font.BOLD, 12));
        lblProducto.setOpaque(true);
        lblProducto.setBackground(COLOR_LAVENDER);
        lblProducto.setBorder(CELL_BORDER);
        lblProducto.setBounds(404, 115, 85, 18);
        panelSurtidores.add(lblProducto);

        JLabel lblVendido = new JLabel("VENDIDO", SwingConstants.CENTER);
        lblVendido.setFont(new Font("Arial", Font.BOLD, 12));
        lblVendido.setOpaque(true);
        lblVendido.setBackground(COLOR_LAVENDER);
        lblVendido.setBorder(CELL_BORDER);
        lblVendido.setBounds(486, 115, 92, 18);
        panelSurtidores.add(lblVendido);

        JLabel lblQuedan = new JLabel("QUEDAN", SwingConstants.CENTER);
        lblQuedan.setFont(new Font("Arial", Font.BOLD, 12));
        lblQuedan.setOpaque(true);
        lblQuedan.setBackground(COLOR_LAVENDER);
        lblQuedan.setBorder(CELL_BORDER);
        lblQuedan.setBounds(577, 115, 92, 18);
        panelSurtidores.add(lblQuedan);

        JLabel lblLubricanteStihl = new JLabel("STIHL", SwingConstants.LEFT);
        lblLubricanteStihl.setFont(new Font("Arial", Font.BOLD, 12));
        lblLubricanteStihl.setOpaque(true);
        lblLubricanteStihl.setBackground(Color.WHITE);
        lblLubricanteStihl.setBorder(CELL_BORDER);
        lblLubricanteStihl.setBounds(404, 133, 85, 18);
        panelSurtidores.add(lblLubricanteStihl);

        txtLubricanteStihlVendido = new JTextField();
        txtLubricanteStihlVendido.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtLubricanteStihlVendido.setHorizontalAlignment(SwingConstants.CENTER);
        txtLubricanteStihlVendido.setBorder(CELL_BORDER);
        txtLubricanteStihlVendido.setBounds(486, 133, 92, 18);
        panelSurtidores.add(txtLubricanteStihlVendido);

        txtLubricanteStihlQuedan = new JTextField();
        txtLubricanteStihlQuedan.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtLubricanteStihlQuedan.setHorizontalAlignment(SwingConstants.CENTER);
        txtLubricanteStihlQuedan.setBorder(CELL_BORDER);
        txtLubricanteStihlQuedan.setBounds(577, 133, 92, 18);
        panelSurtidores.add(txtLubricanteStihlQuedan);

        JLabel lblLubricanteMobil = new JLabel("MOBIL", SwingConstants.LEFT);
        lblLubricanteMobil.setFont(new Font("Arial", Font.BOLD, 12));
        lblLubricanteMobil.setOpaque(true);
        lblLubricanteMobil.setBackground(Color.WHITE);
        lblLubricanteMobil.setBorder(CELL_BORDER);
        lblLubricanteMobil.setBounds(404, 151, 85, 18);
        panelSurtidores.add(lblLubricanteMobil);

        txtLubricanteMobilVendido = new JTextField();
        txtLubricanteMobilVendido.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtLubricanteMobilVendido.setHorizontalAlignment(SwingConstants.CENTER);
        txtLubricanteMobilVendido.setBorder(CELL_BORDER);
        txtLubricanteMobilVendido.setBounds(486, 151, 92, 18);
        panelSurtidores.add(txtLubricanteMobilVendido);

        txtLubricanteMobilQuedan = new JTextField();
        txtLubricanteMobilQuedan.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtLubricanteMobilQuedan.setHorizontalAlignment(SwingConstants.CENTER);
        txtLubricanteMobilQuedan.setBorder(CELL_BORDER);
        txtLubricanteMobilQuedan.setBounds(577, 151, 92, 18);
        panelSurtidores.add(txtLubricanteMobilQuedan);

        JLabel lblLubricanteHusqvarna = new JLabel("HUSQVARNA", SwingConstants.LEFT);
        lblLubricanteHusqvarna.setFont(new Font("Arial", Font.BOLD, 12));
        lblLubricanteHusqvarna.setOpaque(true);
        lblLubricanteHusqvarna.setBackground(Color.WHITE);
        lblLubricanteHusqvarna.setBorder(CELL_BORDER);
        lblLubricanteHusqvarna.setBounds(404, 169, 85, 18);
        panelSurtidores.add(lblLubricanteHusqvarna);

        txtLubricanteHusqvarnaVendido = new JTextField();
        txtLubricanteHusqvarnaVendido.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtLubricanteHusqvarnaVendido.setHorizontalAlignment(SwingConstants.CENTER);
        txtLubricanteHusqvarnaVendido.setBorder(CELL_BORDER);
        txtLubricanteHusqvarnaVendido.setBounds(486, 169, 92, 18);
        panelSurtidores.add(txtLubricanteHusqvarnaVendido);

        txtLubricanteHusqvarnaQuedan = new JTextField();
        txtLubricanteHusqvarnaQuedan.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtLubricanteHusqvarnaQuedan.setHorizontalAlignment(SwingConstants.CENTER);
        txtLubricanteHusqvarnaQuedan.setBorder(CELL_BORDER);
        txtLubricanteHusqvarnaQuedan.setBounds(577, 169, 92, 18);
        panelSurtidores.add(txtLubricanteHusqvarnaQuedan);

        JLabel lblLubricanteShell = new JLabel("SHELL", SwingConstants.LEFT);
        lblLubricanteShell.setFont(new Font("Arial", Font.BOLD, 12));
        lblLubricanteShell.setOpaque(true);
        lblLubricanteShell.setBackground(Color.WHITE);
        lblLubricanteShell.setBorder(CELL_BORDER);
        lblLubricanteShell.setBounds(404, 187, 85, 18);
        panelSurtidores.add(lblLubricanteShell);

        txtLubricanteShellVendido = new JTextField();
        txtLubricanteShellVendido.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtLubricanteShellVendido.setHorizontalAlignment(SwingConstants.CENTER);
        txtLubricanteShellVendido.setBorder(CELL_BORDER);
        txtLubricanteShellVendido.setBounds(486, 187, 92, 18);
        panelSurtidores.add(txtLubricanteShellVendido);

        txtLubricanteShellQuedan = new JTextField();
        txtLubricanteShellQuedan.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtLubricanteShellQuedan.setHorizontalAlignment(SwingConstants.CENTER);
        txtLubricanteShellQuedan.setBorder(CELL_BORDER);
        txtLubricanteShellQuedan.setBounds(577, 187, 92, 18);
        panelSurtidores.add(txtLubricanteShellQuedan);

        JLabel lblTextoTotalG90 = new JLabel("GALONES TOTAL G90", SwingConstants.CENTER);
        lblTextoTotalG90.setFont(new Font("Arial", Font.BOLD, 12));
        lblTextoTotalG90.setOpaque(true);
        lblTextoTotalG90.setBackground(COLOR_PALE_GREEN);
        lblTextoTotalG90.setBorder(CELL_BORDER);
        lblTextoTotalG90.setBounds(0, 169, 203, 18);
        panelSurtidores.add(lblTextoTotalG90);

        lblGalonesTotalG90 = new JLabel();
        lblGalonesTotalG90.setFont(new Font("Arial", Font.BOLD, 18));
        lblGalonesTotalG90.setHorizontalAlignment(SwingConstants.CENTER);
        lblGalonesTotalG90.setOpaque(true);
        lblGalonesTotalG90.setBackground(COLOR_YELLOW);
        lblGalonesTotalG90.setBorder(CELL_BORDER);
        lblGalonesTotalG90.setBounds(203, 169, 201, 18);
        panelSurtidores.add(lblGalonesTotalG90);

        JLabel lblTextoTotalB5 = new JLabel("GALONES TOTAL B-5", SwingConstants.CENTER);
        lblTextoTotalB5.setFont(new Font("Arial", Font.BOLD, 12));
        lblTextoTotalB5.setOpaque(true);
        lblTextoTotalB5.setBackground(COLOR_PEACH);
        lblTextoTotalB5.setBorder(CELL_BORDER);
        lblTextoTotalB5.setBounds(0, 187, 203, 18);
        panelSurtidores.add(lblTextoTotalB5);

        lblGalonesTotalB5 = new JLabel();
        lblGalonesTotalB5.setFont(new Font("Arial", Font.BOLD, 18));
        lblGalonesTotalB5.setHorizontalAlignment(SwingConstants.CENTER);
        lblGalonesTotalB5.setOpaque(true);
        lblGalonesTotalB5.setBackground(COLOR_YELLOW);
        lblGalonesTotalB5.setBorder(CELL_BORDER);
        lblGalonesTotalB5.setBounds(203, 187, 201, 18);
        panelSurtidores.add(lblGalonesTotalB5);

        /* ================================================================
         * PAGOS Y DEUDAS
         * ================================================================ */
        panelPagosDeudas = new JPanel();
        panelPagosDeudas.setBackground(new Color(246, 250, 254));
        panelPagosDeudas.setBounds(836, 61, 494, 207);
        contentPane.add(panelPagosDeudas);
        panelPagosDeudas.setLayout(null);

        JLabel lblYape = new JLabel("YAPE / TRANSFERENCIA", SwingConstants.CENTER);
        lblYape.setFont(new Font("Arial", Font.BOLD, 13));
        lblYape.setForeground(Color.WHITE);
        lblYape.setOpaque(true);
        lblYape.setBackground(COLOR_BLUE);
        lblYape.setBorder(CELL_BORDER);
        lblYape.setBounds(0, 0, 256, 19);
        panelPagosDeudas.add(lblYape);

        JLabel lblEfectivo = new JLabel("-", SwingConstants.CENTER);
        lblEfectivo.setFont(new Font("Arial", Font.BOLD, 13));
        lblEfectivo.setForeground(Color.WHITE);
        lblEfectivo.setOpaque(true);
        lblEfectivo.setBackground(COLOR_PURPLE);
        lblEfectivo.setBorder(CELL_BORDER);
        lblEfectivo.setBounds(256, 0, 238, 19);
        panelPagosDeudas.add(lblEfectivo);

        txtYapeTransferencia = new JTextField();
        txtYapeTransferencia.setFont(new Font("Arial", Font.BOLD, 18));
        txtYapeTransferencia.setHorizontalAlignment(SwingConstants.CENTER);
        txtYapeTransferencia.setBackground(COLOR_LIME);
        txtYapeTransferencia.setBorder(CELL_BORDER);
        txtYapeTransferencia.setBounds(0, 19, 256, 21);
        panelPagosDeudas.add(txtYapeTransferencia);

        txtEfectivoEntregado = new JTextField();
        txtEfectivoEntregado.setEditable(false);
        txtEfectivoEntregado.setEnabled(false);
        txtEfectivoEntregado.setFont(new Font("Arial", Font.BOLD, 18));
        txtEfectivoEntregado.setHorizontalAlignment(SwingConstants.CENTER);
        txtEfectivoEntregado.setBackground(COLOR_LIME);
        txtEfectivoEntregado.setBorder(CELL_BORDER);
        txtEfectivoEntregado.setBounds(256, 19, 238, 21);
        panelPagosDeudas.add(txtEfectivoEntregado);

        JLabel lblPagosClientes = new JLabel("PAGOS DE CLIENTES", SwingConstants.CENTER);
        lblPagosClientes.setFont(new Font("Arial", Font.BOLD, 12));
        lblPagosClientes.setOpaque(true);
        lblPagosClientes.setBackground(COLOR_SOFT_GRAY);
        lblPagosClientes.setBorder(CELL_BORDER);
        lblPagosClientes.setBounds(0, 40, 256, 20);
        panelPagosDeudas.add(lblPagosClientes);

        JLabel lblClientesDeben = new JLabel("CLIENTES QUE DEBEN", SwingConstants.CENTER);
        lblClientesDeben.setFont(new Font("Arial", Font.BOLD, 12));
        lblClientesDeben.setOpaque(true);
        lblClientesDeben.setBackground(COLOR_SOFT_GRAY);
        lblClientesDeben.setBorder(CELL_BORDER);
        lblClientesDeben.setBounds(256, 40, 238, 20);
        panelPagosDeudas.add(lblClientesDeben);

        JLabel lblPagoNombre = new JLabel("NOMBRE", SwingConstants.CENTER);
        lblPagoNombre.setFont(new Font("Arial", Font.BOLD, 11));
        lblPagoNombre.setForeground(COLOR_BLUE);
        lblPagoNombre.setBorder(CELL_BORDER);
        lblPagoNombre.setBounds(0, 60, 158, 20);
        panelPagosDeudas.add(lblPagoNombre);

        JLabel lblPagoMonto = new JLabel("MONTO", SwingConstants.CENTER);
        lblPagoMonto.setFont(new Font("Arial", Font.BOLD, 11));
        lblPagoMonto.setForeground(COLOR_BLUE);
        lblPagoMonto.setBorder(CELL_BORDER);
        lblPagoMonto.setBounds(157, 60, 99, 20);
        panelPagosDeudas.add(lblPagoMonto);

        JLabel lblDeudaNombre = new JLabel("NOMBRE", SwingConstants.CENTER);
        lblDeudaNombre.setFont(new Font("Arial", Font.BOLD, 11));
        lblDeudaNombre.setForeground(COLOR_BLUE);
        lblDeudaNombre.setBorder(CELL_BORDER);
        lblDeudaNombre.setBounds(256, 60, 131, 20);
        panelPagosDeudas.add(lblDeudaNombre);

        JLabel lblDeudaMonto = new JLabel("MONTO", SwingConstants.CENTER);
        lblDeudaMonto.setFont(new Font("Arial", Font.BOLD, 11));
        lblDeudaMonto.setForeground(COLOR_BLUE);
        lblDeudaMonto.setBorder(CELL_BORDER);
        lblDeudaMonto.setBounds(386, 60, 108, 20);
        panelPagosDeudas.add(lblDeudaMonto);

        txtPagoClienteNombre1 = new JTextField();
        txtPagoClienteNombre1.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteNombre1.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteNombre1.setBorder(CELL_BORDER);
        txtPagoClienteNombre1.setBounds(0, 80, 158, 18);
        panelPagosDeudas.add(txtPagoClienteNombre1);

        txtPagoClienteMonto1 = new JTextField();
        txtPagoClienteMonto1.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteMonto1.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteMonto1.setBorder(CELL_BORDER);
        txtPagoClienteMonto1.setBounds(157, 80, 99, 18);
        panelPagosDeudas.add(txtPagoClienteMonto1);

        txtClienteDebeNombre1 = new JTextField();
        txtClienteDebeNombre1.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeNombre1.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeNombre1.setBorder(CELL_BORDER);
        txtClienteDebeNombre1.setBounds(256, 80, 131, 18);
        panelPagosDeudas.add(txtClienteDebeNombre1);

        txtClienteDebeMonto1 = new JTextField();
        txtClienteDebeMonto1.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeMonto1.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeMonto1.setBorder(CELL_BORDER);
        txtClienteDebeMonto1.setBounds(386, 80, 108, 18);
        panelPagosDeudas.add(txtClienteDebeMonto1);

        txtPagoClienteNombre2 = new JTextField();
        txtPagoClienteNombre2.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteNombre2.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteNombre2.setBorder(CELL_BORDER);
        txtPagoClienteNombre2.setBounds(0, 98, 158, 17);
        panelPagosDeudas.add(txtPagoClienteNombre2);

        txtPagoClienteMonto2 = new JTextField();
        txtPagoClienteMonto2.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteMonto2.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteMonto2.setBorder(CELL_BORDER);
        txtPagoClienteMonto2.setBounds(157, 98, 99, 17);
        panelPagosDeudas.add(txtPagoClienteMonto2);

        txtClienteDebeNombre2 = new JTextField();
        txtClienteDebeNombre2.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeNombre2.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeNombre2.setBorder(CELL_BORDER);
        txtClienteDebeNombre2.setBounds(256, 98, 131, 17);
        panelPagosDeudas.add(txtClienteDebeNombre2);

        txtClienteDebeMonto2 = new JTextField();
        txtClienteDebeMonto2.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeMonto2.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeMonto2.setBorder(CELL_BORDER);
        txtClienteDebeMonto2.setBounds(386, 98, 108, 17);
        panelPagosDeudas.add(txtClienteDebeMonto2);

        txtPagoClienteNombre3 = new JTextField();
        txtPagoClienteNombre3.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteNombre3.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteNombre3.setBorder(CELL_BORDER);
        txtPagoClienteNombre3.setBounds(0, 115, 158, 18);
        panelPagosDeudas.add(txtPagoClienteNombre3);

        txtPagoClienteMonto3 = new JTextField();
        txtPagoClienteMonto3.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteMonto3.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteMonto3.setBorder(CELL_BORDER);
        txtPagoClienteMonto3.setBounds(157, 115, 99, 18);
        panelPagosDeudas.add(txtPagoClienteMonto3);

        txtClienteDebeNombre3 = new JTextField();
        txtClienteDebeNombre3.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeNombre3.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeNombre3.setBorder(CELL_BORDER);
        txtClienteDebeNombre3.setBounds(256, 115, 131, 18);
        panelPagosDeudas.add(txtClienteDebeNombre3);

        txtClienteDebeMonto3 = new JTextField();
        txtClienteDebeMonto3.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeMonto3.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeMonto3.setBorder(CELL_BORDER);
        txtClienteDebeMonto3.setBounds(386, 115, 108, 18);
        panelPagosDeudas.add(txtClienteDebeMonto3);

        txtPagoClienteNombre4 = new JTextField();
        txtPagoClienteNombre4.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteNombre4.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteNombre4.setBorder(CELL_BORDER);
        txtPagoClienteNombre4.setBounds(0, 133, 158, 18);
        panelPagosDeudas.add(txtPagoClienteNombre4);

        txtPagoClienteMonto4 = new JTextField();
        txtPagoClienteMonto4.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteMonto4.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteMonto4.setBorder(CELL_BORDER);
        txtPagoClienteMonto4.setBounds(157, 133, 99, 18);
        panelPagosDeudas.add(txtPagoClienteMonto4);

        txtClienteDebeNombre4 = new JTextField();
        txtClienteDebeNombre4.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeNombre4.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeNombre4.setBorder(CELL_BORDER);
        txtClienteDebeNombre4.setBounds(256, 133, 131, 18);
        panelPagosDeudas.add(txtClienteDebeNombre4);

        txtClienteDebeMonto4 = new JTextField();
        txtClienteDebeMonto4.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeMonto4.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeMonto4.setBorder(CELL_BORDER);
        txtClienteDebeMonto4.setBounds(386, 133, 108, 18);
        panelPagosDeudas.add(txtClienteDebeMonto4);

        txtPagoClienteNombre5 = new JTextField();
        txtPagoClienteNombre5.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteNombre5.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteNombre5.setBorder(CELL_BORDER);
        txtPagoClienteNombre5.setBounds(0, 151, 158, 18);
        panelPagosDeudas.add(txtPagoClienteNombre5);

        txtPagoClienteMonto5 = new JTextField();
        txtPagoClienteMonto5.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteMonto5.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteMonto5.setBorder(CELL_BORDER);
        txtPagoClienteMonto5.setBounds(157, 151, 99, 18);
        panelPagosDeudas.add(txtPagoClienteMonto5);

        txtClienteDebeNombre5 = new JTextField();
        txtClienteDebeNombre5.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeNombre5.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeNombre5.setBorder(CELL_BORDER);
        txtClienteDebeNombre5.setBounds(256, 151, 131, 18);
        panelPagosDeudas.add(txtClienteDebeNombre5);

        txtClienteDebeMonto5 = new JTextField();
        txtClienteDebeMonto5.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeMonto5.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeMonto5.setBorder(CELL_BORDER);
        txtClienteDebeMonto5.setBounds(386, 151, 108, 18);
        panelPagosDeudas.add(txtClienteDebeMonto5);

        txtPagoClienteNombre6 = new JTextField();
        txtPagoClienteNombre6.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteNombre6.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteNombre6.setBorder(CELL_BORDER);
        txtPagoClienteNombre6.setBounds(0, 169, 158, 20);
        panelPagosDeudas.add(txtPagoClienteNombre6);

        txtPagoClienteMonto6 = new JTextField();
        txtPagoClienteMonto6.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtPagoClienteMonto6.setHorizontalAlignment(SwingConstants.CENTER);
        txtPagoClienteMonto6.setBorder(CELL_BORDER);
        txtPagoClienteMonto6.setBounds(157, 169, 99, 20);
        panelPagosDeudas.add(txtPagoClienteMonto6);

        txtClienteDebeNombre6 = new JTextField();
        txtClienteDebeNombre6.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeNombre6.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeNombre6.setBorder(CELL_BORDER);
        txtClienteDebeNombre6.setBounds(256, 169, 131, 20);
        panelPagosDeudas.add(txtClienteDebeNombre6);

        txtClienteDebeMonto6 = new JTextField();
        txtClienteDebeMonto6.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtClienteDebeMonto6.setHorizontalAlignment(SwingConstants.CENTER);
        txtClienteDebeMonto6.setBorder(CELL_BORDER);
        txtClienteDebeMonto6.setBounds(386, 169, 108, 20);
        panelPagosDeudas.add(txtClienteDebeMonto6);

        JLabel lblTextoTotalPagos = new JLabel("TOTAL", SwingConstants.CENTER);
        lblTextoTotalPagos.setFont(new Font("Arial", Font.BOLD, 12));
        lblTextoTotalPagos.setOpaque(true);
        lblTextoTotalPagos.setBackground(COLOR_SOFT_GRAY);
        lblTextoTotalPagos.setBorder(CELL_BORDER);
        lblTextoTotalPagos.setBounds(0, 189, 158, 18);
        panelPagosDeudas.add(lblTextoTotalPagos);

        lblTotalPagosClientes = new JLabel();
        lblTotalPagosClientes.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblTotalPagosClientes.setHorizontalAlignment(SwingConstants.CENTER);
        lblTotalPagosClientes.setOpaque(true);
        lblTotalPagosClientes.setBackground(COLOR_LIME);
        lblTotalPagosClientes.setBorder(CELL_BORDER);
        lblTotalPagosClientes.setBounds(157, 189, 99, 18);
        panelPagosDeudas.add(lblTotalPagosClientes);

        JLabel lblTextoTotalDeudas = new JLabel("TOTAL", SwingConstants.CENTER);
        lblTextoTotalDeudas.setFont(new Font("Arial", Font.BOLD, 12));
        lblTextoTotalDeudas.setOpaque(true);
        lblTextoTotalDeudas.setBackground(COLOR_SOFT_GRAY);
        lblTextoTotalDeudas.setBorder(CELL_BORDER);
        lblTextoTotalDeudas.setBounds(256, 189, 131, 18);
        panelPagosDeudas.add(lblTextoTotalDeudas);

        lblTotalClientesDeuda = new JLabel();
        lblTotalClientesDeuda.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblTotalClientesDeuda.setHorizontalAlignment(SwingConstants.CENTER);
        lblTotalClientesDeuda.setOpaque(true);
        lblTotalClientesDeuda.setBackground(COLOR_LIME);
        lblTotalClientesDeuda.setBorder(CELL_BORDER);
        lblTotalClientesDeuda.setBounds(386, 189, 108, 18);
        panelPagosDeudas.add(lblTotalClientesDeuda);

        /* ================================================================
         * VENTA DE COMBUSTIBLES
         * ================================================================ */
        panelVentaCombustibles = new JPanel();
        panelVentaCombustibles.setBackground(new Color(247, 252, 247));
        panelVentaCombustibles.setBounds(20, 280, 806, 251);
        contentPane.add(panelVentaCombustibles);
        panelVentaCombustibles.setLayout(null);

        JLabel lblVentaCombustibles = new JLabel("VENTA DE COMBUSTIBLES", SwingConstants.CENTER);
        lblVentaCombustibles.setFont(new Font("Arial", Font.BOLD, 15));
        lblVentaCombustibles.setForeground(Color.WHITE);
        lblVentaCombustibles.setOpaque(true);
        lblVentaCombustibles.setBackground(COLOR_NAVY);
        lblVentaCombustibles.setBorder(CELL_BORDER);
        lblVentaCombustibles.setBounds(0, 0, 806, 19);
        panelVentaCombustibles.add(lblVentaCombustibles);

        JLabel lblGrupoG90 = new JLabel("GASOLINA G90", SwingConstants.CENTER);
        lblGrupoG90.setFont(new Font("Arial", Font.BOLD, 13));
        lblGrupoG90.setOpaque(true);
        lblGrupoG90.setBackground(COLOR_GREEN);
        lblGrupoG90.setBorder(CELL_BORDER);
        lblGrupoG90.setBounds(0, 19, 404, 18);
        panelVentaCombustibles.add(lblGrupoG90);

        JLabel lblGrupoB5 = new JLabel("PETRÓLEO B-5", SwingConstants.CENTER);
        lblGrupoB5.setFont(new Font("Arial", Font.BOLD, 13));
        lblGrupoB5.setOpaque(true);
        lblGrupoB5.setBackground(COLOR_PEACH);
        lblGrupoB5.setBorder(CELL_BORDER);
        lblGrupoB5.setBounds(414, 19, 392, 18);
        panelVentaCombustibles.add(lblGrupoB5);

        JLabel lblG90Galones = new JLabel("GALONES", SwingConstants.CENTER);
        lblG90Galones.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 12));
        lblG90Galones.setForeground(COLOR_PURPLE);
        lblG90Galones.setOpaque(true);
        lblG90Galones.setBackground(COLOR_SOFT_GRAY);
        lblG90Galones.setBorder(CELL_BORDER);
        lblG90Galones.setBounds(0, 37, 135, 17);
        panelVentaCombustibles.add(lblG90Galones);

        JLabel lblG90Precio = new JLabel("PRECIO", SwingConstants.CENTER);
        lblG90Precio.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 12));
        lblG90Precio.setForeground(COLOR_RED);
        lblG90Precio.setOpaque(true);
        lblG90Precio.setBackground(COLOR_SOFT_GRAY);
        lblG90Precio.setBorder(CELL_BORDER);
        lblG90Precio.setBounds(135, 37, 135, 17);
        panelVentaCombustibles.add(lblG90Precio);

        JLabel lblG90Total = new JLabel("TOTAL", SwingConstants.CENTER);
        lblG90Total.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 12));
        lblG90Total.setForeground(COLOR_NAVY);
        lblG90Total.setOpaque(true);
        lblG90Total.setBackground(COLOR_SOFT_GRAY);
        lblG90Total.setBorder(CELL_BORDER);
        lblG90Total.setBounds(270, 37, 134, 17);
        panelVentaCombustibles.add(lblG90Total);

        JLabel lblB5Galones = new JLabel("GALONES", SwingConstants.CENTER);
        lblB5Galones.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 12));
        lblB5Galones.setForeground(COLOR_PURPLE);
        lblB5Galones.setOpaque(true);
        lblB5Galones.setBackground(COLOR_SOFT_GRAY);
        lblB5Galones.setBorder(CELL_BORDER);
        lblB5Galones.setBounds(414, 37, 124, 17);
        panelVentaCombustibles.add(lblB5Galones);

        JLabel lblB5Precio = new JLabel("PRECIO", SwingConstants.CENTER);
        lblB5Precio.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 12));
        lblB5Precio.setForeground(COLOR_RED);
        lblB5Precio.setOpaque(true);
        lblB5Precio.setBackground(COLOR_SOFT_GRAY);
        lblB5Precio.setBorder(CELL_BORDER);
        lblB5Precio.setBounds(538, 37, 135, 17);
        panelVentaCombustibles.add(lblB5Precio);

        JLabel lblB5Total = new JLabel("TOTAL", SwingConstants.CENTER);
        lblB5Total.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 12));
        lblB5Total.setForeground(COLOR_NAVY);
        lblB5Total.setOpaque(true);
        lblB5Total.setBackground(COLOR_SOFT_GRAY);
        lblB5Total.setBorder(CELL_BORDER);
        lblB5Total.setBounds(673, 37, 133, 17);
        panelVentaCombustibles.add(lblB5Total);

        txtVentaG90Galones1 = new JTextField();
        txtVentaG90Galones1.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Galones1.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Galones1.setBorder(CELL_BORDER);
        txtVentaG90Galones1.setBounds(0, 54, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Galones1);

        txtVentaG90Precio1 = new JTextField();
        txtVentaG90Precio1.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Precio1.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Precio1.setBorder(CELL_BORDER);
        txtVentaG90Precio1.setBounds(135, 54, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Precio1);

        txtVentaG90Total1 = new JTextField();
        txtVentaG90Total1.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Total1.setEditable(false);
        txtVentaG90Total1.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Total1.setBackground(Color.WHITE);
        txtVentaG90Total1.setBorder(CELL_BORDER);
        txtVentaG90Total1.setBounds(270, 54, 134, 18);
        panelVentaCombustibles.add(txtVentaG90Total1);

        txtVentaB5Galones1 = new JTextField();
        txtVentaB5Galones1.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Galones1.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Galones1.setBorder(CELL_BORDER);
        txtVentaB5Galones1.setBounds(414, 54, 124, 18);
        panelVentaCombustibles.add(txtVentaB5Galones1);

        txtVentaB5Precio1 = new JTextField();
        txtVentaB5Precio1.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Precio1.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Precio1.setBorder(CELL_BORDER);
        txtVentaB5Precio1.setBounds(538, 54, 135, 18);
        panelVentaCombustibles.add(txtVentaB5Precio1);

        txtVentaB5Total1 = new JTextField();
        txtVentaB5Total1.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Total1.setEditable(false);
        txtVentaB5Total1.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Total1.setBackground(Color.WHITE);
        txtVentaB5Total1.setBorder(CELL_BORDER);
        txtVentaB5Total1.setBounds(673, 54, 133, 18);
        panelVentaCombustibles.add(txtVentaB5Total1);

        txtVentaG90Galones2 = new JTextField();
        txtVentaG90Galones2.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Galones2.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Galones2.setBorder(CELL_BORDER);
        txtVentaG90Galones2.setBounds(0, 72, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Galones2);

        txtVentaG90Precio2 = new JTextField();
        txtVentaG90Precio2.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Precio2.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Precio2.setBorder(CELL_BORDER);
        txtVentaG90Precio2.setBounds(135, 72, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Precio2);

        txtVentaG90Total2 = new JTextField();
        txtVentaG90Total2.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Total2.setEditable(false);
        txtVentaG90Total2.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Total2.setBackground(Color.WHITE);
        txtVentaG90Total2.setBorder(CELL_BORDER);
        txtVentaG90Total2.setBounds(270, 72, 134, 18);
        panelVentaCombustibles.add(txtVentaG90Total2);

        txtVentaB5Galones2 = new JTextField();
        txtVentaB5Galones2.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Galones2.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Galones2.setBorder(CELL_BORDER);
        txtVentaB5Galones2.setBounds(414, 72, 124, 18);
        panelVentaCombustibles.add(txtVentaB5Galones2);

        txtVentaB5Precio2 = new JTextField();
        txtVentaB5Precio2.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Precio2.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Precio2.setBorder(CELL_BORDER);
        txtVentaB5Precio2.setBounds(538, 72, 135, 18);
        panelVentaCombustibles.add(txtVentaB5Precio2);

        txtVentaB5Total2 = new JTextField();
        txtVentaB5Total2.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Total2.setEditable(false);
        txtVentaB5Total2.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Total2.setBackground(Color.WHITE);
        txtVentaB5Total2.setBorder(CELL_BORDER);
        txtVentaB5Total2.setBounds(673, 72, 133, 18);
        panelVentaCombustibles.add(txtVentaB5Total2);

        txtVentaG90Galones3 = new JTextField();
        txtVentaG90Galones3.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Galones3.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Galones3.setBorder(CELL_BORDER);
        txtVentaG90Galones3.setBounds(0, 90, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Galones3);

        txtVentaG90Precio3 = new JTextField();
        txtVentaG90Precio3.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Precio3.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Precio3.setBorder(CELL_BORDER);
        txtVentaG90Precio3.setBounds(135, 90, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Precio3);

        txtVentaG90Total3 = new JTextField();
        txtVentaG90Total3.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Total3.setEditable(false);
        txtVentaG90Total3.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Total3.setBackground(Color.WHITE);
        txtVentaG90Total3.setBorder(CELL_BORDER);
        txtVentaG90Total3.setBounds(270, 90, 134, 18);
        panelVentaCombustibles.add(txtVentaG90Total3);

        txtVentaB5Galones3 = new JTextField();
        txtVentaB5Galones3.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Galones3.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Galones3.setBorder(CELL_BORDER);
        txtVentaB5Galones3.setBounds(414, 90, 124, 18);
        panelVentaCombustibles.add(txtVentaB5Galones3);

        txtVentaB5Precio3 = new JTextField();
        txtVentaB5Precio3.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Precio3.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Precio3.setBorder(CELL_BORDER);
        txtVentaB5Precio3.setBounds(538, 90, 135, 18);
        panelVentaCombustibles.add(txtVentaB5Precio3);

        txtVentaB5Total3 = new JTextField();
        txtVentaB5Total3.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Total3.setEditable(false);
        txtVentaB5Total3.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Total3.setBackground(Color.WHITE);
        txtVentaB5Total3.setBorder(CELL_BORDER);
        txtVentaB5Total3.setBounds(673, 90, 133, 18);
        panelVentaCombustibles.add(txtVentaB5Total3);

        txtVentaG90Galones4 = new JTextField();
        txtVentaG90Galones4.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Galones4.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Galones4.setBorder(CELL_BORDER);
        txtVentaG90Galones4.setBounds(0, 108, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Galones4);

        txtVentaG90Precio4 = new JTextField();
        txtVentaG90Precio4.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Precio4.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Precio4.setBorder(CELL_BORDER);
        txtVentaG90Precio4.setBounds(135, 108, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Precio4);

        txtVentaG90Total4 = new JTextField();
        txtVentaG90Total4.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Total4.setEditable(false);
        txtVentaG90Total4.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Total4.setBackground(Color.WHITE);
        txtVentaG90Total4.setBorder(CELL_BORDER);
        txtVentaG90Total4.setBounds(270, 108, 134, 18);
        panelVentaCombustibles.add(txtVentaG90Total4);

        txtVentaB5Galones4 = new JTextField();
        txtVentaB5Galones4.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Galones4.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Galones4.setBorder(CELL_BORDER);
        txtVentaB5Galones4.setBounds(414, 108, 124, 18);
        panelVentaCombustibles.add(txtVentaB5Galones4);

        txtVentaB5Precio4 = new JTextField();
        txtVentaB5Precio4.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Precio4.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Precio4.setBorder(CELL_BORDER);
        txtVentaB5Precio4.setBounds(538, 108, 135, 18);
        panelVentaCombustibles.add(txtVentaB5Precio4);

        txtVentaB5Total4 = new JTextField();
        txtVentaB5Total4.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Total4.setEditable(false);
        txtVentaB5Total4.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Total4.setBackground(Color.WHITE);
        txtVentaB5Total4.setBorder(CELL_BORDER);
        txtVentaB5Total4.setBounds(673, 108, 133, 18);
        panelVentaCombustibles.add(txtVentaB5Total4);

        txtVentaG90Galones5 = new JTextField();
        txtVentaG90Galones5.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Galones5.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Galones5.setBorder(CELL_BORDER);
        txtVentaG90Galones5.setBounds(0, 126, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Galones5);

        txtVentaG90Precio5 = new JTextField();
        txtVentaG90Precio5.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Precio5.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Precio5.setBorder(CELL_BORDER);
        txtVentaG90Precio5.setBounds(135, 126, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Precio5);

        txtVentaG90Total5 = new JTextField();
        txtVentaG90Total5.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Total5.setEditable(false);
        txtVentaG90Total5.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Total5.setBackground(Color.WHITE);
        txtVentaG90Total5.setBorder(CELL_BORDER);
        txtVentaG90Total5.setBounds(270, 126, 134, 18);
        panelVentaCombustibles.add(txtVentaG90Total5);

        txtVentaB5Galones5 = new JTextField();
        txtVentaB5Galones5.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Galones5.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Galones5.setBorder(CELL_BORDER);
        txtVentaB5Galones5.setBounds(414, 126, 124, 18);
        panelVentaCombustibles.add(txtVentaB5Galones5);

        txtVentaB5Precio5 = new JTextField();
        txtVentaB5Precio5.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Precio5.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Precio5.setBorder(CELL_BORDER);
        txtVentaB5Precio5.setBounds(538, 126, 135, 18);
        panelVentaCombustibles.add(txtVentaB5Precio5);

        txtVentaB5Total5 = new JTextField();
        txtVentaB5Total5.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Total5.setEditable(false);
        txtVentaB5Total5.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Total5.setBackground(Color.WHITE);
        txtVentaB5Total5.setBorder(CELL_BORDER);
        txtVentaB5Total5.setBounds(673, 126, 133, 18);
        panelVentaCombustibles.add(txtVentaB5Total5);

        txtVentaG90Galones6 = new JTextField();
        txtVentaG90Galones6.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Galones6.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Galones6.setBorder(CELL_BORDER);
        txtVentaG90Galones6.setBounds(0, 144, 135, 17);
        panelVentaCombustibles.add(txtVentaG90Galones6);

        txtVentaG90Precio6 = new JTextField();
        txtVentaG90Precio6.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Precio6.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Precio6.setBorder(CELL_BORDER);
        txtVentaG90Precio6.setBounds(135, 144, 135, 17);
        panelVentaCombustibles.add(txtVentaG90Precio6);

        txtVentaG90Total6 = new JTextField();
        txtVentaG90Total6.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Total6.setEditable(false);
        txtVentaG90Total6.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Total6.setBackground(Color.WHITE);
        txtVentaG90Total6.setBorder(CELL_BORDER);
        txtVentaG90Total6.setBounds(270, 144, 134, 17);
        panelVentaCombustibles.add(txtVentaG90Total6);

        txtVentaB5Galones6 = new JTextField();
        txtVentaB5Galones6.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Galones6.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Galones6.setBorder(CELL_BORDER);
        txtVentaB5Galones6.setBounds(414, 144, 124, 17);
        panelVentaCombustibles.add(txtVentaB5Galones6);

        txtVentaB5Precio6 = new JTextField();
        txtVentaB5Precio6.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Precio6.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Precio6.setBorder(CELL_BORDER);
        txtVentaB5Precio6.setBounds(538, 144, 135, 17);
        panelVentaCombustibles.add(txtVentaB5Precio6);

        txtVentaB5Total6 = new JTextField();
        txtVentaB5Total6.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Total6.setEditable(false);
        txtVentaB5Total6.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Total6.setBackground(Color.WHITE);
        txtVentaB5Total6.setBorder(CELL_BORDER);
        txtVentaB5Total6.setBounds(673, 144, 133, 17);
        panelVentaCombustibles.add(txtVentaB5Total6);

        txtVentaG90Galones7 = new JTextField();
        txtVentaG90Galones7.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Galones7.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Galones7.setBorder(CELL_BORDER);
        txtVentaG90Galones7.setBounds(0, 161, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Galones7);

        txtVentaG90Precio7 = new JTextField();
        txtVentaG90Precio7.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Precio7.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Precio7.setBorder(CELL_BORDER);
        txtVentaG90Precio7.setBounds(135, 161, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Precio7);

        txtVentaG90Total7 = new JTextField();
        txtVentaG90Total7.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Total7.setEditable(false);
        txtVentaG90Total7.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Total7.setBackground(Color.WHITE);
        txtVentaG90Total7.setBorder(CELL_BORDER);
        txtVentaG90Total7.setBounds(270, 161, 134, 18);
        panelVentaCombustibles.add(txtVentaG90Total7);

        txtVentaB5Galones7 = new JTextField();
        txtVentaB5Galones7.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Galones7.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Galones7.setBorder(CELL_BORDER);
        txtVentaB5Galones7.setBounds(414, 161, 124, 18);
        panelVentaCombustibles.add(txtVentaB5Galones7);

        txtVentaB5Precio7 = new JTextField();
        txtVentaB5Precio7.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Precio7.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Precio7.setBorder(CELL_BORDER);
        txtVentaB5Precio7.setBounds(538, 161, 135, 18);
        panelVentaCombustibles.add(txtVentaB5Precio7);

        txtVentaB5Total7 = new JTextField();
        txtVentaB5Total7.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Total7.setEditable(false);
        txtVentaB5Total7.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Total7.setBackground(Color.WHITE);
        txtVentaB5Total7.setBorder(CELL_BORDER);
        txtVentaB5Total7.setBounds(673, 161, 133, 18);
        panelVentaCombustibles.add(txtVentaB5Total7);

        txtVentaG90Galones8 = new JTextField();
        txtVentaG90Galones8.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Galones8.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Galones8.setBorder(CELL_BORDER);
        txtVentaG90Galones8.setBounds(0, 179, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Galones8);

        txtVentaG90Precio8 = new JTextField();
        txtVentaG90Precio8.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Precio8.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Precio8.setBorder(CELL_BORDER);
        txtVentaG90Precio8.setBounds(135, 179, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Precio8);

        txtVentaG90Total8 = new JTextField();
        txtVentaG90Total8.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Total8.setEditable(false);
        txtVentaG90Total8.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Total8.setBackground(Color.WHITE);
        txtVentaG90Total8.setBorder(CELL_BORDER);
        txtVentaG90Total8.setBounds(270, 179, 134, 18);
        panelVentaCombustibles.add(txtVentaG90Total8);

        txtVentaB5Galones8 = new JTextField();
        txtVentaB5Galones8.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Galones8.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Galones8.setBorder(CELL_BORDER);
        txtVentaB5Galones8.setBounds(414, 179, 124, 18);
        panelVentaCombustibles.add(txtVentaB5Galones8);

        txtVentaB5Precio8 = new JTextField();
        txtVentaB5Precio8.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Precio8.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Precio8.setBorder(CELL_BORDER);
        txtVentaB5Precio8.setBounds(538, 179, 135, 18);
        panelVentaCombustibles.add(txtVentaB5Precio8);

        txtVentaB5Total8 = new JTextField();
        txtVentaB5Total8.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Total8.setEditable(false);
        txtVentaB5Total8.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Total8.setBackground(Color.WHITE);
        txtVentaB5Total8.setBorder(CELL_BORDER);
        txtVentaB5Total8.setBounds(673, 179, 133, 18);
        panelVentaCombustibles.add(txtVentaB5Total8);

        txtVentaG90Galones9 = new JTextField();
        txtVentaG90Galones9.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Galones9.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Galones9.setBorder(CELL_BORDER);
        txtVentaG90Galones9.setBounds(0, 197, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Galones9);

        txtVentaG90Precio9 = new JTextField();
        txtVentaG90Precio9.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Precio9.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Precio9.setBorder(CELL_BORDER);
        txtVentaG90Precio9.setBounds(135, 197, 135, 18);
        panelVentaCombustibles.add(txtVentaG90Precio9);

        txtVentaG90Total9 = new JTextField();
        txtVentaG90Total9.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaG90Total9.setEditable(false);
        txtVentaG90Total9.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaG90Total9.setBackground(Color.WHITE);
        txtVentaG90Total9.setBorder(CELL_BORDER);
        txtVentaG90Total9.setBounds(270, 197, 134, 18);
        panelVentaCombustibles.add(txtVentaG90Total9);

        txtVentaB5Galones9 = new JTextField();
        txtVentaB5Galones9.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Galones9.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Galones9.setBorder(CELL_BORDER);
        txtVentaB5Galones9.setBounds(414, 197, 124, 18);
        panelVentaCombustibles.add(txtVentaB5Galones9);

        txtVentaB5Precio9 = new JTextField();
        txtVentaB5Precio9.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Precio9.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Precio9.setBorder(CELL_BORDER);
        txtVentaB5Precio9.setBounds(538, 197, 135, 18);
        panelVentaCombustibles.add(txtVentaB5Precio9);

        txtVentaB5Total9 = new JTextField();
        txtVentaB5Total9.setFont(new Font("Arial", Font.BOLD, 17));
        txtVentaB5Total9.setEditable(false);
        txtVentaB5Total9.setHorizontalAlignment(SwingConstants.CENTER);
        txtVentaB5Total9.setBackground(Color.WHITE);
        txtVentaB5Total9.setBorder(CELL_BORDER);
        txtVentaB5Total9.setBounds(673, 197, 133, 18);
        panelVentaCombustibles.add(txtVentaB5Total9);

        JLabel lblTextoSolesG90 = new JLabel("SOLES G90", SwingConstants.LEFT);
        lblTextoSolesG90.setFont(new Font("Arial", Font.BOLD, 12));
        lblTextoSolesG90.setOpaque(true);
        lblTextoSolesG90.setBackground(COLOR_PALE_GREEN);
        lblTextoSolesG90.setBorder(CELL_BORDER);
        lblTextoSolesG90.setBounds(0, 215, 135, 18);
        panelVentaCombustibles.add(lblTextoSolesG90);

        lblSolesG90 = new JLabel();
        lblSolesG90.setFont(new Font("Arial", Font.BOLD, 18));
        lblSolesG90.setHorizontalAlignment(SwingConstants.CENTER);
        lblSolesG90.setOpaque(true);
        lblSolesG90.setBackground(COLOR_YELLOW);
        lblSolesG90.setBorder(CELL_BORDER);
        lblSolesG90.setBounds(135, 215, 269, 18);
        panelVentaCombustibles.add(lblSolesG90);

        JLabel lblTextoSolesB5 = new JLabel("SOLES B-5", SwingConstants.LEFT);
        lblTextoSolesB5.setFont(new Font("Arial", Font.BOLD, 12));
        lblTextoSolesB5.setOpaque(true);
        lblTextoSolesB5.setBackground(COLOR_PEACH);
        lblTextoSolesB5.setBorder(CELL_BORDER);
        lblTextoSolesB5.setBounds(414, 215, 124, 18);
        panelVentaCombustibles.add(lblTextoSolesB5);

        lblSolesB5 = new JLabel();
        lblSolesB5.setFont(new Font("Arial", Font.BOLD, 18));
        lblSolesB5.setHorizontalAlignment(SwingConstants.CENTER);
        lblSolesB5.setOpaque(true);
        lblSolesB5.setBackground(COLOR_YELLOW);
        lblSolesB5.setBorder(CELL_BORDER);
        lblSolesB5.setBounds(538, 215, 268, 18);
        panelVentaCombustibles.add(lblSolesB5);

        JLabel lblTextoTotalGeneral = new JLabel("TOTAL GENERAL COMBUSTIBLES", SwingConstants.CENTER);
        lblTextoTotalGeneral.setFont(new Font("Arial", Font.BOLD, 14));
        lblTextoTotalGeneral.setOpaque(true);
        lblTextoTotalGeneral.setBackground(COLOR_LIGHT_GRAY);
        lblTextoTotalGeneral.setBorder(CELL_BORDER);
        lblTextoTotalGeneral.setBounds(0, 233, 538, 18);
        panelVentaCombustibles.add(lblTextoTotalGeneral);

        lblTotalGeneralCombustibles = new JLabel();
        lblTotalGeneralCombustibles.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotalGeneralCombustibles.setHorizontalAlignment(SwingConstants.CENTER);
        lblTotalGeneralCombustibles.setOpaque(true);
        lblTotalGeneralCombustibles.setBackground(COLOR_YELLOW);
        lblTotalGeneralCombustibles.setBorder(CELL_BORDER);
        lblTotalGeneralCombustibles.setBounds(538, 233, 268, 18);
        panelVentaCombustibles.add(lblTotalGeneralCombustibles);

        /* ================================================================
         * AJUSTES Y CIERRE
         * ================================================================ */
        panelAjustesCierre = new JPanel();
        panelAjustesCierre.setBackground(new Color(249, 247, 253));
        panelAjustesCierre.setBounds(836, 280, 494, 251);
        contentPane.add(panelAjustesCierre);
        panelAjustesCierre.setLayout(null);

        JLabel lblAjustesCierre = new JLabel("AJUSTES Y CIERRE", SwingConstants.CENTER);
        lblAjustesCierre.setFont(new Font("Arial", Font.BOLD, 13));
        lblAjustesCierre.setForeground(Color.WHITE);
        lblAjustesCierre.setOpaque(true);
        lblAjustesCierre.setBackground(COLOR_NAVY);
        lblAjustesCierre.setBorder(CELL_BORDER);
        lblAjustesCierre.setBounds(0, 0, 494, 14);
        panelAjustesCierre.add(lblAjustesCierre);

        JLabel lblConcepto = new JLabel("CONCEPTO", SwingConstants.CENTER);
        lblConcepto.setFont(new Font("Arial", Font.BOLD, 12));
        lblConcepto.setOpaque(true);
        lblConcepto.setBackground(COLOR_SOFT_GRAY);
        lblConcepto.setBorder(CELL_BORDER);
        lblConcepto.setBounds(0, 14, 256, 18);
        panelAjustesCierre.add(lblConcepto);

        JLabel lblSuma = new JLabel("SUMA (+)", SwingConstants.CENTER);
        lblSuma.setFont(new Font("Arial", Font.BOLD, 12));
        lblSuma.setOpaque(true);
        lblSuma.setBackground(COLOR_PALE_GREEN);
        lblSuma.setBorder(CELL_BORDER);
        lblSuma.setBounds(256, 14, 238, 18);
        panelAjustesCierre.add(lblSuma);

        JLabel lblAjusteTotalSoles = new JLabel("TOTAL SOLES", SwingConstants.CENTER);
        lblAjusteTotalSoles.setFont(new Font("Arial", Font.BOLD, 12));
        lblAjusteTotalSoles.setOpaque(true);
        lblAjusteTotalSoles.setBackground(Color.WHITE);
        lblAjusteTotalSoles.setBorder(CELL_BORDER);
        lblAjusteTotalSoles.setBounds(0, 32, 256, 28);
        panelAjustesCierre.add(lblAjusteTotalSoles);

        txtAjusteTotalSolesSuma = new JTextField();
        txtAjusteTotalSolesSuma.setFont(new Font("Arial", Font.BOLD, 18));
        txtAjusteTotalSolesSuma.setHorizontalAlignment(SwingConstants.CENTER);
        txtAjusteTotalSolesSuma.setBorder(CELL_BORDER);
        txtAjusteTotalSolesSuma.setBounds(256, 32, 238, 28);
        panelAjustesCierre.add(txtAjusteTotalSolesSuma);

        JLabel lblAjustePagosClientes = new JLabel("PAGOS CLIENTES", SwingConstants.CENTER);
        lblAjustePagosClientes.setFont(new Font("Arial", Font.BOLD, 12));
        lblAjustePagosClientes.setOpaque(true);
        lblAjustePagosClientes.setBackground(Color.WHITE);
        lblAjustePagosClientes.setBorder(CELL_BORDER);
        lblAjustePagosClientes.setBounds(0, 60, 256, 28);
        panelAjustesCierre.add(lblAjustePagosClientes);

        txtAjustePagosClientesSuma = new JTextField();
        txtAjustePagosClientesSuma.setFont(new Font("Arial", Font.BOLD, 18));
        txtAjustePagosClientesSuma.setHorizontalAlignment(SwingConstants.CENTER);
        txtAjustePagosClientesSuma.setBorder(CELL_BORDER);
        txtAjustePagosClientesSuma.setBounds(256, 60, 238, 28);
        panelAjustesCierre.add(txtAjustePagosClientesSuma);

        JLabel lblAjusteYapeTransferencia = new JLabel("YAPE / TRANSFERENCIA", SwingConstants.CENTER);
        lblAjusteYapeTransferencia.setFont(new Font("Arial", Font.BOLD, 12));
        lblAjusteYapeTransferencia.setOpaque(true);
        lblAjusteYapeTransferencia.setBackground(Color.WHITE);
        lblAjusteYapeTransferencia.setBorder(CELL_BORDER);
        lblAjusteYapeTransferencia.setBounds(0, 88, 256, 28);
        panelAjustesCierre.add(lblAjusteYapeTransferencia);

        txtAjusteYapeTransferenciaSuma = new JTextField();
        txtAjusteYapeTransferenciaSuma.setFont(new Font("Arial", Font.BOLD, 18));
        txtAjusteYapeTransferenciaSuma.setHorizontalAlignment(SwingConstants.CENTER);
        txtAjusteYapeTransferenciaSuma.setBorder(CELL_BORDER);
        txtAjusteYapeTransferenciaSuma.setBounds(256, 88, 238, 28);
        panelAjustesCierre.add(txtAjusteYapeTransferenciaSuma);

        JLabel lblAjusteEfectivoEntregado = new JLabel("EFECTIVO ENTREGADO", SwingConstants.CENTER);
        lblAjusteEfectivoEntregado.setFont(new Font("Arial", Font.BOLD, 15));
        lblAjusteEfectivoEntregado.setOpaque(true);
        lblAjusteEfectivoEntregado.setBackground(Color.WHITE);
        lblAjusteEfectivoEntregado.setBorder(CELL_BORDER);
        lblAjusteEfectivoEntregado.setBounds(0, 116, 256, 28);
        panelAjustesCierre.add(lblAjusteEfectivoEntregado);

        txtAjusteEfectivoEntregadoSuma = new JTextField();
        txtAjusteEfectivoEntregadoSuma.setBackground(Color.YELLOW);
        txtAjusteEfectivoEntregadoSuma.setFont(new Font("Arial", Font.BOLD, 18));
        txtAjusteEfectivoEntregadoSuma.setHorizontalAlignment(SwingConstants.CENTER);
        txtAjusteEfectivoEntregadoSuma.setBorder(CELL_BORDER);
        txtAjusteEfectivoEntregadoSuma.setBounds(256, 116, 238, 28);
        panelAjustesCierre.add(txtAjusteEfectivoEntregadoSuma);

        JLabel lblAjusteClientesDeben = new JLabel("CLIENTES QUE DEBEN", SwingConstants.CENTER);
        lblAjusteClientesDeben.setFont(new Font("Arial", Font.BOLD, 12));
        lblAjusteClientesDeben.setOpaque(true);
        lblAjusteClientesDeben.setBackground(Color.WHITE);
        lblAjusteClientesDeben.setBorder(CELL_BORDER);
        lblAjusteClientesDeben.setBounds(0, 144, 256, 28);
        panelAjustesCierre.add(lblAjusteClientesDeben);

        txtAjusteClientesDebenSuma = new JTextField();
        txtAjusteClientesDebenSuma.setFont(new Font("Arial", Font.BOLD, 18));
        txtAjusteClientesDebenSuma.setHorizontalAlignment(SwingConstants.CENTER);
        txtAjusteClientesDebenSuma.setBorder(CELL_BORDER);
        txtAjusteClientesDebenSuma.setBounds(256, 144, 238, 28);
        panelAjustesCierre.add(txtAjusteClientesDebenSuma);

        JLabel lblAjusteOtrosPagos = new JLabel("LUBRICANTES", SwingConstants.CENTER);
        lblAjusteOtrosPagos.setFont(new Font("Arial", Font.BOLD, 12));
        lblAjusteOtrosPagos.setOpaque(true);
        lblAjusteOtrosPagos.setBackground(Color.WHITE);
        lblAjusteOtrosPagos.setBorder(CELL_BORDER);
        lblAjusteOtrosPagos.setBounds(0, 172, 256, 28);
        panelAjustesCierre.add(lblAjusteOtrosPagos);

        txtAjusteOtrosPagoLubricantessSuma = new JTextField();
        txtAjusteOtrosPagoLubricantessSuma.setFont(new Font("Arial", Font.BOLD, 18));
        txtAjusteOtrosPagoLubricantessSuma.setHorizontalAlignment(SwingConstants.CENTER);
        txtAjusteOtrosPagoLubricantessSuma.setBorder(CELL_BORDER);
        txtAjusteOtrosPagoLubricantessSuma.setBounds(256, 172, 238, 28);
        panelAjustesCierre.add(txtAjusteOtrosPagoLubricantessSuma);

        JLabel lblAjusteDiferencia = new JLabel("AJUSTE / DIFERENCIA", SwingConstants.CENTER);
        lblAjusteDiferencia.setFont(new Font("Arial", Font.BOLD, 12));
        lblAjusteDiferencia.setOpaque(true);
        lblAjusteDiferencia.setBackground(Color.WHITE);
        lblAjusteDiferencia.setBorder(CELL_BORDER);
        lblAjusteDiferencia.setBounds(0, 200, 256, 28);
        panelAjustesCierre.add(lblAjusteDiferencia);

        txtAjusteDiferenciaSuma = new JTextField();
        txtAjusteDiferenciaSuma.setFont(new Font("Arial", Font.BOLD, 18));
        txtAjusteDiferenciaSuma.setHorizontalAlignment(SwingConstants.CENTER);
        txtAjusteDiferenciaSuma.setBorder(CELL_BORDER);
        txtAjusteDiferenciaSuma.setBounds(256, 200, 238, 28);
        panelAjustesCierre.add(txtAjusteDiferenciaSuma);
        
                JLabel lblTextoTotalKristalina = new JLabel("TOTAL EN TURNO", SwingConstants.CENTER);
                lblTextoTotalKristalina.setBounds(0, 229, 256, 22);
                panelAjustesCierre.add(lblTextoTotalKristalina);
                lblTextoTotalKristalina.setFont(new Font("Arial", Font.BOLD, 15));
                lblTextoTotalKristalina.setOpaque(true);
                lblTextoTotalKristalina.setBackground(COLOR_LIGHT_GRAY);
                lblTextoTotalKristalina.setBorder(CELL_BORDER);
                
                        lblTotalKristalina = new JLabel();
                        lblTotalKristalina.setBounds(256, 229, 238, 22);
                        panelAjustesCierre.add(lblTotalKristalina);
                        lblTotalKristalina.setFont(new Font("Arial", Font.BOLD, 15));
                        lblTotalKristalina.setHorizontalAlignment(SwingConstants.CENTER);
                        lblTotalKristalina.setOpaque(true);
                        lblTotalKristalina.setBackground(COLOR_YELLOW);
                        lblTotalKristalina.setBorder(CELL_BORDER);

        /* ================================================================
         * OBSERVACIONES
         * ================================================================ */
        panelObservaciones = new JPanel();
        panelObservaciones.setBackground(new Color(247, 252, 246));
        panelObservaciones.setBounds(20, 543, 385, 134);
        contentPane.add(panelObservaciones);
        panelObservaciones.setLayout(null);

        txtObservaciones = new JTextArea();
        txtObservaciones.setFont(new Font("Arial", Font.PLAIN, 15));
        txtObservaciones.setText("observaciones :");
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setWrapStyleWord(true);
        txtObservaciones.setBackground(new Color(249, 253, 248));
        txtObservaciones.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(new Color(119, 145, 126), 14, 2),
                BorderFactory.createEmptyBorder(7, 11, 7, 11)
        ));
        txtObservaciones.setBounds(0, 0, 385, 134);
        panelObservaciones.add(txtObservaciones);

        /* ================================================================
         * KRISTALINA
         * ================================================================ */
        panelKristalina = new JPanel();
        panelKristalina.setBackground(new Color(246, 251, 252));
        panelKristalina.setBounds(836, 543, 494, 135);
        contentPane.add(panelKristalina);
        panelKristalina.setLayout(null);

        JLabel lblKristalina = new JLabel("KRISTALINA", SwingConstants.CENTER);
        lblKristalina.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 13));
        lblKristalina.setOpaque(true);
        lblKristalina.setBackground(COLOR_SOFT_GRAY);
        lblKristalina.setBorder(CELL_BORDER);
        lblKristalina.setBounds(0, 0, 494, 22);
        panelKristalina.add(lblKristalina);

        JLabel lblDetalle = new JLabel("DETALLE", SwingConstants.CENTER);
        lblDetalle.setFont(new Font("Arial", Font.BOLD, 12));
        lblDetalle.setOpaque(true);
        lblDetalle.setBackground(COLOR_SOFT_GRAY);
        lblDetalle.setBorder(CELL_BORDER);
        lblDetalle.setBounds(0, 22, 256, 19);
        panelKristalina.add(lblDetalle);

        JLabel lblPagoKristalina = new JLabel("PAGO", SwingConstants.CENTER);
        lblPagoKristalina.setFont(new Font("Arial", Font.BOLD, 12));
        lblPagoKristalina.setOpaque(true);
        lblPagoKristalina.setBackground(COLOR_SOFT_GRAY);
        lblPagoKristalina.setBorder(CELL_BORDER);
        lblPagoKristalina.setBounds(256, 22, 119, 19);
        panelKristalina.add(lblPagoKristalina);

        JLabel lblDebeKristalina = new JLabel("DEBE", SwingConstants.CENTER);
        lblDebeKristalina.setFont(new Font("Arial", Font.BOLD, 12));
        lblDebeKristalina.setOpaque(true);
        lblDebeKristalina.setBackground(COLOR_SOFT_GRAY);
        lblDebeKristalina.setBorder(CELL_BORDER);
        lblDebeKristalina.setBounds(375, 22, 119, 19);
        panelKristalina.add(lblDebeKristalina);

        txtKristalinaDetalle1 = new JTextField();
        txtKristalinaDetalle1.setFont(new Font("Arial", Font.BOLD, 15));
        txtKristalinaDetalle1.setHorizontalAlignment(SwingConstants.CENTER);
        txtKristalinaDetalle1.setBorder(CELL_BORDER);
        txtKristalinaDetalle1.setBounds(0, 41, 256, 18);
        panelKristalina.add(txtKristalinaDetalle1);

        txtKristalinaPago1 = new JTextField();
        txtKristalinaPago1.setFont(new Font("Arial", Font.BOLD, 15));
        txtKristalinaPago1.setHorizontalAlignment(SwingConstants.CENTER);
        txtKristalinaPago1.setBorder(CELL_BORDER);
        txtKristalinaPago1.setBounds(256, 41, 119, 18);
        panelKristalina.add(txtKristalinaPago1);

        txtKristalinaDebe1 = new JTextField();
        txtKristalinaDebe1.setFont(new Font("Arial", Font.BOLD, 15));
        txtKristalinaDebe1.setHorizontalAlignment(SwingConstants.CENTER);
        txtKristalinaDebe1.setBorder(CELL_BORDER);
        txtKristalinaDebe1.setBounds(375, 41, 119, 18);
        panelKristalina.add(txtKristalinaDebe1);

        txtKristalinaDetalle2 = new JTextField();
        txtKristalinaDetalle2.setFont(new Font("Arial", Font.BOLD, 15));
        txtKristalinaDetalle2.setHorizontalAlignment(SwingConstants.CENTER);
        txtKristalinaDetalle2.setBorder(CELL_BORDER);
        txtKristalinaDetalle2.setBounds(0, 59, 256, 18);
        panelKristalina.add(txtKristalinaDetalle2);

        txtKristalinaPago2 = new JTextField();
        txtKristalinaPago2.setFont(new Font("Arial", Font.BOLD, 15));
        txtKristalinaPago2.setHorizontalAlignment(SwingConstants.CENTER);
        txtKristalinaPago2.setBorder(CELL_BORDER);
        txtKristalinaPago2.setBounds(256, 59, 119, 18);
        panelKristalina.add(txtKristalinaPago2);

        txtKristalinaDebe2 = new JTextField();
        txtKristalinaDebe2.setFont(new Font("Arial", Font.BOLD, 15));
        txtKristalinaDebe2.setHorizontalAlignment(SwingConstants.CENTER);
        txtKristalinaDebe2.setBorder(CELL_BORDER);
        txtKristalinaDebe2.setBounds(375, 59, 119, 18);
        panelKristalina.add(txtKristalinaDebe2);

        txtKristalinaDetalle3 = new JTextField();
        txtKristalinaDetalle3.setFont(new Font("Arial", Font.BOLD, 15));
        txtKristalinaDetalle3.setHorizontalAlignment(SwingConstants.CENTER);
        txtKristalinaDetalle3.setBorder(CELL_BORDER);
        txtKristalinaDetalle3.setBounds(0, 77, 256, 18);
        panelKristalina.add(txtKristalinaDetalle3);

        txtKristalinaPago3 = new JTextField();
        txtKristalinaPago3.setFont(new Font("Arial", Font.BOLD, 15));
        txtKristalinaPago3.setHorizontalAlignment(SwingConstants.CENTER);
        txtKristalinaPago3.setBorder(CELL_BORDER);
        txtKristalinaPago3.setBounds(256, 77, 119, 18);
        panelKristalina.add(txtKristalinaPago3);

        txtKristalinaDebe3 = new JTextField();
        txtKristalinaDebe3.setFont(new Font("Arial", Font.BOLD, 15));
        txtKristalinaDebe3.setHorizontalAlignment(SwingConstants.CENTER);
        txtKristalinaDebe3.setBorder(CELL_BORDER);
        txtKristalinaDebe3.setBounds(375, 77, 119, 18);
        panelKristalina.add(txtKristalinaDebe3);
        
        txtEfectivoEntregadoFinal = new JTextField();
        txtEfectivoEntregadoFinal.setBounds(313, 101, 181, 34);
        txtEfectivoEntregadoFinal.setHorizontalAlignment(
                SwingConstants.CENTER
        );
        txtEfectivoEntregadoFinal.setFont(
                new Font("Arial", Font.BOLD, 20)
        );
        txtEfectivoEntregadoFinal.setBackground(Color.YELLOW);
        txtEfectivoEntregadoFinal.setBorder(CELL_BORDER);

        panelKristalina.add(
                txtEfectivoEntregadoFinal
        );
        
                JLabel lblTextoSubtotal = new JLabel("EFECTIVO ENTREGADO FINAL", SwingConstants.CENTER);
                lblTextoSubtotal.setBounds(-35, 101, 350, 34);
                panelKristalina.add(lblTextoSubtotal);
                lblTextoSubtotal.setFont(new Font("Arial", Font.BOLD, 14));
                lblTextoSubtotal.setOpaque(true);
                lblTextoSubtotal.setBackground(COLOR_LIGHT_GRAY);
                lblTextoSubtotal.setBorder(CELL_BORDER);

        //NO EDITABLES
        txtG90Totalbloque1.setEditable(false);
        txtPetroleoTotalBloque2.setEditable(false);
        txtPetroleoTotalBloque3.setEditable(false);
        txtG90Totalbloque4.setEditable(false);
        txtG90TotalBloque5.setEditable(false);
        txtPetroleoTotalBloque6.setEditable(false);
        
        JLabel lblIngresos = new JLabel("INGRESOS", SwingConstants.CENTER);
        lblIngresos.setOpaque(true);
        lblIngresos.setFont(new Font("Arial", Font.BOLD, 12));
        lblIngresos.setBorder(CELL_BORDER);
        lblIngresos.setBackground(new Color(227, 223, 235));
        lblIngresos.setBounds(667, 115, 78, 18);
        panelSurtidores.add(lblIngresos);
        
        textLubricanteIngresoStihl = new JTextField();
        textLubricanteIngresoStihl.setFont(new Font("Tahoma", Font.BOLD, 14));
        textLubricanteIngresoStihl.setHorizontalAlignment(SwingConstants.CENTER);
        textLubricanteIngresoStihl.setBorder(CELL_BORDER);
        textLubricanteIngresoStihl.setBounds(667, 133, 78, 18);
        panelSurtidores.add(textLubricanteIngresoStihl);
        
        textLubricanteIngresoMobil = new JTextField();
        textLubricanteIngresoMobil.setFont(new Font("Tahoma", Font.BOLD, 14));
        textLubricanteIngresoMobil.setHorizontalAlignment(SwingConstants.CENTER);
        textLubricanteIngresoMobil.setBorder(CELL_BORDER);
        textLubricanteIngresoMobil.setBounds(667, 151, 78, 18);
        panelSurtidores.add(textLubricanteIngresoMobil);
        
        textLubricanteIngresoHusqvarna = new JTextField();
        textLubricanteIngresoHusqvarna.setFont(new Font("Tahoma", Font.BOLD, 14));
        textLubricanteIngresoHusqvarna.setHorizontalAlignment(SwingConstants.CENTER);
        textLubricanteIngresoHusqvarna.setBorder(CELL_BORDER);
        textLubricanteIngresoHusqvarna.setBounds(667, 169, 78, 18);
        panelSurtidores.add(textLubricanteIngresoHusqvarna);
        
        textLubricanteIngresoShell = new JTextField();
        textLubricanteIngresoShell.setFont(new Font("Tahoma", Font.BOLD, 14));
        textLubricanteIngresoShell.setHorizontalAlignment(SwingConstants.CENTER);
        textLubricanteIngresoShell.setBorder(CELL_BORDER);
        textLubricanteIngresoShell.setBounds(667, 187, 78, 18);
        panelSurtidores.add(textLubricanteIngresoShell);
        
        JLabel lblITotal = new JLabel("Total S/.", SwingConstants.CENTER);
        lblITotal.setOpaque(true);
        lblITotal.setFont(new Font("Arial", Font.BOLD, 12));
        lblITotal.setBorder(CELL_BORDER);
        lblITotal.setBackground(new Color(227, 223, 235));
        lblITotal.setBounds(745, 115, 61, 18);
        panelSurtidores.add(lblITotal);
        
        txtTotalLubricantesSoles = new JTextField();
        txtTotalLubricantesSoles.setFont(new Font("Arial", Font.BOLD, 18));
        txtTotalLubricantesSoles.setHorizontalAlignment(SwingConstants.CENTER);
        txtTotalLubricantesSoles.setBorder(CELL_BORDER);
        txtTotalLubricantesSoles.setEditable(false);
        txtTotalLubricantesSoles.setBounds(745, 187, 61, 18);
        panelSurtidores.add(txtTotalLubricantesSoles);
        
        JButton btnREGISTRARTURNO = new BotonRegistrarTurno();
        btnREGISTRARTURNO.setBounds(442, 543, 365, 134);
        contentPane.add(btnREGISTRARTURNO);
        
                txtKristalinaDetalle4 = new JTextField();
                txtKristalinaDetalle4.setEditable(false);
                txtKristalinaDetalle4.setEnabled(false);
                txtKristalinaDetalle4.setBounds(429, 670, 256, 19);
                contentPane.add(txtKristalinaDetalle4);
                txtKristalinaDetalle4.setFont(new Font("Arial", Font.BOLD, 15));
                txtKristalinaDetalle4.setHorizontalAlignment(SwingConstants.CENTER);
                txtKristalinaDetalle4.setBorder(null);
                
                        txtKristalinaPago4 = new JTextField();
                        txtKristalinaPago4.setEnabled(false);
                        txtKristalinaPago4.setEditable(false);
                        txtKristalinaPago4.setBounds(415, 670, 119, 19);
                        contentPane.add(txtKristalinaPago4);
                        txtKristalinaPago4.setFont(new Font("Arial", Font.BOLD, 15));
                        txtKristalinaPago4.setHorizontalAlignment(SwingConstants.CENTER);
                        txtKristalinaPago4.setBorder(null);
                        
                                txtKristalinaDebe4 = new JTextField();
                                txtKristalinaDebe4.setEnabled(false);
                                txtKristalinaDebe4.setEditable(false);
                                txtKristalinaDebe4.setBounds(552, 670, 119, 19);
                                contentPane.add(txtKristalinaDebe4);
                                txtKristalinaDebe4.setFont(new Font("Arial", Font.BOLD, 15));
                                txtKristalinaDebe4.setHorizontalAlignment(SwingConstants.CENTER);
                                txtKristalinaDebe4.setBorder(null);
        btnREGISTRARTURNO.addActionListener(e -> registrarTurnoEnTxt());

        //METODOS DE INICIO
        activarCalculoAutomaticoHorometro();
        activarCalculoAutomaticoLubricantes();
        activarCalculoAutomaticoVentaCombustibles();
        activarCalculoAutomaticoPagosYDeudas();
        configurarAjustesYCierre();
        cargarUltimosHorometrosComoInicio();
        cargarUltimoStockLubricantes();
        cargarEstadoTurnoOperativo();
    }

    private static final class BordeRedondeado extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final Color color;
        private final int arco;
        private final int grosor;

        private BordeRedondeado(Color color, int arco, int grosor) {
            this.color = color;
            this.arco = arco;
            this.grosor = grosor;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int margen = grosor + 2;
            return new Insets(margen, margen, margen, margen);
        }

        @Override
        public void paintBorder(
                Component c,
                Graphics g,
                int x,
                int y,
                int width,
                int height) {

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setColor(color);
            g2.setStroke(new BasicStroke(grosor));
            int ajuste = grosor / 2;
            g2.drawRoundRect(
                    x + ajuste,
                    y + ajuste,
                    width - grosor,
                    height - grosor,
                    arco,
                    arco
            );
            g2.dispose();
        }
    }

    private static final class BotonRegistrarTurno extends JButton {
        private static final long serialVersionUID = 1L;

        private BotonRegistrarTurno() {
            super("REGISTRAR TURNO");
            setFont(new Font("Arial", Font.BOLD, 28));
            setForeground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Guarda los datos y finaliza el registro del turno");
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setMargin(new Insets(0, 0, 0, 0));
            getAccessibleContext().setAccessibleDescription(
                    "Registrar y guardar el turno actual"
            );
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int ancho = getWidth();
            int alto = getHeight();
            boolean presionado = getModel().isPressed();
            boolean encima = getModel().isRollover();
            int desplazamiento = presionado ? 3 : 0;

            g2.setColor(new Color(31, 77, 71, 45));
            g2.fillRoundRect(5, 7, ancho - 10, alto - 11, 24, 24);

            Color arriba = encima
                    ? new Color(48, 174, 135)
                    : new Color(73, 170, 138);
            Color abajo = encima
                    ? new Color(25, 126, 102)
                    : new Color(38, 128, 107);
            g2.setPaint(new GradientPaint(
                    0,
                    desplazamiento,
                    arriba,
                    0,
                    alto,
                    abajo
            ));
            g2.fillRoundRect(
                    1,
                    1 + desplazamiento,
                    ancho - 8,
                    alto - 9,
                    24,
                    24
            );

            g2.setColor(new Color(255, 255, 255, 85));
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(
                    2,
                    2 + desplazamiento,
                    ancho - 10,
                    alto - 11,
                    22,
                    22
            );

            int icono = 43;
            int iconoX = 27;
            int iconoY = (alto - icono) / 2 + desplazamiento - 2;
            g2.setColor(new Color(255, 255, 255, 45));
            g2.fillOval(iconoX, iconoY, icono, icono);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(
                    4.0f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));
            g2.drawLine(
                    iconoX + 11,
                    iconoY + 23,
                    iconoX + 19,
                    iconoY + 31
            );
            g2.drawLine(
                    iconoX + 19,
                    iconoY + 31,
                    iconoX + 34,
                    iconoY + 13
            );

            int inicioTexto = 82;
            int anchoTexto = ancho - inicioTexto - 12;
            Font fuenteTitulo = getFont();
            g2.setFont(fuenteTitulo);
            g2.setColor(Color.WHITE);
            dibujarTextoCentrado(
                    g2,
                    "REGISTRAR TURNO",
                    inicioTexto,
                    anchoTexto,
                    alto / 2 - 3 + desplazamiento
            );

            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.setColor(new Color(226, 255, 246));
            dibujarTextoCentrado(
                    g2,
                    "GUARDAR Y FINALIZAR",
                    inicioTexto,
                    anchoTexto,
                    alto / 2 + 23 + desplazamiento
            );

            if (hasFocus()) {
                g2.setColor(new Color(210, 255, 240));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(6, 6, ancho - 18, alto - 19, 19, 19);
            }

            g2.dispose();
        }

        private static void dibujarTextoCentrado(
                Graphics2D g2,
                String texto,
                int x,
                int ancho,
                int y) {

            FontMetrics metricas = g2.getFontMetrics();
            int textoX = x + (ancho - metricas.stringWidth(texto)) / 2;
            g2.drawString(texto, textoX, y);
        }
    }
    
    public void calcularHorometro() {

        BigDecimal g90Bloque1 = calcularBloque(
                txtG90InicioBloque1,
                txtG90FinBloque1,
                txtG90Totalbloque1
        );

        BigDecimal petroleoBloque2 = calcularBloque(
                txtPetroleoInicioBloque2,
                txtPetroleoFinBloque2,
                txtPetroleoTotalBloque2
        );

        BigDecimal petroleoBloque3 = calcularBloque(
                txtPetroleoInicioBloque3,
                txtPetroleoFinBloque3,
                txtPetroleoTotalBloque3
        );

        BigDecimal g90Bloque4 = calcularBloque(
                txtG90InicioBloque4,
                txtG90FinBloque4,
                txtG90Totalbloque4
        );

        BigDecimal g90Bloque5 = calcularBloque(
                txtG90InicioBloque5,
                txtG90FinBloque5,
                txtG90TotalBloque5
        );

        BigDecimal petroleoBloque6 = calcularBloque(
                txtPetroleoIncioBloque6, // Mantengo "Incio" porque así está tu variable
                txtPetroleoFinBloque6,
                txtPetroleoTotalBloque6
        );

        mostrarSuma(
                lblGalonesTotalG90,
                g90Bloque1,
                g90Bloque4,
                g90Bloque5
        );

        mostrarSuma(
                lblGalonesTotalB5,
                petroleoBloque2,
                petroleoBloque3,
                petroleoBloque6
        );
    }

    private BigDecimal calcularBloque(
            JTextField campoInicio,
            JTextField campoFinal,
            JTextField campoTotal) {

        String textoInicio = normalizarNumero(campoInicio.getText());
        String textoFinal = normalizarNumero(campoFinal.getText());

        if (textoInicio.isEmpty() && textoFinal.isEmpty()) {
            campoTotal.setText("");
            campoTotal.setBackground(Color.WHITE);
            return BigDecimal.ZERO;
        }

        if (textoInicio.isEmpty() || textoFinal.isEmpty()) {
            marcarError(campoTotal, "FALTA DATO");
            return null;
        }

        try {
            BigDecimal horometroInicio = new BigDecimal(textoInicio);
            BigDecimal horometroFinal = new BigDecimal(textoFinal);

            BigDecimal galonesVendidos =
                    horometroFinal.subtract(horometroInicio);

            if (galonesVendidos.signum() < 0) {
                marcarError(campoTotal, "REVISAR");
                return null;
            }

            campoTotal.setBackground(Color.WHITE);
            campoTotal.setText(formatearNumero(galonesVendidos));

            return galonesVendidos;

        } catch (NumberFormatException e) {
            marcarError(campoTotal, "REVISAR");
            return null;
        }
    }

//METODO HOROMETRO Y EL TOTAL EN GALONES------------------------------------------------------------------------
    private void mostrarSuma(JLabel campoResultado, BigDecimal... bloques) {

        BigDecimal total = BigDecimal.ZERO;

        for (BigDecimal bloque : bloques) {
            if (bloque == null) {
                campoResultado.setText("REVISAR");
                return;
            }

            total = total.add(bloque);
        }

        campoResultado.setText(formatearNumero(total));
    }

    private String normalizarNumero(String texto) {

        if (texto == null) {
            return "";
        }

        return texto.trim().replace(',', '.');
    }

    private String formatearNumero(BigDecimal numero) {
        return numero.stripTrailingZeros().toPlainString();
    }

    private void marcarError(JTextField campo, String mensaje) {
        campo.setText(mensaje);
        campo.setBackground(new Color(255, 220, 220));
    }

    private void activarCalculoAutomaticoHorometro() {

        DocumentListener listenerHorometro = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                calcularHorometro();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                calcularHorometro();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                calcularHorometro();
            }
        };

        // BLOQUE 1 - G90
        txtG90InicioBloque1.getDocument().addDocumentListener(listenerHorometro);
        txtG90FinBloque1.getDocument().addDocumentListener(listenerHorometro);

        // BLOQUE 2 - PETRÓLEO
        txtPetroleoInicioBloque2.getDocument().addDocumentListener(listenerHorometro);
        txtPetroleoFinBloque2.getDocument().addDocumentListener(listenerHorometro);

        // BLOQUE 3 - PETRÓLEO
        txtPetroleoInicioBloque3.getDocument().addDocumentListener(listenerHorometro);
        txtPetroleoFinBloque3.getDocument().addDocumentListener(listenerHorometro);

        // BLOQUE 4 - G90
        txtG90InicioBloque4.getDocument().addDocumentListener(listenerHorometro);
        txtG90FinBloque4.getDocument().addDocumentListener(listenerHorometro);

        // BLOQUE 5 - G90
        txtG90InicioBloque5.getDocument().addDocumentListener(listenerHorometro);
        txtG90FinBloque5.getDocument().addDocumentListener(listenerHorometro);

        // BLOQUE 6 - PETRÓLEO
        txtPetroleoIncioBloque6.getDocument().addDocumentListener(listenerHorometro);
        txtPetroleoFinBloque6.getDocument().addDocumentListener(listenerHorometro);
    }

//METODO LUBRICANTES ---------------------------------------------------------------------------------------

    public void calcularTotalLubricantes() {

        try {
            BigDecimal vendidoStihl =
                    obtenerCantidad(txtLubricanteStihlVendido);

            BigDecimal vendidoHusqvarna =
                    obtenerCantidad(txtLubricanteHusqvarnaVendido);

            BigDecimal vendidoMobil =
                    obtenerCantidad(txtLubricanteMobilVendido);

            BigDecimal vendidoShell =
                    obtenerCantidad(txtLubricanteShellVendido);

            BigDecimal totalStihl =
                    vendidoStihl.multiply(PRECIO_STIHL);

            BigDecimal totalHusqvarna =
                    vendidoHusqvarna.multiply(PRECIO_HUSQVARNA);

            BigDecimal totalMobil =
                    vendidoMobil.multiply(PRECIO_MOBIL);

            BigDecimal totalShell =
                    vendidoShell.multiply(PRECIO_SHELL);

            BigDecimal totalLubricantes = totalStihl
                    .add(totalHusqvarna)
                    .add(totalMobil)
                    .add(totalShell);

            txtTotalLubricantesSoles.setText(
                    totalLubricantes
                            .setScale(2, RoundingMode.HALF_UP)
                            .toPlainString()
            );

        } catch (NumberFormatException e) {
        	txtTotalLubricantesSoles.setText("REVISAR");
        }
    }

    private BigDecimal obtenerCantidad(JTextField campo) {

        String texto = campo.getText()
                .trim()
                .replace(',', '.');

        if (texto.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(texto);
    }

    /**
     * Recalcula tanto el dinero vendido como el stock restante.
     */
    private void recalcularLubricantes() {
        calcularTotalLubricantes();
        calcularStockLubricantes();
    }

    /**
     * QUEDAN = STOCK INICIAL + INGRESOS - VENDIDO
     *
     * El stock inicial es el QUEDAN del ultimo registro guardado.
     * Si todavia no existe historial para un producto, QUEDAN sigue siendo
     * manual para poder crear la primera base de stock.
     */
    private void calcularStockLubricantes() {

        calcularStockProducto(
                stockInicialStihl,
                txtLubricanteStihlVendido,
                textLubricanteIngresoStihl,
                txtLubricanteStihlQuedan
        );

        calcularStockProducto(
                stockInicialMobil,
                txtLubricanteMobilVendido,
                textLubricanteIngresoMobil,
                txtLubricanteMobilQuedan
        );

        calcularStockProducto(
                stockInicialHusqvarna,
                txtLubricanteHusqvarnaVendido,
                textLubricanteIngresoHusqvarna,
                txtLubricanteHusqvarnaQuedan
        );

        calcularStockProducto(
                stockInicialShell,
                txtLubricanteShellVendido,
                textLubricanteIngresoShell,
                txtLubricanteShellQuedan
        );
    }

    private void calcularStockProducto(
            BigDecimal stockInicial,
            JTextField campoVendido,
            JTextField campoIngreso,
            JTextField campoQuedan) {

        if (stockInicial == null) {
            return;
        }

        try {
            BigDecimal vendido = obtenerCantidad(campoVendido);
            BigDecimal ingreso = obtenerCantidad(campoIngreso);

            BigDecimal stockActual = stockInicial
                    .add(ingreso)
                    .subtract(vendido);

            if (vendido.signum() < 0
                    || ingreso.signum() < 0
                    || stockActual.signum() < 0) {

                campoQuedan.setText("REVISAR");
                campoQuedan.setBackground(new Color(255, 220, 220));
                return;
            }

            campoQuedan.setText(formatearNumero(stockActual));
            campoQuedan.setBackground(Color.WHITE);

        } catch (NumberFormatException e) {
            campoQuedan.setText("REVISAR");
            campoQuedan.setBackground(new Color(255, 220, 220));
        }
    }
    
    private void activarCalculoAutomaticoLubricantes() {

        DocumentListener listenerLubricantes = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                recalcularLubricantes();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recalcularLubricantes();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recalcularLubricantes();
            }
        };

        txtLubricanteStihlVendido
                .getDocument()
                .addDocumentListener(listenerLubricantes);

        txtLubricanteHusqvarnaVendido
                .getDocument()
                .addDocumentListener(listenerLubricantes);

        txtLubricanteMobilVendido
                .getDocument()
                .addDocumentListener(listenerLubricantes);

        txtLubricanteShellVendido
                .getDocument()
                .addDocumentListener(listenerLubricantes);

        textLubricanteIngresoStihl
                .getDocument()
                .addDocumentListener(listenerLubricantes);

        textLubricanteIngresoMobil
                .getDocument()
                .addDocumentListener(listenerLubricantes);

        textLubricanteIngresoHusqvarna
                .getDocument()
                .addDocumentListener(listenerLubricantes);

        textLubricanteIngresoShell
                .getDocument()
                .addDocumentListener(listenerLubricantes);

        recalcularLubricantes();
    }

//METODO VENTAS DE COMBUSTIBLES ---------------------------------------------------------------------------------------

    public void calcularVentaCombustibles() {

        BigDecimal subtotalG90 = sumarFilasCombustible(
                new JTextField[] {
                        txtVentaG90Galones1,
                        txtVentaG90Galones2,
                        txtVentaG90Galones3,
                        txtVentaG90Galones4,
                        txtVentaG90Galones5,
                        txtVentaG90Galones6,
                        txtVentaG90Galones7,
                        txtVentaG90Galones8,
                        txtVentaG90Galones9
                },
                new JTextField[] {
                        txtVentaG90Precio1,
                        txtVentaG90Precio2,
                        txtVentaG90Precio3,
                        txtVentaG90Precio4,
                        txtVentaG90Precio5,
                        txtVentaG90Precio6,
                        txtVentaG90Precio7,
                        txtVentaG90Precio8,
                        txtVentaG90Precio9
                },
                new JTextField[] {
                        txtVentaG90Total1,
                        txtVentaG90Total2,
                        txtVentaG90Total3,
                        txtVentaG90Total4,
                        txtVentaG90Total5,
                        txtVentaG90Total6,
                        txtVentaG90Total7,
                        txtVentaG90Total8,
                        txtVentaG90Total9
                }
        );

        BigDecimal subtotalB5 = sumarFilasCombustible(
                new JTextField[] {
                        txtVentaB5Galones1,
                        txtVentaB5Galones2,
                        txtVentaB5Galones3,
                        txtVentaB5Galones4,
                        txtVentaB5Galones5,
                        txtVentaB5Galones6,
                        txtVentaB5Galones7,
                        txtVentaB5Galones8,
                        txtVentaB5Galones9
                },
                new JTextField[] {
                        txtVentaB5Precio1,
                        txtVentaB5Precio2,
                        txtVentaB5Precio3,
                        txtVentaB5Precio4,
                        txtVentaB5Precio5,
                        txtVentaB5Precio6,
                        txtVentaB5Precio7,
                        txtVentaB5Precio8,
                        txtVentaB5Precio9
                },
                new JTextField[] {
                        txtVentaB5Total1,
                        txtVentaB5Total2,
                        txtVentaB5Total3,
                        txtVentaB5Total4,
                        txtVentaB5Total5,
                        txtVentaB5Total6,
                        txtVentaB5Total7,
                        txtVentaB5Total8,
                        txtVentaB5Total9
                }
        );

        if (subtotalG90 == null) {
            lblSolesG90.setText("REVISAR");
        } else {
            lblSolesG90.setText(formatearDinero(subtotalG90));
        }

        if (subtotalB5 == null) {
            lblSolesB5.setText("REVISAR");
        } else {
            lblSolesB5.setText(formatearDinero(subtotalB5));
        }

        if (subtotalG90 == null || subtotalB5 == null) {
            lblTotalGeneralCombustibles.setText("REVISAR");
        } else {
            BigDecimal totalGeneral = subtotalG90.add(subtotalB5);

            lblTotalGeneralCombustibles.setText(
                    formatearDinero(totalGeneral)
            );
        }
    }
    private BigDecimal sumarFilasCombustible(
            JTextField[] camposGalones,
            JTextField[] camposPrecio,
            JTextField[] camposTotal) {

        BigDecimal subtotal = BigDecimal.ZERO;
        boolean existeError = false;

        for (int i = 0; i < camposGalones.length; i++) {

            BigDecimal totalFila = calcularFilaCombustible(
                    camposGalones[i],
                    camposPrecio[i],
                    camposTotal[i]
            );

            if (totalFila == null) {
                existeError = true;
            } else {
                subtotal = subtotal.add(totalFila);
            }
        }

        if (existeError) {
            return null;
        }

        return subtotal;
    }
    private BigDecimal calcularFilaCombustible(
            JTextField campoGalones,
            JTextField campoPrecio,
            JTextField campoTotal) {

        String textoGalones = campoGalones.getText()
                .trim()
                .replace(',', '.');

        String textoPrecio = campoPrecio.getText()
                .trim()
                .replace(',', '.');

        if (textoGalones.isEmpty() || textoPrecio.isEmpty()) {
            campoTotal.setText("");
            campoTotal.setBackground(Color.WHITE);
            return BigDecimal.ZERO;
        }

        try {
            BigDecimal galones = new BigDecimal(textoGalones);
            BigDecimal precio = new BigDecimal(textoPrecio);

            if (galones.signum() < 0 || precio.signum() < 0) {
                marcarErrorCombustible(campoTotal);
                return null;
            }

            BigDecimal totalFila = galones
                    .multiply(precio)
                    .setScale(2, RoundingMode.HALF_UP);

            campoTotal.setBackground(Color.WHITE);
            campoTotal.setText(formatearDinero(totalFila));

            return totalFila;

        } catch (NumberFormatException e) {
            marcarErrorCombustible(campoTotal);
            return null;
        }
    }

    private String formatearDinero(BigDecimal cantidad) {
        return cantidad
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private void marcarErrorCombustible(JTextField campoTotal) {
        campoTotal.setText("REVISAR");
        campoTotal.setBackground(new Color(255, 220, 220));
    }
    private void activarCalculoAutomaticoVentaCombustibles() {

        DocumentListener listenerVentaCombustible = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                calcularVentaCombustibles();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                calcularVentaCombustibles();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                calcularVentaCombustibles();
            }
        };

        JTextField[] camposEditables = {

                txtVentaG90Galones1, txtVentaG90Precio1,
                txtVentaG90Galones2, txtVentaG90Precio2,
                txtVentaG90Galones3, txtVentaG90Precio3,
                txtVentaG90Galones4, txtVentaG90Precio4,
                txtVentaG90Galones5, txtVentaG90Precio5,
                txtVentaG90Galones6, txtVentaG90Precio6,
                txtVentaG90Galones7, txtVentaG90Precio7,
                txtVentaG90Galones8, txtVentaG90Precio8,
                txtVentaG90Galones9, txtVentaG90Precio9,

                txtVentaB5Galones1, txtVentaB5Precio1,
                txtVentaB5Galones2, txtVentaB5Precio2,
                txtVentaB5Galones3, txtVentaB5Precio3,
                txtVentaB5Galones4, txtVentaB5Precio4,
                txtVentaB5Galones5, txtVentaB5Precio5,
                txtVentaB5Galones6, txtVentaB5Precio6,
                txtVentaB5Galones7, txtVentaB5Precio7,
                txtVentaB5Galones8, txtVentaB5Precio8,
                txtVentaB5Galones9, txtVentaB5Precio9
        };

        for (JTextField campo : camposEditables) {
            campo.getDocument().addDocumentListener(
                    listenerVentaCombustible
            );
        }

        calcularVentaCombustibles();
    }

//METODO CALCULAR PAGOS Y DEUDAS DE CLIENTES  ---------------------------------------------------------------------------------------
    public void calcularPagosYDeudasClientes() {

        BigDecimal totalPagosClientes = sumarMontosClientes(
                txtPagoClienteMonto1,
                txtPagoClienteMonto2,
                txtPagoClienteMonto3,
                txtPagoClienteMonto4,
                txtPagoClienteMonto5,
                txtPagoClienteMonto6
        );

        BigDecimal totalClientesDeben = sumarMontosClientes(
                txtClienteDebeMonto1,
                txtClienteDebeMonto2,
                txtClienteDebeMonto3,
                txtClienteDebeMonto4,
                txtClienteDebeMonto5,
                txtClienteDebeMonto6
        );

        if (totalPagosClientes == null) {
            lblTotalPagosClientes.setText("REVISAR");
        } else {
            lblTotalPagosClientes.setText(
                    formatearDinero(totalPagosClientes)
            );
        }

        if (totalClientesDeben == null) {
            lblTotalClientesDeuda.setText("REVISAR");
        } else {
            lblTotalClientesDeuda.setText(
                    formatearDinero(totalClientesDeben)
            );
        }
    }
    private BigDecimal sumarMontosClientes(JTextField... camposMonto) {

        BigDecimal total = BigDecimal.ZERO;
        boolean existeError = false;

        for (JTextField campoMonto : camposMonto) {

            String texto = campoMonto.getText()
                    .trim()
                    .replace(',', '.');

            if (texto.isEmpty()) {
                campoMonto.setBackground(Color.WHITE);
                continue;
            }

            try {
                BigDecimal monto = new BigDecimal(texto);

                if (monto.signum() < 0) {
                    campoMonto.setBackground(
                            new Color(255, 220, 220)
                    );

                    existeError = true;
                    continue;
                }

                campoMonto.setBackground(Color.WHITE);
                total = total.add(monto);

            } catch (NumberFormatException e) {
                campoMonto.setBackground(
                        new Color(255, 220, 220)
                );

                existeError = true;
            }
        }

        if (existeError) {
            return null;
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }
   
    private void activarCalculoAutomaticoPagosYDeudas() {

        DocumentListener listenerPagosYDeudas =
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                calcularPagosYDeudasClientes();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                calcularPagosYDeudasClientes();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                calcularPagosYDeudasClientes();
            }
        };

        JTextField[] camposMonto = {

                txtPagoClienteMonto1,
                txtPagoClienteMonto2,
                txtPagoClienteMonto3,
                txtPagoClienteMonto4,
                txtPagoClienteMonto5,
                txtPagoClienteMonto6,

                txtClienteDebeMonto1,
                txtClienteDebeMonto2,
                txtClienteDebeMonto3,
                txtClienteDebeMonto4,
                txtClienteDebeMonto5,
                txtClienteDebeMonto6
        };

        for (JTextField campoMonto : camposMonto) {
            campoMonto.getDocument().addDocumentListener(
                    listenerPagosYDeudas
            );
        }

        calcularPagosYDeudasClientes();
    }

 //CALCULAR CIERRES-------------------------------------------------------------------------------------------------------------------------------
    /*
     * ================================================================
     * CONFIGURAR AJUSTES Y CIERRE
     * ================================================================
     */
    private void configurarAjustesYCierre() {

        // Estos campos son automáticos.
        bloquearCampoCalculado(txtAjusteTotalSolesSuma);
        bloquearCampoCalculado(txtAjustePagosClientesSuma);
        bloquearCampoCalculado(txtAjusteYapeTransferenciaSuma);
        bloquearCampoCalculado(txtAjusteClientesDebenSuma);
        bloquearCampoCalculado(txtAjusteOtrosPagoLubricantessSuma);
        bloquearCampoCalculado(txtAjusteDiferenciaSuma);

        // Estos dos SÍ los escribe el trabajador.
        txtAjusteEfectivoEntregadoSuma.setEditable(true);
        txtEfectivoEntregadoFinal.setEditable(true);

        activarCalculoAutomaticoAjustesYCierre();

        // Primer cálculo al abrir.
        calcularAjustesYCierre();
    }

    /*
     * ================================================================
     * BLOQUEAR CAMPOS AUTOMÁTICOS
     * ================================================================
     */
    private void bloquearCampoCalculado(JTextField campo) {

        campo.setEditable(false);
        campo.setFocusable(false);
    }

    /*
     * ================================================================
     * ACTIVAR CÁLCULO AUTOMÁTICO
     * ================================================================
     */
    private void activarCalculoAutomaticoAjustesYCierre() {

        DocumentListener listener = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                calcularAjustesYCierre();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                calcularAjustesYCierre();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                calcularAjustesYCierre();
            }
        };

        /*
         * CAMPOS JTextField QUE AFECTAN EL CIERRE
         */
        agregarListenerAjustes(
                listener,

                // Lubricantes calculados
                txtTotalLubricantesSoles,

                // Yape
                txtYapeTransferencia,

                // Efectivo entregado durante el turno
                txtAjusteEfectivoEntregadoSuma,

                // Efectivo entregado al cerrar
                txtEfectivoEntregadoFinal,

                // Kristalina - pagos
                txtKristalinaPago1,
                txtKristalinaPago2,
                txtKristalinaPago3,
                txtKristalinaPago4,

                // Kristalina - deudas
                txtKristalinaDebe1,
                txtKristalinaDebe2,
                txtKristalinaDebe3,
                txtKristalinaDebe4
        );

        /*
         * ESTOS SON JLabel.
         *
         * No tienen DocumentListener.
         * Por eso escuchamos cuando cambia su propiedad "text".
         */

        // Total general de combustibles
        lblTotalGeneralCombustibles.addPropertyChangeListener(
                "text",
                e -> calcularAjustesYCierre()
        );

        // Total de pagos de clientes
        lblTotalPagosClientes.addPropertyChangeListener(
                "text",
                e -> calcularAjustesYCierre()
        );

        // Total de clientes que deben
        lblTotalClientesDeuda.addPropertyChangeListener(
                "text",
                e -> calcularAjustesYCierre()
        );
    }

    /*
     * ================================================================
     * AGREGAR LISTENER A VARIOS JTextField
     * ================================================================
     */
    private void agregarListenerAjustes(
            DocumentListener listener,
            JTextField... campos) {

        for (JTextField campo : campos) {

            campo.getDocument().addDocumentListener(listener);
        }
    }

    /*
     * ================================================================
     * CALCULAR AJUSTES Y CIERRE
     * ================================================================
     */
    private void calcularAjustesYCierre() {

        /*
         * ------------------------------------------------------------
         * 1. OBTENER DATOS DEL RESTO DEL PROGRAMA
         * ------------------------------------------------------------
         */

        // TOTAL GENERAL DE COMBUSTIBLES
        BigDecimal totalCombustibles =
                leerMontoCierre(
                        lblTotalGeneralCombustibles.getText()
                );

        // TOTAL DE LUBRICANTES
        BigDecimal totalLubricantes =
                leerMontoCierre(
                        txtTotalLubricantesSoles.getText()
                );

        // PAGOS DE CLIENTES
        BigDecimal pagosClientes =
                leerMontoCierre(
                        lblTotalPagosClientes.getText()
                );

        // YAPE / TRANSFERENCIA
        BigDecimal yapeTransferencia =
                leerMontoCierre(
                        txtYapeTransferencia.getText()
                );

        // CLIENTES QUE DEBEN
        BigDecimal clientesQueDeben =
                leerMontoCierre(
                        lblTotalClientesDeuda.getText()
                );

        /*
         * ------------------------------------------------------------
         * 2. EFECTIVO ENTREGADO DURANTE EL TURNO
         * ------------------------------------------------------------
         *
         * Este campo lo escribe manualmente el trabajador.
         *
         * Ejemplo:
         * había mucho dinero y te entregó S/ 5,000 antes
         * de terminar su turno.
         */

        BigDecimal efectivoEntregadoDuranteTurno =
                leerMontoCierre(
                        txtAjusteEfectivoEntregadoSuma.getText()
                );

        /*
         * ------------------------------------------------------------
         * 3. KRISTALINA - PAGOS
         * ------------------------------------------------------------
         */

        BigDecimal pagosKristalina =
                sumarCamposCierre(
                        txtKristalinaPago1,
                        txtKristalinaPago2,
                        txtKristalinaPago3,
                        txtKristalinaPago4
                );

        /*
         * ------------------------------------------------------------
         * 4. KRISTALINA - DEUDAS
         * ------------------------------------------------------------
         */

        BigDecimal deudaKristalina =
                sumarCamposCierre(
                        txtKristalinaDebe1,
                        txtKristalinaDebe2,
                        txtKristalinaDebe3,
                        txtKristalinaDebe4
                );

        /*
         * ------------------------------------------------------------
         * 5. COPIAR VALORES A AJUSTES Y CIERRE
         * ------------------------------------------------------------
         */

        // TOTAL SOLES = TOTAL GENERAL DE COMBUSTIBLES
        txtAjusteTotalSolesSuma.setText(
                formatearMontoCierre(totalCombustibles)
        );

        // PAGOS CLIENTES
        txtAjustePagosClientesSuma.setText(
                formatearMontoCierre(pagosClientes)
        );

        // YAPE / TRANSFERENCIA
        txtAjusteYapeTransferenciaSuma.setText(
                formatearMontoCierre(yapeTransferencia)
        );

        // CLIENTES QUE DEBEN
        txtAjusteClientesDebenSuma.setText(
                formatearMontoCierre(clientesQueDeben)
        );

        // LUBRICANTES
        txtAjusteOtrosPagoLubricantessSuma.setText(
                formatearMontoCierre(totalLubricantes)
        );

        /*
         * ------------------------------------------------------------
         * 6. CALCULAR TOTAL EN TURNO
         * ------------------------------------------------------------
         *
         * SE SUMA:
         *
         * + Combustibles
         * + Lubricantes
         * + Pagos de clientes
         * + Pagos de Kristalina
         *
         *
         * SE RESTA:
         *
         * - Yape / transferencia
         * - Efectivo entregado durante el turno
         * - Clientes que deben
         * - Kristalina que debe
         */

        BigDecimal totalEnTurno =
                totalCombustibles
                        .add(totalLubricantes)
                        .add(pagosClientes)
                        .add(pagosKristalina)

                        .subtract(yapeTransferencia)
                        .subtract(efectivoEntregadoDuranteTurno)
                        .subtract(clientesQueDeben)
                        .subtract(deudaKristalina);

        /*
         * MOSTRAR TOTAL EN TURNO
         */
        lblTotalKristalina.setText(
                formatearMontoCierre(totalEnTurno)
        );

        /*
         * ------------------------------------------------------------
         * 7. AJUSTE / DIFERENCIA
         * ------------------------------------------------------------
         *
         * Si todavía NO escribió el efectivo final,
         * no mostramos FALTA ni SOBRA.
         */

        String textoEfectivoFinal =
                txtEfectivoEntregadoFinal.getText().trim();

        if (textoEfectivoFinal.isEmpty()) {

            txtAjusteDiferenciaSuma.setText("");
            txtAjusteDiferenciaSuma.setForeground(Color.BLACK);

            return;
        }

        /*
         * El trabajador ya escribió el efectivo que
         * realmente está entregando al finalizar.
         */

        BigDecimal efectivoEntregadoFinal =
                leerMontoCierre(textoEfectivoFinal);

        /*
         * EJEMPLO:
         *
         * TOTAL EN TURNO = 200
         * EFECTIVO FINAL = 199
         *
         * 200 - 199 = 1
         *
         * FALTA S/ 1.00
         */

        BigDecimal diferencia =
                totalEnTurno.subtract(
                        efectivoEntregadoFinal
                );

        mostrarResultadoDiferencia(diferencia);
    }

    /*
     * ================================================================
     * SUMAR CAMPOS
     * ================================================================
     */
    private BigDecimal sumarCamposCierre(
            JTextField... campos) {

        BigDecimal total = BigDecimal.ZERO;

        for (JTextField campo : campos) {

            total = total.add(
                    leerMontoCierre(
                            campo.getText()
                    )
            );
        }

        return total;
    }

    /*
     * ================================================================
     * LEER UN MONTO
     * ================================================================
     */
    private BigDecimal leerMontoCierre(String texto) {

        if (texto == null) {
            return BigDecimal.ZERO;
        }

        String valor = texto
                .trim()
                .toUpperCase()
                .replace("S/.", "")
                .replace("S/", "")
                .replace(" ", "");

        /*
         * Campo vacío mientras el trabajador escribe.
         */
        if (valor.isEmpty()
                || valor.equals("-")
                || valor.equals(".")
                || valor.equals(",")) {

            return BigDecimal.ZERO;
        }

        /*
         * Permite:
         *
         * 1234.50
         * 1234,50
         * 1,234.50
         * 1.234,50
         */

        if (valor.contains(".")
                && valor.contains(",")) {

            int ultimoPunto =
                    valor.lastIndexOf('.');

            int ultimaComa =
                    valor.lastIndexOf(',');

            if (ultimaComa > ultimoPunto) {

                /*
                 * Ejemplo:
                 * 1.234,50
                 */
                valor = valor.replace(".", "");
                valor = valor.replace(",", ".");

            } else {

                /*
                 * Ejemplo:
                 * 1,234.50
                 */
                valor = valor.replace(",", "");
            }

        } else {

            /*
             * Ejemplo:
             * 1234,50
             */
            valor = valor.replace(",", ".");
        }

        try {

            return new BigDecimal(valor);

        } catch (NumberFormatException e) {

            /*
             * Mientras está escribiendo un número incompleto,
             * simplemente se considera 0 temporalmente.
             */
            return BigDecimal.ZERO;
        }
    }

    /*
     * ================================================================
     * FORMATEAR DINERO
     * ================================================================
     */
    private String formatearMontoCierre(
            BigDecimal monto) {

        if (monto == null) {
            monto = BigDecimal.ZERO;
        }

        return monto
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                )
                .toPlainString();
    }

    /*
     * ================================================================
     * MOSTRAR DIFERENCIA
     * ================================================================
     */
    private void mostrarResultadoDiferencia(
            BigDecimal diferencia) {

        BigDecimal diferenciaRedondeada =
                diferencia.setScale(
                        2,
                        RoundingMode.HALF_UP
                );

        int resultado =
                diferenciaRedondeada.compareTo(
                        BigDecimal.ZERO
                );

        /*
         * FALTA DINERO
         */
        if (resultado > 0) {

            txtAjusteDiferenciaSuma.setText(
                    "FALTA S/ "
                    + formatearMontoCierre(
                            diferenciaRedondeada
                    )
            );

            txtAjusteDiferenciaSuma.setForeground(
                    new Color(192, 0, 0)
            );

            return;
        }

        /*
         * SOBRA DINERO
         */
        if (resultado < 0) {

            txtAjusteDiferenciaSuma.setText(
                    "SOBRA S/ "
                    + formatearMontoCierre(
                            diferenciaRedondeada.abs()
                    )
            );

            txtAjusteDiferenciaSuma.setForeground(
                    new Color(0, 128, 0)
            );

            return;
        }

        /*
         * TODO CUADRA
         */
        txtAjusteDiferenciaSuma.setText("CUADRA");

        txtAjusteDiferenciaSuma.setForeground(
                Color.BLACK
        );
    }

    //GUARDADO TXT----------------------------------------------------------------------------------------------------

    /**
     * Toma una fotografia completa de la plantilla y la agrega al historial.
     * Nunca sobreescribe registros anteriores.
     */
    private void registrarTurnoEnTxt() {

        final boolean esCierreDefinitivo = estadoTurnoActual != null
                && estadoTurnoActual.cierrePendiente;

        // Recalcular todo antes de tomar la fotografia del turno.
        calcularHorometro();
        recalcularLubricantes();
        calcularVentaCombustibles();
        calcularPagosYDeudasClientes();
        calcularAjustesYCierre();

        if (hayErroresDeCalculo()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Hay datos con REVISAR o FALTA DATO.\n"
                    + "Corrigelos antes de registrar el turno.",
                    "No se puede registrar",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!confirmarRegistroTurnoOperativo()) {
            return;
        }

        Path archivo = obtenerArchivoTurnos();

        try {
            Files.createDirectories(archivo.getParent());

            /*
             * Solo para arrancar nuestra prueba:
             * antes del primer registro se crea una base 31/07/2026
             * que contiene UNICAMENTE los horometros iniciales.
             */
            if (!existeBaseHorometros(archivo)) {

                if (!horometrosInicialesCompletos()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Para crear la base del 31/07/2026 primero completa\n"
                            + "los 6 horometros INICIALES.",
                            "Faltan horometros iniciales",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                guardarBaseHorometros31072026(archivo);
            }

            LocalDateTime ahora = LocalDateTime.now();
            String idRegistro = "REG-" + ahora.format(
                    DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")
            );
            StringBuilder registro = new StringBuilder();

            registro.append("========== REGISTRO_TURNO ==========")
                    .append(System.lineSeparator());

            agregarDatoTxt(registro, "VERSION_FORMATO", "1");
            agregarDatoTxt(
                    registro,
                    "ID_REGISTRO",
                    idRegistro
            );
            agregarDatoTxt(registro, "TIPO_REGISTRO", "CAPTURA_COMPLETA");
            agregarDatoTxt(
                    registro,
                    "CIERRE_DEFINITIVO",
                    esCierreDefinitivo ? "SI" : "NO"
            );
            agregarDatoTxt(
                    registro,
                    "ESTADO_BOLETEO",
                    esCierreDefinitivo ? "EN_PROCESO" : "NO_APLICA"
            );

            guardarDatosGeneralesTxt(registro, ahora);
            guardarHorometrosTxt(registro);
            guardarLubricantesTxt(registro);
            guardarPagosYDeudasTxt(registro);
            guardarVentasCombustiblesTxt(registro);
            guardarAjustesYCierreTxt(registro);
            guardarKristalinaTxt(registro);
            guardarObservacionesTxt(registro);

            registro.append("========== FIN_REGISTRO_TURNO ==========")
                    .append(System.lineSeparator())
                    .append(System.lineSeparator());

            Files.write(
                    archivo,
                    registro.toString().getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

            if (esCierreDefinitivo) {
                LocalDate fechaCierre = estadoTurnoActual.fechaOperativa;
                TotalesGalonesCierre totales = sumarGalonesDelCierre(
                        archivo,
                        fechaCierre
                );

                ResultadoBoleteoNova resultado = mostrarProcesoBoleteoNova(
                        fechaCierre,
                        totales
                );

                guardarResultadoBoleteoTxt(
                        archivo,
                        idRegistro,
                        fechaCierre,
                        totales,
                        resultado
                );

                if (!resultado.correcto) {
                    // El turno ya quedó guardado. Se cierra para impedir que el
                    // trabajador pulse REGISTRAR otra vez y duplique el cierre.
                    dispose();
                    return;
                }
            }

            mostrarRegistroExitoso(archivo);

            // Después de aceptar el mensaje final, se cierra la plantilla.
            dispose();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo guardar el turno.\n\n"
                    + e.getMessage(),
                    "Error de guardado",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * El archivo queda dentro de la carpeta datos del proyecto/programa.
     */
    private Path obtenerArchivoTurnos() {

        return Paths.get(
                System.getProperty("user.dir"),
                "datos",
                "turnos.txt"
        ).toAbsolutePath().normalize();
    }

    /**
     * Suma todos los cortes guardados para una misma FECHA_OPERATIVA.
     * Así, el boleteo del cierre usa el total del día completo y no solamente
     * los galones visibles en la última captura de la mañana.
     */
    private TotalesGalonesCierre sumarGalonesDelCierre(
            Path archivo,
            LocalDate fechaOperativa) throws IOException {

        TotalesGalonesCierre totales = new TotalesGalonesCierre();

        if (!Files.exists(archivo)) {
            throw new IOException("No existe el archivo de turnos: " + archivo);
        }

        String fechaBuscada = fechaOperativa.format(FORMATO_FECHA_OPERATIVA);
        boolean dentroRegistro = false;
        String fechaRegistro = "";
        String g90Registro = "";
        String b5Registro = "";

        try (BufferedReader lector = Files.newBufferedReader(
                archivo,
                StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = lector.readLine()) != null) {
                String limpia = linea.trim();

                if ("========== REGISTRO_TURNO ==========".equals(limpia)) {
                    dentroRegistro = true;
                    fechaRegistro = "";
                    g90Registro = "";
                    b5Registro = "";
                    continue;
                }

                if ("========== FIN_REGISTRO_TURNO ==========".equals(limpia)) {
                    if (dentroRegistro && fechaBuscada.equals(fechaRegistro)) {
                        totales.g90 = totales.g90.add(
                                convertirGalonesGuardados(
                                        g90Registro,
                                        "GALONES_TOTAL_G90"
                                )
                        );
                        totales.b5 = totales.b5.add(
                                convertirGalonesGuardados(
                                        b5Registro,
                                        "GALONES_TOTAL_B5"
                                )
                        );
                    }

                    dentroRegistro = false;
                    continue;
                }

                if (!dentroRegistro) {
                    continue;
                }

                int posicionIgual = linea.indexOf('=');
                if (posicionIgual < 0) {
                    continue;
                }

                String clave = linea.substring(0, posicionIgual).trim();
                String contenido = linea.substring(posicionIgual + 1).trim();

                if ("FECHA_OPERATIVA".equals(clave)) {
                    fechaRegistro = contenido;
                } else if ("GALONES_TOTAL_G90".equals(clave)) {
                    g90Registro = contenido;
                } else if ("GALONES_TOTAL_B5".equals(clave)) {
                    b5Registro = contenido;
                }
            }
        }

        totales.g90 = totales.g90.setScale(3, RoundingMode.HALF_UP);
        totales.b5 = totales.b5.setScale(3, RoundingMode.HALF_UP);
        return totales;
    }

    private BigDecimal convertirGalonesGuardados(
            String texto,
            String nombreCampo) throws IOException {

        String limpio = texto == null
                ? ""
                : texto.trim().replace(",", "");

        if (limpio.isEmpty()) {
            return BigDecimal.ZERO;
        }

        try {
            BigDecimal numero = new BigDecimal(limpio);

            if (numero.signum() < 0) {
                throw new IOException(
                        nombreCampo + " contiene un valor negativo: " + texto
                );
            }

            return numero;
        } catch (NumberFormatException e) {
            throw new IOException(
                    "No se pudo leer " + nombreCampo + ": " + texto,
                    e
            );
        }
    }

    private Path obtenerScriptBoleteoNova() throws IOException {

        Path carpetaPrograma = Paths.get(
                System.getProperty("user.dir")
        ).toAbsolutePath().normalize();

        Path[] candidatos = {
                carpetaPrograma.resolve("automatizacion_nova")
                        .resolve("boleteo_nova.py"),
                carpetaPrograma.resolve("boleteo_nova.py"),
                carpetaPrograma.resolve("entrega_boleteo_integrado")
                        .resolve("boleteo_nova.py")
        };

        for (Path candidato : candidatos) {
            if (Files.isRegularFile(candidato)) {
                return candidato;
            }
        }

        throw new IOException(
                "No se encontró automatizacion_nova\\boleteo_nova.py"
        );
    }

    private List<List<String>> construirComandosPython(
            Path script,
            LocalDate fecha,
            TotalesGalonesCierre totales) {

        List<String> argumentos = Arrays.asList(
                script.toString(),
                "--fecha",
                fecha.format(FORMATO_FECHA_NOVA),
                "--g90",
                totales.g90.toPlainString(),
                "--b5",
                totales.b5.toPlainString(),
                "--tolerancia",
                TOLERANCIA_BOLETEO_GALONES.toPlainString()
        );

        List<List<String>> comandos = new ArrayList<List<String>>();
        String configurado = System.getenv("GRIFO_PYTHON");

        if (configurado != null && !configurado.trim().isEmpty()) {
            List<String> comando = new ArrayList<String>();
            comando.add(configurado.trim());
            comando.addAll(argumentos);
            comandos.add(comando);
        }

        if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
            List<String> pyLauncher = new ArrayList<String>();
            pyLauncher.add("py");
            pyLauncher.add("-3");
            pyLauncher.addAll(argumentos);
            comandos.add(pyLauncher);
        }

        List<String> python = new ArrayList<String>();
        python.add("python");
        python.addAll(argumentos);
        comandos.add(python);

        List<String> python3 = new ArrayList<String>();
        python3.add("python3");
        python3.addAll(argumentos);
        comandos.add(python3);

        return comandos;
    }

    private Process iniciarProcesoPython(
            Path script,
            LocalDate fecha,
            TotalesGalonesCierre totales) throws IOException {

        IOException ultimoError = null;

        for (List<String> comando : construirComandosPython(
                script,
                fecha,
                totales)) {

            try {
                ProcessBuilder constructor = new ProcessBuilder(comando);
                constructor.directory(script.getParent().toFile());
                constructor.redirectErrorStream(true);
                constructor.environment().put("PYTHONIOENCODING", "utf-8");
                constructor.environment().put("PYTHONUNBUFFERED", "1");
                return constructor.start();
            } catch (IOException e) {
                ultimoError = e;
            }
        }

        throw new IOException(
                "No se encontró Python 3. Instale Python o configure "
                + "la variable GRIFO_PYTHON.",
                ultimoError
        );
    }

    /**
     * Ejecuta Python fuera del hilo visual y enseña cada línea del proceso.
     * La ventana no puede cerrarse mientras Nova está trabajando.
     */
    private ResultadoBoleteoNova mostrarProcesoBoleteoNova(
            final LocalDate fecha,
            final TotalesGalonesCierre totales) {

        final ResultadoBoleteoNova[] resultadoFinal = {
                new ResultadoBoleteoNova(
                        false,
                        -1,
                        "El proceso no llegó a iniciarse."
                )
        };

        final JDialog dialogo = new JDialog(
                this,
                "Boleteo automático Nova",
                true
        );
        dialogo.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialogo.setSize(920, 660);
        dialogo.setResizable(false);
        dialogo.getContentPane().setLayout(new BorderLayout());

        final JPanel cabecera = new JPanel(new BorderLayout(0, 5));
        cabecera.setBackground(COLOR_NAVY);
        cabecera.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

        final JLabel titulo = new JLabel(
                "PROCESANDO CIERRE Y BOLETAS",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 29));
        titulo.setForeground(Color.WHITE);

        final JLabel subtitulo = new JLabel(
                "No cierre esta ventana. El proceso es automático.",
                SwingConstants.CENTER
        );
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitulo.setForeground(Color.WHITE);

        cabecera.add(titulo, BorderLayout.CENTER);
        cabecera.add(subtitulo, BorderLayout.SOUTH);
        dialogo.getContentPane().add(cabecera, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setBackground(new Color(247, 250, 252));
        centro.setBorder(BorderFactory.createEmptyBorder(16, 22, 12, 22));

        JLabel resumenCierre = new JLabel(
                "FECHA: " + fecha.format(FORMATO_FECHA_OPERATIVA)
                + "     G90: " + totales.g90.toPlainString()
                + "     B5: " + totales.b5.toPlainString(),
                SwingConstants.CENTER
        );
        resumenCierre.setOpaque(true);
        resumenCierre.setBackground(COLOR_PALE_GREEN);
        resumenCierre.setFont(new Font("Arial", Font.BOLD, 20));
        resumenCierre.setBorder(
                BorderFactory.createCompoundBorder(
                        CELL_BORDER,
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)
                )
        );

        final JTextArea salida = new JTextArea();
        salida.setEditable(false);
        salida.setFont(new Font("Monospaced", Font.BOLD, 17));
        salida.setForeground(new Color(35, 48, 61));
        salida.setBackground(Color.WHITE);
        salida.setLineWrap(false);
        salida.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        salida.append("Preparando la automatización de Nova...\n");

        JScrollPane desplazamiento = new JScrollPane(salida);
        desplazamiento.setBorder(
                BorderFactory.createLineBorder(new Color(150, 165, 180), 1)
        );

        centro.add(resumenCierre, BorderLayout.NORTH);
        centro.add(desplazamiento, BorderLayout.CENTER);
        dialogo.getContentPane().add(centro, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        pie.setBackground(Color.WHITE);
        pie.setBorder(
                BorderFactory.createMatteBorder(
                        1,
                        0,
                        0,
                        0,
                        new Color(200, 210, 220)
                )
        );

        final JButton botonCerrar = crearBotonConfirmacion(
                "PROCESANDO...",
                new Color(170, 178, 186),
                Color.WHITE
        );
        botonCerrar.setPreferredSize(new Dimension(390, 65));
        botonCerrar.setEnabled(false);
        botonCerrar.addActionListener(e -> dialogo.dispose());
        pie.add(botonCerrar);
        dialogo.getContentPane().add(pie, BorderLayout.SOUTH);

        SwingWorker<ResultadoBoleteoNova, String> trabajador =
                new SwingWorker<ResultadoBoleteoNova, String>() {

            @Override
            protected ResultadoBoleteoNova doInBackground() {
                StringBuilder textoCompleto = new StringBuilder();
                String resultadoEstructurado = "";

                try {
                    Path script = obtenerScriptBoleteoNova();
                    publish("Script: " + script.toAbsolutePath());
                    publish("Buscando galones y validando dos veces...");

                    Process proceso = iniciarProcesoPython(
                            script,
                            fecha,
                            totales
                    );

                    try (BufferedReader lector = new BufferedReader(
                            new InputStreamReader(
                                    proceso.getInputStream(),
                                    StandardCharsets.UTF_8
                            ))) {

                        String linea;
                        while ((linea = lector.readLine()) != null) {
                            textoCompleto.append(linea)
                                    .append(System.lineSeparator());
                            publish(linea);

                            if (linea.startsWith("RESULTADO_FINAL|")) {
                                resultadoEstructurado = linea;
                            }
                        }
                    }

                    int codigo = proceso.waitFor();
                    boolean correcto = codigo == 0
                            && resultadoEstructurado.startsWith(
                                    "RESULTADO_FINAL|OK|"
                            );

                    String resumen = resultadoEstructurado.isEmpty()
                            ? textoCompleto.toString().trim()
                            : resultadoEstructurado;

                    return new ResultadoBoleteoNova(
                            correcto,
                            codigo,
                            resumen
                    );

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return new ResultadoBoleteoNova(
                            false,
                            -2,
                            "El proceso fue interrumpido."
                    );
                } catch (Exception e) {
                    return new ResultadoBoleteoNova(
                            false,
                            -1,
                            e.getMessage()
                    );
                }
            }

            @Override
            protected void process(List<String> lineas) {
                for (String linea : lineas) {
                    salida.append(linea + System.lineSeparator());
                }
                salida.setCaretPosition(salida.getDocument().getLength());
            }

            @Override
            protected void done() {
                try {
                    resultadoFinal[0] = get();
                } catch (Exception e) {
                    resultadoFinal[0] = new ResultadoBoleteoNova(
                            false,
                            -1,
                            e.getMessage()
                    );
                }

                boolean correcto = resultadoFinal[0].correcto;
                cabecera.setBackground(
                        correcto
                                ? new Color(46, 125, 50)
                                : new Color(183, 62, 62)
                );
                titulo.setText(
                        correcto
                                ? "BOLETEADO CORRECTAMENTE"
                                : "BOLETEO NO CONFIRMADO"
                );
                subtitulo.setText(
                        correcto
                                ? "La comparación final de galones fue aprobada."
                                : "Revise el detalle mostrado antes de continuar."
                );
                botonCerrar.setText(
                        correcto
                                ? "ACEPTAR Y CONTINUAR"
                                : "ACEPTAR Y CERRAR"
                );
                botonCerrar.setBackground(
                        correcto
                                ? new Color(46, 125, 50)
                                : new Color(183, 62, 62)
                );
                botonCerrar.setEnabled(true);
                dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
                dialogo.getRootPane().setDefaultButton(botonCerrar);
            }
        };

        trabajador.execute();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
        return resultadoFinal[0];
    }

    private void guardarResultadoBoleteoTxt(
            Path archivo,
            String idRegistro,
            LocalDate fecha,
            TotalesGalonesCierre totales,
            ResultadoBoleteoNova resultado) throws IOException {

        StringBuilder bloque = new StringBuilder();
        bloque.append("========== RESULTADO_BOLETEO ==========")
                .append(System.lineSeparator());
        agregarDatoTxt(bloque, "ID_REGISTRO_ORIGEN", idRegistro);
        agregarDatoTxt(
                bloque,
                "FECHA_HORA_RESULTADO",
                LocalDateTime.now().format(FORMATO_FECHA_HORA_TXT)
        );
        agregarDatoTxt(
                bloque,
                "FECHA_OPERATIVA",
                fecha.format(FORMATO_FECHA_OPERATIVA)
        );
        agregarDatoTxt(
                bloque,
                "GALONES_CIERRE_G90",
                totales.g90.toPlainString()
        );
        agregarDatoTxt(
                bloque,
                "GALONES_CIERRE_B5",
                totales.b5.toPlainString()
        );
        agregarDatoTxt(
                bloque,
                "TOLERANCIA_GALONES",
                TOLERANCIA_BOLETEO_GALONES.toPlainString()
        );
        agregarDatoTxt(
                bloque,
                "ESTADO",
                resultado.correcto
                        ? "BOLETEADO_CORRECTAMENTE"
                        : "ERROR_BOLETEO"
        );
        agregarDatoTxt(
                bloque,
                "CODIGO_SALIDA_PYTHON",
                String.valueOf(resultado.codigoSalida)
        );
        agregarDatoTxt(bloque, "DETALLE", resultado.resumen);
        bloque.append("========== FIN_RESULTADO_BOLETEO ==========")
                .append(System.lineSeparator())
                .append(System.lineSeparator());

        Files.write(
                archivo,
                bloque.toString().getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    /**
     * Al abrir una nueva plantilla busca el ultimo registro guardado.
     * Los horometros FINALES del registro anterior se convierten en los
     * horometros INICIALES del nuevo registro.
     *
     * Esta regla es igual para:
     * - cambio de turno,
     * - corte por cambio de precio,
     * - cambio de fecha,
     * - cualquier otro registro intermedio.
     */
    private void cargarUltimosHorometrosComoInicio() {

        Path archivo = obtenerArchivoTurnos();

        if (!Files.exists(archivo)) {
            return;
        }

        String[] ultimosInicios = new String[6];
        String[] ultimosFinales = new String[6];

        try (BufferedReader lector = Files.newBufferedReader(
                archivo,
                StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = lector.readLine()) != null) {

                int separador = linea.indexOf('=');

                if (separador < 0) {
                    continue;
                }

                String clave = linea.substring(0, separador).trim();
                String contenido = linea.substring(separador + 1).trim();

                switch (clave) {

                    case "BLOQUE1_G90_INICIO":
                        ultimosInicios[0] = contenido;
                        break;
                    case "BLOQUE2_PETROLEO_S1_L1_INICIO":
                        ultimosInicios[1] = contenido;
                        break;
                    case "BLOQUE3_PETROLEO_S1_L2_INICIO":
                        ultimosInicios[2] = contenido;
                        break;
                    case "BLOQUE4_G90_INICIO":
                        ultimosInicios[3] = contenido;
                        break;
                    case "BLOQUE5_G90_S2_L1_INICIO":
                        ultimosInicios[4] = contenido;
                        break;
                    case "BLOQUE6_PETROLEO_S2_L2_INICIO":
                        ultimosInicios[5] = contenido;
                        break;

                    case "BLOQUE1_G90_FINAL":
                        ultimosFinales[0] = contenido;
                        break;
                    case "BLOQUE2_PETROLEO_S1_L1_FINAL":
                        ultimosFinales[1] = contenido;
                        break;
                    case "BLOQUE3_PETROLEO_S1_L2_FINAL":
                        ultimosFinales[2] = contenido;
                        break;
                    case "BLOQUE4_G90_FINAL":
                        ultimosFinales[3] = contenido;
                        break;
                    case "BLOQUE5_G90_S2_L1_FINAL":
                        ultimosFinales[4] = contenido;
                        break;
                    case "BLOQUE6_PETROLEO_S2_L2_FINAL":
                        ultimosFinales[5] = contenido;
                        break;

                    default:
                        break;
                }
            }

            String[] horometrosParaCargar;

            if (todosLosHorometrosTienenValor(ultimosFinales)) {

                // Caso normal: FINAL anterior -> INICIO nuevo.
                horometrosParaCargar = ultimosFinales;

            } else if (todosLosHorometrosTienenValor(ultimosInicios)) {

                // Respaldo para nuestra BASE inicial 31/07/2026.
                horometrosParaCargar = ultimosInicios;

            } else {
                return;
            }

            aplicarHorometrosIniciales(horometrosParaCargar);
            limpiarResultadosHorometrosNuevaCaptura();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron recuperar los ultimos horometros.\n\n"
                    + e.getMessage(),
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private boolean todosLosHorometrosTienenValor(String[] horometros) {

        for (String horometro : horometros) {
            if (horometro == null || horometro.trim().isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private void aplicarHorometrosIniciales(String[] horometros) {

        txtG90InicioBloque1.setText(horometros[0]);
        txtPetroleoInicioBloque2.setText(horometros[1]);
        txtPetroleoInicioBloque3.setText(horometros[2]);
        txtG90InicioBloque4.setText(horometros[3]);
        txtG90InicioBloque5.setText(horometros[4]);
        txtPetroleoIncioBloque6.setText(horometros[5]);

        /*
         * Si el INICIO viene del historial ya no lo escribe el trabajador.
         * El personal solamente debe ingresar los nuevos horometros FINAL.
         */
        JTextField[] camposIniciales = {
                txtG90InicioBloque1,
                txtPetroleoInicioBloque2,
                txtPetroleoInicioBloque3,
                txtG90InicioBloque4,
                txtG90InicioBloque5,
                txtPetroleoIncioBloque6
        };

        for (JTextField campoInicial : camposIniciales) {
            campoInicial.setEditable(false);
            campoInicial.setFocusable(false);
        }
    }

    /**
     * Cuando solo tenemos el inicio precargado, todavia no hay una venta que
     * calcular. Por eso dejamos los resultados vacios hasta que el trabajador
     * escriba los nuevos horometros finales.
     */
    private void limpiarResultadosHorometrosNuevaCaptura() {

        JTextField[] resultados = {
                txtG90Totalbloque1,
                txtPetroleoTotalBloque2,
                txtPetroleoTotalBloque3,
                txtG90Totalbloque4,
                txtG90TotalBloque5,
                txtPetroleoTotalBloque6
        };

        for (JTextField resultado : resultados) {
            resultado.setText("");
            resultado.setBackground(Color.WHITE);
        }

        lblGalonesTotalG90.setText("");
        lblGalonesTotalB5.setText("");
    }

    /**
     * Recupera del ultimo registro guardado el QUEDAN de cada lubricante.
     * Ese QUEDAN pasa a ser el STOCK INICIAL de la nueva captura.
     */
    private void cargarUltimoStockLubricantes() {

        Path archivo = obtenerArchivoTurnos();

        if (!Files.exists(archivo)) {
            return;
        }

        String ultimoStihl = null;
        String ultimoMobil = null;
        String ultimoHusqvarna = null;
        String ultimoShell = null;

        try (BufferedReader lector = Files.newBufferedReader(
                archivo,
                StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = lector.readLine()) != null) {

                int separador = linea.indexOf('=');

                if (separador < 0) {
                    continue;
                }

                String clave = linea.substring(0, separador).trim();
                String contenido = linea.substring(separador + 1).trim();

                switch (clave) {

                    case "STIHL_QUEDAN":
                        ultimoStihl = contenido;
                        break;

                    case "MOBIL_QUEDAN":
                        ultimoMobil = contenido;
                        break;

                    case "HUSQVARNA_QUEDAN":
                        ultimoHusqvarna = contenido;
                        break;

                    case "SHELL_QUEDAN":
                        ultimoShell = contenido;
                        break;

                    default:
                        break;
                }
            }

            stockInicialStihl = convertirStockGuardado(ultimoStihl);
            stockInicialMobil = convertirStockGuardado(ultimoMobil);
            stockInicialHusqvarna = convertirStockGuardado(ultimoHusqvarna);
            stockInicialShell = convertirStockGuardado(ultimoShell);

            aplicarStockInicialLubricante(
                    txtLubricanteStihlQuedan,
                    stockInicialStihl
            );

            aplicarStockInicialLubricante(
                    txtLubricanteMobilQuedan,
                    stockInicialMobil
            );

            aplicarStockInicialLubricante(
                    txtLubricanteHusqvarnaQuedan,
                    stockInicialHusqvarna
            );

            aplicarStockInicialLubricante(
                    txtLubricanteShellQuedan,
                    stockInicialShell
            );

            calcularStockLubricantes();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo recuperar el stock de lubricantes.\n\n"
                    + e.getMessage(),
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private BigDecimal convertirStockGuardado(String texto) {

        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }

        try {
            BigDecimal stock = new BigDecimal(
                    texto.trim().replace(',', '.')
            );

            if (stock.signum() < 0) {
                return null;
            }

            return stock;

        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void aplicarStockInicialLubricante(
            JTextField campoQuedan,
            BigDecimal stockInicial) {

        if (stockInicial == null) {
            // Sin historial: el primer stock se ingresa manualmente.
            campoQuedan.setEditable(true);
            campoQuedan.setFocusable(true);
            return;
        }

        campoQuedan.setText(formatearNumero(stockInicial));
        campoQuedan.setBackground(Color.WHITE);

        // Desde el segundo registro QUEDAN ya es un resultado automatico.
        campoQuedan.setEditable(false);
        campoQuedan.setFocusable(false);
    }

    /**
     * Comprueba si ya se escribio nuestra base de prueba del 31/07/2026.
     */
    private boolean existeBaseHorometros(Path archivo)
            throws IOException {

        if (!Files.exists(archivo)) {
            return false;
        }

        try (BufferedReader lector = Files.newBufferedReader(
                archivo,
                StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = lector.readLine()) != null) {
                if (MARCADOR_BASE_HOROMETROS.equals(linea.trim())) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Crea una unica base inicial del 31/07/2026.
     * No guarda finales ni galones; solo las seis lecturas INICIO.
     */
    private void guardarBaseHorometros31072026(Path archivo)
            throws IOException {

        StringBuilder base = new StringBuilder();

        base.append("========== BASE_HOROMETROS ==========")
                .append(System.lineSeparator());

        agregarDatoTxt(base, "ID_BASE", "HOROMETROS-31072026");
        agregarDatoTxt(base, "TIPO_REGISTRO", "BASE_HOROMETROS");
        agregarDatoTxt(base, "FECHA_OPERATIVA", FECHA_BASE_HOROMETROS);

        agregarDatoTxt(
                base,
                "BLOQUE1_G90_INICIO",
                valor(txtG90InicioBloque1)
        );
        agregarDatoTxt(
                base,
                "BLOQUE2_PETROLEO_S1_L1_INICIO",
                valor(txtPetroleoInicioBloque2)
        );
        agregarDatoTxt(
                base,
                "BLOQUE3_PETROLEO_S1_L2_INICIO",
                valor(txtPetroleoInicioBloque3)
        );
        agregarDatoTxt(
                base,
                "BLOQUE4_G90_INICIO",
                valor(txtG90InicioBloque4)
        );
        agregarDatoTxt(
                base,
                "BLOQUE5_G90_S2_L1_INICIO",
                valor(txtG90InicioBloque5)
        );
        agregarDatoTxt(
                base,
                "BLOQUE6_PETROLEO_S2_L2_INICIO",
                valor(txtPetroleoIncioBloque6)
        );

        base.append("========== FIN_BASE_HOROMETROS ==========")
                .append(System.lineSeparator())
                .append(System.lineSeparator());

        Files.write(
                archivo,
                base.toString().getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    private boolean horometrosInicialesCompletos() {

        JTextField[] campos = {
                txtG90InicioBloque1,
                txtPetroleoInicioBloque2,
                txtPetroleoInicioBloque3,
                txtG90InicioBloque4,
                txtG90InicioBloque5,
                txtPetroleoIncioBloque6
        };

        for (JTextField campo : campos) {
            if (valor(campo).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private boolean hayErroresDeCalculo() {

        String[] resultados = {
                valor(txtG90Totalbloque1),
                valor(txtPetroleoTotalBloque2),
                valor(txtPetroleoTotalBloque3),
                valor(txtG90Totalbloque4),
                valor(txtG90TotalBloque5),
                valor(txtPetroleoTotalBloque6),
                valor(lblGalonesTotalG90),
                valor(lblGalonesTotalB5),
                valor(txtTotalLubricantesSoles),
                valor(txtLubricanteStihlQuedan),
                valor(txtLubricanteMobilQuedan),
                valor(txtLubricanteHusqvarnaQuedan),
                valor(txtLubricanteShellQuedan),
                valor(lblTotalPagosClientes),
                valor(lblTotalClientesDeuda),
                valor(lblSolesG90),
                valor(lblSolesB5),
                valor(lblTotalGeneralCombustibles)
        };

        for (String resultado : resultados) {
            String texto = resultado.toUpperCase();

            if (texto.contains("REVISAR")
                    || texto.contains("FALTA DATO")) {
                return true;
            }
        }

        return false;
    }

    private void guardarDatosGeneralesTxt(
            StringBuilder registro,
            LocalDateTime ahora) {

        agregarSeccionTxt(registro, "DATOS_GENERALES");

        agregarDatoTxt(
                registro,
                "FECHA_HORA_REAL",
                ahora.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                )
        );

        /*
         * Por ahora esta fecha es la que muestra la plantilla.
         * Cuando construyamos el motor de turnos, aqui se escribira la
         * FECHA OPERATIVA calculada (que puede ser la del dia anterior).
         */
        agregarDatoTxt(registro, "FECHA_OPERATIVA", valor(txtFecha));
        agregarDatoTxt(registro, "NOMBRE", valorSeleccionado(cmbNombre));
        agregarDatoTxt(registro, "PRECIO_G90_GENERAL", valor(txtPrecioG90));
        agregarDatoTxt(registro, "PRECIO_B5_GENERAL", valor(txtPrecioB5));
        agregarDatoTxt(registro, "TURNO", valor(txtTurno));
    }

    private void guardarHorometrosTxt(StringBuilder registro) {

        agregarSeccionTxt(registro, "HOROMETROS");

        guardarHorometroTxt(
                registro,
                "BLOQUE1_G90",
                txtG90InicioBloque1,
                txtG90FinBloque1,
                txtG90Totalbloque1
        );

        guardarHorometroTxt(
                registro,
                "BLOQUE2_PETROLEO_S1_L1",
                txtPetroleoInicioBloque2,
                txtPetroleoFinBloque2,
                txtPetroleoTotalBloque2
        );

        guardarHorometroTxt(
                registro,
                "BLOQUE3_PETROLEO_S1_L2",
                txtPetroleoInicioBloque3,
                txtPetroleoFinBloque3,
                txtPetroleoTotalBloque3
        );

        guardarHorometroTxt(
                registro,
                "BLOQUE4_G90",
                txtG90InicioBloque4,
                txtG90FinBloque4,
                txtG90Totalbloque4
        );

        guardarHorometroTxt(
                registro,
                "BLOQUE5_G90_S2_L1",
                txtG90InicioBloque5,
                txtG90FinBloque5,
                txtG90TotalBloque5
        );

        guardarHorometroTxt(
                registro,
                "BLOQUE6_PETROLEO_S2_L2",
                txtPetroleoIncioBloque6,
                txtPetroleoFinBloque6,
                txtPetroleoTotalBloque6
        );

        agregarDatoTxt(
                registro,
                "GALONES_TOTAL_G90",
                valor(lblGalonesTotalG90)
        );
        agregarDatoTxt(
                registro,
                "GALONES_TOTAL_B5",
                valor(lblGalonesTotalB5)
        );
    }

    private void guardarHorometroTxt(
            StringBuilder registro,
            String nombre,
            JTextField inicio,
            JTextField fin,
            JTextField galones) {

        agregarDatoTxt(registro, nombre + "_INICIO", valor(inicio));
        agregarDatoTxt(registro, nombre + "_FINAL", valor(fin));
        agregarDatoTxt(registro, nombre + "_GALONES", valor(galones));
    }

    private void guardarLubricantesTxt(StringBuilder registro) {

        agregarSeccionTxt(registro, "LUBRICANTES");

        guardarLubricanteTxt(
                registro,
                "STIHL",
                PRECIO_STIHL,
                stockInicialStihl,
                txtLubricanteStihlVendido,
                txtLubricanteStihlQuedan,
                textLubricanteIngresoStihl
        );

        guardarLubricanteTxt(
                registro,
                "MOBIL",
                PRECIO_MOBIL,
                stockInicialMobil,
                txtLubricanteMobilVendido,
                txtLubricanteMobilQuedan,
                textLubricanteIngresoMobil
        );

        guardarLubricanteTxt(
                registro,
                "HUSQVARNA",
                PRECIO_HUSQVARNA,
                stockInicialHusqvarna,
                txtLubricanteHusqvarnaVendido,
                txtLubricanteHusqvarnaQuedan,
                textLubricanteIngresoHusqvarna
        );

        guardarLubricanteTxt(
                registro,
                "SHELL",
                PRECIO_SHELL,
                stockInicialShell,
                txtLubricanteShellVendido,
                txtLubricanteShellQuedan,
                textLubricanteIngresoShell
        );

        agregarDatoTxt(
                registro,
                "TOTAL_LUBRICANTES_SOLES",
                valor(txtTotalLubricantesSoles)
        );
    }

    private void guardarLubricanteTxt(
            StringBuilder registro,
            String producto,
            BigDecimal precio,
            BigDecimal stockInicial,
            JTextField vendido,
            JTextField quedan,
            JTextField ingresos) {

        agregarDatoTxt(
                registro,
                producto + "_PRECIO_UNITARIO",
                formatearDinero(precio)
        );
        agregarDatoTxt(
                registro,
                producto + "_STOCK_INICIAL",
                stockInicial == null ? "" : formatearNumero(stockInicial)
        );
        agregarDatoTxt(registro, producto + "_VENDIDO", valor(vendido));
        agregarDatoTxt(registro, producto + "_QUEDAN", valor(quedan));
        agregarDatoTxt(registro, producto + "_INGRESOS", valor(ingresos));
    }

    private void guardarPagosYDeudasTxt(StringBuilder registro) {

        agregarSeccionTxt(registro, "PAGOS_Y_DEUDAS");

        agregarDatoTxt(
                registro,
                "YAPE_TRANSFERENCIA",
                valor(txtYapeTransferencia)
        );
        agregarDatoTxt(
                registro,
                "EFECTIVO_ENTREGADO_CABECERA",
                valor(txtEfectivoEntregado)
        );

        JTextField[] nombresPagos = {
                txtPagoClienteNombre1,
                txtPagoClienteNombre2,
                txtPagoClienteNombre3,
                txtPagoClienteNombre4,
                txtPagoClienteNombre5,
                txtPagoClienteNombre6
        };

        JTextField[] montosPagos = {
                txtPagoClienteMonto1,
                txtPagoClienteMonto2,
                txtPagoClienteMonto3,
                txtPagoClienteMonto4,
                txtPagoClienteMonto5,
                txtPagoClienteMonto6
        };

        for (int i = 0; i < nombresPagos.length; i++) {
            int fila = i + 1;
            agregarDatoTxt(
                    registro,
                    "PAGO_CLIENTE_" + fila + "_NOMBRE",
                    valor(nombresPagos[i])
            );
            agregarDatoTxt(
                    registro,
                    "PAGO_CLIENTE_" + fila + "_MONTO",
                    valor(montosPagos[i])
            );
        }

        agregarDatoTxt(
                registro,
                "PAGOS_CLIENTES_TOTAL",
                valor(lblTotalPagosClientes)
        );

        JTextField[] nombresDeudas = {
                txtClienteDebeNombre1,
                txtClienteDebeNombre2,
                txtClienteDebeNombre3,
                txtClienteDebeNombre4,
                txtClienteDebeNombre5,
                txtClienteDebeNombre6
        };

        JTextField[] montosDeudas = {
                txtClienteDebeMonto1,
                txtClienteDebeMonto2,
                txtClienteDebeMonto3,
                txtClienteDebeMonto4,
                txtClienteDebeMonto5,
                txtClienteDebeMonto6
        };

        for (int i = 0; i < nombresDeudas.length; i++) {
            int fila = i + 1;
            agregarDatoTxt(
                    registro,
                    "CLIENTE_DEBE_" + fila + "_NOMBRE",
                    valor(nombresDeudas[i])
            );
            agregarDatoTxt(
                    registro,
                    "CLIENTE_DEBE_" + fila + "_MONTO",
                    valor(montosDeudas[i])
            );
        }

        agregarDatoTxt(
                registro,
                "CLIENTES_DEBEN_TOTAL",
                valor(lblTotalClientesDeuda)
        );
    }

    private void guardarVentasCombustiblesTxt(StringBuilder registro) {

        agregarSeccionTxt(registro, "VENTAS_COMBUSTIBLE_G90");

        JTextField[] galonesG90 = {
                txtVentaG90Galones1,
                txtVentaG90Galones2,
                txtVentaG90Galones3,
                txtVentaG90Galones4,
                txtVentaG90Galones5,
                txtVentaG90Galones6,
                txtVentaG90Galones7,
                txtVentaG90Galones8,
                txtVentaG90Galones9
        };

        JTextField[] preciosG90 = {
                txtVentaG90Precio1,
                txtVentaG90Precio2,
                txtVentaG90Precio3,
                txtVentaG90Precio4,
                txtVentaG90Precio5,
                txtVentaG90Precio6,
                txtVentaG90Precio7,
                txtVentaG90Precio8,
                txtVentaG90Precio9
        };

        JTextField[] totalesG90 = {
                txtVentaG90Total1,
                txtVentaG90Total2,
                txtVentaG90Total3,
                txtVentaG90Total4,
                txtVentaG90Total5,
                txtVentaG90Total6,
                txtVentaG90Total7,
                txtVentaG90Total8,
                txtVentaG90Total9
        };

        guardarFilasVentaTxt(
                registro,
                "G90",
                galonesG90,
                preciosG90,
                totalesG90
        );

        agregarDatoTxt(registro, "TOTAL_SOLES_G90", valor(lblSolesG90));

        agregarSeccionTxt(registro, "VENTAS_COMBUSTIBLE_B5");

        JTextField[] galonesB5 = {
                txtVentaB5Galones1,
                txtVentaB5Galones2,
                txtVentaB5Galones3,
                txtVentaB5Galones4,
                txtVentaB5Galones5,
                txtVentaB5Galones6,
                txtVentaB5Galones7,
                txtVentaB5Galones8,
                txtVentaB5Galones9
        };

        JTextField[] preciosB5 = {
                txtVentaB5Precio1,
                txtVentaB5Precio2,
                txtVentaB5Precio3,
                txtVentaB5Precio4,
                txtVentaB5Precio5,
                txtVentaB5Precio6,
                txtVentaB5Precio7,
                txtVentaB5Precio8,
                txtVentaB5Precio9
        };

        JTextField[] totalesB5 = {
                txtVentaB5Total1,
                txtVentaB5Total2,
                txtVentaB5Total3,
                txtVentaB5Total4,
                txtVentaB5Total5,
                txtVentaB5Total6,
                txtVentaB5Total7,
                txtVentaB5Total8,
                txtVentaB5Total9
        };

        guardarFilasVentaTxt(
                registro,
                "B5",
                galonesB5,
                preciosB5,
                totalesB5
        );

        agregarDatoTxt(registro, "TOTAL_SOLES_B5", valor(lblSolesB5));
        agregarDatoTxt(
                registro,
                "TOTAL_GENERAL_COMBUSTIBLES",
                valor(lblTotalGeneralCombustibles)
        );
    }

    private void guardarFilasVentaTxt(
            StringBuilder registro,
            String combustible,
            JTextField[] galones,
            JTextField[] precios,
            JTextField[] totales) {

        for (int i = 0; i < galones.length; i++) {
            int fila = i + 1;
            String prefijo = combustible + "_FILA_" + fila;

            agregarDatoTxt(
                    registro,
                    prefijo + "_GALONES",
                    valor(galones[i])
            );
            agregarDatoTxt(
                    registro,
                    prefijo + "_PRECIO",
                    valor(precios[i])
            );
            agregarDatoTxt(
                    registro,
                    prefijo + "_TOTAL",
                    valor(totales[i])
            );
        }
    }

    private void guardarAjustesYCierreTxt(StringBuilder registro) {

        agregarSeccionTxt(registro, "AJUSTES_Y_CIERRE");

        agregarDatoTxt(
                registro,
                "TOTAL_SOLES_COMBUSTIBLES",
                valor(txtAjusteTotalSolesSuma)
        );
        agregarDatoTxt(
                registro,
                "PAGOS_CLIENTES",
                valor(txtAjustePagosClientesSuma)
        );
        agregarDatoTxt(
                registro,
                "YAPE_TRANSFERENCIA",
                valor(txtAjusteYapeTransferenciaSuma)
        );
        agregarDatoTxt(
                registro,
                "EFECTIVO_ENTREGADO_DURANTE_TURNO",
                valor(txtAjusteEfectivoEntregadoSuma)
        );
        agregarDatoTxt(
                registro,
                "CLIENTES_QUE_DEBEN",
                valor(txtAjusteClientesDebenSuma)
        );
        agregarDatoTxt(
                registro,
                "LUBRICANTES",
                valor(txtAjusteOtrosPagoLubricantessSuma)
        );
        agregarDatoTxt(
                registro,
                "AJUSTE_DIFERENCIA",
                valor(txtAjusteDiferenciaSuma)
        );
        agregarDatoTxt(
                registro,
                "TOTAL_EN_TURNO",
                valor(lblTotalKristalina)
        );
    }

    private void guardarKristalinaTxt(StringBuilder registro) {

        agregarSeccionTxt(registro, "KRISTALINA");

        JTextField[] detalles = {
                txtKristalinaDetalle1,
                txtKristalinaDetalle2,
                txtKristalinaDetalle3,
                txtKristalinaDetalle4
        };

        JTextField[] pagos = {
                txtKristalinaPago1,
                txtKristalinaPago2,
                txtKristalinaPago3,
                txtKristalinaPago4
        };

        JTextField[] deudas = {
                txtKristalinaDebe1,
                txtKristalinaDebe2,
                txtKristalinaDebe3,
                txtKristalinaDebe4
        };

        for (int i = 0; i < detalles.length; i++) {
            int fila = i + 1;

            agregarDatoTxt(
                    registro,
                    "KRISTALINA_" + fila + "_DETALLE",
                    valor(detalles[i])
            );
            agregarDatoTxt(
                    registro,
                    "KRISTALINA_" + fila + "_PAGO",
                    valor(pagos[i])
            );
            agregarDatoTxt(
                    registro,
                    "KRISTALINA_" + fila + "_DEBE",
                    valor(deudas[i])
            );
        }

        agregarDatoTxt(
                registro,
                "EFECTIVO_ENTREGADO_FINAL",
                valor(txtEfectivoEntregadoFinal)
        );
    }

    private void guardarObservacionesTxt(StringBuilder registro) {

        agregarSeccionTxt(registro, "OBSERVACIONES");
        agregarDatoTxt(registro, "TEXTO", valor(txtObservaciones));
    }

    private void agregarSeccionTxt(
            StringBuilder registro,
            String nombre) {

        registro.append(System.lineSeparator())
                .append('[')
                .append(nombre)
                .append(']')
                .append(System.lineSeparator());
    }

    private void agregarDatoTxt(
            StringBuilder registro,
            String clave,
            String contenido) {

        registro.append(clave)
                .append('=')
                .append(limpiarValorTxt(contenido))
                .append(System.lineSeparator());
    }

    /**
     * Evita que un salto de linea escrito en observaciones rompa
     * la estructura de un registro.
     */
    private String limpiarValorTxt(String texto) {

        if (texto == null) {
            return "";
        }

        return texto
                .replace("\\", "\\\\")
                .replace("\r", "")
                .replace("\n", "\\n")
                .trim();
    }

    private String valor(JTextField campo) {
        return campo == null || campo.getText() == null
                ? ""
                : campo.getText().trim();
    }

    private String valor(JLabel campo) {
        return campo == null || campo.getText() == null
                ? ""
                : campo.getText().trim();
    }

    private String valor(JTextArea campo) {
        return campo == null || campo.getText() == null
                ? ""
                : campo.getText().trim();
    }

    private String valorSeleccionado(JComboBox<String> combo) {

        if (combo == null || combo.getSelectedItem() == null) {
            return "";
        }

        return combo.getSelectedItem().toString().trim();
    }

    // ESTADO OPERATIVO DE FECHA Y TURNO ------------------------------------------------------

    /**
     * Calcula lo que realmente se va a registrar usando la hora del equipo
     * y el ultimo registro valido de datos/turnos.txt.
     */
    private void cargarEstadoTurnoOperativo() {

        estadoTurnoActual = calcularEstadoTurnoOperativo();

        txtFecha.setText(
                estadoTurnoActual.fechaOperativa.format(
                        FORMATO_FECHA_OPERATIVA
                )
        );

        txtTurno.setText(estadoTurnoActual.turno);
        txtTurno.setFont(new Font("Arial", Font.BOLD, 18));

        txtFecha.setEditable(false);
        txtFecha.setFocusable(false);
        txtTurno.setEditable(false);
        txtTurno.setFocusable(false);

        mostrarEstadoEnObservaciones(estadoTurnoActual);
    }

    private EstadoTurnoOperativo calcularEstadoTurnoOperativo() {

        LocalDateTime ahora = LocalDateTime.now();
        LocalDate hoy = ahora.toLocalDate();
        LocalTime horaActual = ahora.toLocalTime();

        UltimoRegistroTurno ultimo = leerUltimoRegistroTurno();
        EstadoTurnoOperativo estado = new EstadoTurnoOperativo();
        estado.ultimoRegistro = ultimo;

        /*
         * Todavia no existe ningun REGISTRO_TURNO. La base del 31/07/2026
         * solo representa los horometros iniciales, por eso queda pendiente
         * registrar el cierre NOCHE de esa fecha.
         */
        if (ultimo == null) {

            LocalDate fechaBase = LocalDate.parse(
                    FECHA_BASE_HOROMETROS,
                    FORMATO_FECHA_OPERATIVA
            );

            if (hoy.isAfter(fechaBase)) {
                asignarEstado(
                        estado,
                        fechaBase,
                        "NOCHE",
                        true,
                        "No existe ningun turno registrado despues de la base."
                );
            } else {
                asignarEstado(
                        estado,
                        hoy,
                        turnoCorrespondienteAHora(horaActual),
                        false,
                        ""
                );
            }

            return estado;
        }

        /*
         * Proteccion para pruebas donde se retrocede la fecha del ordenador.
         */
        if (ultimo.fechaOperativa.isAfter(hoy)) {
            asignarEstado(
                    estado,
                    ultimo.fechaOperativa,
                    ultimo.turno,
                    true,
                    "La fecha del ordenador es anterior al ultimo registro. Revisar el reloj."
            );
            return estado;
        }

        if ("DIA".equals(ultimo.turno)) {

            if (ultimo.fechaOperativa.isBefore(hoy)) {
                asignarEstado(
                        estado,
                        ultimo.fechaOperativa,
                        "NOCHE",
                        true,
                        "Se registro el DIA, pero falta cerrar la NOCHE de esa fecha."
                );
            } else {
                asignarEstado(
                        estado,
                        hoy,
                        turnoCorrespondienteAHora(horaActual),
                        false,
                        ""
                );
            }

            return estado;
        }

        /*
         * Un registro NOCHE guardado en una fecha calendario posterior a su
         * FECHA_OPERATIVA representa el cierre realizado a la manana siguiente.
         * Si fue guardado la misma fecha, fue un corte dentro de la noche y
         * todavia falta el cierre de la manana.
         */
        if ("NOCHE".equals(ultimo.turno)) {

            boolean nocheCerrada = nocheFueCerrada(ultimo);

            if (ultimo.fechaOperativa.isBefore(hoy) && !nocheCerrada) {
                asignarEstado(
                        estado,
                        ultimo.fechaOperativa,
                        "NOCHE",
                        true,
                        "Hubo un registro durante la noche, pero falta su cierre final."
                );
                return estado;
            }

            if (nocheCerrada) {

                LocalDate siguienteFechaOperativa =
                        ultimo.fechaOperativa.plusDays(1);

                if (siguienteFechaOperativa.isBefore(hoy)) {
                    asignarEstado(
                            estado,
                            siguienteFechaOperativa,
                            "NOCHE",
                            true,
                            "Existe una fecha operativa completa sin cierre registrado."
                    );
                } else {
                    asignarEstado(
                            estado,
                            hoy,
                            turnoInicialDespuesDeCierreAnterior(horaActual),
                            false,
                            ""
                    );
                }

                return estado;
            }

            asignarEstado(
                    estado,
                    ultimo.fechaOperativa,
                    "NOCHE",
                    false,
                    ""
            );
            return estado;
        }

        /* Nunca deberia llegar aqui si el TXT esta correcto. */
        asignarEstado(
                estado,
                hoy,
                turnoCorrespondienteAHora(horaActual),
                true,
                "El ultimo turno del TXT no es DIA ni NOCHE. Revisar el archivo."
        );

        return estado;
    }

    private void asignarEstado(
            EstadoTurnoOperativo estado,
            LocalDate fechaOperativa,
            String turno,
            boolean cierrePendiente,
            String detallePendiente) {

        estado.fechaOperativa = fechaOperativa;
        estado.turno = turno;
        estado.cierrePendiente = cierrePendiente;
        estado.detallePendiente = detallePendiente;
    }

    private String turnoCorrespondienteAHora(LocalTime hora) {
        return hora.isBefore(HORA_INICIO_NOCHE)
                ? "DIA"
                : "NOCHE";
    }

    /*
     * Se usa solamente cuando la NOCHE del dia anterior ya fue cerrada y
     * todavia no existe ningun registro de la nueva fecha operativa.
     * Hasta las 20:00, el primer registro debe cerrar el DIA; desde las
     * 20:00 se considera que el personal dio de largo y se registra NOCHE.
     */
    private String turnoInicialDespuesDeCierreAnterior(LocalTime hora) {
        return hora.isBefore(HORA_LIMITE_CIERRE_DIA)
                ? "DIA"
                : "NOCHE";
    }

    private boolean nocheFueCerrada(UltimoRegistroTurno registro) {

        return registro.fechaHoraReal != null
                && registro.fechaHoraReal.toLocalDate().isAfter(
                        registro.fechaOperativa
                );
    }

    /**
     * Lee solamente bloques REGISTRO_TURNO. Ignora la BASE_HOROMETROS.
     */
    private UltimoRegistroTurno leerUltimoRegistroTurno() {

        Path archivo = obtenerArchivoTurnos();

        if (!Files.exists(archivo)) {
            return null;
        }

        UltimoRegistroTurno actual = null;
        UltimoRegistroTurno ultimoValido = null;
        boolean dentroDeRegistro = false;

        try (BufferedReader lector = Files.newBufferedReader(
                archivo,
                StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = lector.readLine()) != null) {

                String lineaLimpia = linea.trim();

                if ("========== REGISTRO_TURNO ==========".equals(lineaLimpia)) {
                    actual = new UltimoRegistroTurno();
                    dentroDeRegistro = true;
                    continue;
                }

                if ("========== FIN_REGISTRO_TURNO ==========".equals(lineaLimpia)) {

                    if (registroTurnoValido(actual)) {
                        actual.turno = actual.turno.toUpperCase();
                        ultimoValido = actual;
                    }

                    actual = null;
                    dentroDeRegistro = false;
                    continue;
                }

                if (!dentroDeRegistro || actual == null) {
                    continue;
                }

                int separador = linea.indexOf('=');

                if (separador < 0) {
                    continue;
                }

                String clave = linea.substring(0, separador).trim();
                String contenido = linea.substring(separador + 1).trim();

                try {
                    if ("FECHA_HORA_REAL".equals(clave)) {
                        actual.fechaHoraReal = LocalDateTime.parse(
                                contenido,
                                FORMATO_FECHA_HORA_TXT
                        );
                    } else if ("FECHA_OPERATIVA".equals(clave)) {
                        actual.fechaOperativa = LocalDate.parse(
                                contenido,
                                FORMATO_FECHA_OPERATIVA
                        );
                    } else if ("TURNO".equals(clave)) {
                        actual.turno = contenido;
                    }
                } catch (RuntimeException datoIncorrecto) {
                    // El bloque incompleto se descarta al terminar de leerlo.
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo leer el estado del ultimo turno.\n\n"
                    + e.getMessage(),
                    "Error leyendo turnos",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        return ultimoValido;
    }

    private boolean registroTurnoValido(UltimoRegistroTurno registro) {

        if (registro == null
                || registro.fechaOperativa == null
                || registro.turno == null) {
            return false;
        }

        String turno = registro.turno.trim().toUpperCase();
        return "DIA".equals(turno) || "NOCHE".equals(turno);
    }

    private void mostrarEstadoEnObservaciones(EstadoTurnoOperativo estado) {

        StringBuilder mensaje = new StringBuilder();

        if (estado.cierrePendiente) {
            mensaje.append("FALTA CERRAR: TURNO ")
                    .append(estado.turno)
                    .append(" DEL ")
                    .append(estado.fechaOperativa.format(
                            FORMATO_FECHA_OPERATIVA
                    ));

            if (estado.detallePendiente != null
                    && !estado.detallePendiente.trim().isEmpty()) {
                mensaje.append("\n").append(estado.detallePendiente);
            }

            txtObservaciones.setBackground(new Color(255, 235, 235));
        } else {
            mensaje.append("NO HAY CIERRE ANTERIOR PENDIENTE");
            txtObservaciones.setBackground(new Color(235, 248, 235));
        }

        mensaje.append("\nSE REGISTRARA: ")
                .append(estado.turno)
                .append(" - ")
                .append(estado.fechaOperativa.format(
                        FORMATO_FECHA_OPERATIVA
                ));

        if (estado.ultimoRegistro != null) {
            mensaje.append("\nULTIMO GUARDADO: ")
                    .append(estado.ultimoRegistro.turno)
                    .append(" - ")
                    .append(estado.ultimoRegistro.fechaOperativa.format(
                            FORMATO_FECHA_OPERATIVA
                    ));
        }

        mensaje.append("\nOBSERVACIONES DEL TRABAJADOR: ");

        txtObservaciones.setText(mensaje.toString());
        txtObservaciones.setCaretPosition(txtObservaciones.getText().length());
    }

    private void mostrarRegistroExitoso(Path archivo) {

        JDialog dialogo = new JDialog(
                this,
                "Turno registrado correctamente",
                true
        );

        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.setSize(760, 650);
        dialogo.setResizable(false);
        dialogo.getContentPane().setLayout(new BorderLayout());

        /* CABECERA VERDE DE ÉXITO */
        JPanel panelCabecera = new JPanel(new BorderLayout(0, 5));
        panelCabecera.setBackground(new Color(46, 125, 50));
        panelCabecera.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel lblTitulo = new JLabel(
                "TURNO REGISTRADO CORRECTAMENTE",
                SwingConstants.CENTER
        );
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 30));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel(
                "Toda la información fue guardada sin errores",
                SwingConstants.CENTER
        );
        lblSubtitulo.setFont(new Font("Arial", Font.PLAIN, 18));
        lblSubtitulo.setForeground(Color.WHITE);

        panelCabecera.add(lblTitulo, BorderLayout.CENTER);
        panelCabecera.add(lblSubtitulo, BorderLayout.SOUTH);
        dialogo.getContentPane().add(panelCabecera, BorderLayout.NORTH);

        /* RESUMEN DEL TURNO GUARDADO */
        JPanel panelCentro = new JPanel(new BorderLayout(0, 16));
        panelCentro.setBackground(new Color(248, 250, 248));
        panelCentro.setBorder(
                BorderFactory.createEmptyBorder(20, 45, 18, 45)
        );

        JLabel lblCompletado = new JLabel(
                "REGISTRO COMPLETADO",
                SwingConstants.CENTER
        );
        lblCompletado.setFont(new Font("Arial", Font.BOLD, 27));
        lblCompletado.setForeground(new Color(46, 125, 50));

        JPanel panelDatos = new JPanel(new GridLayout(3, 1, 0, 12));
        panelDatos.setOpaque(false);

        panelDatos.add(crearFilaConfirmacion(
                "TRABAJADOR",
                valorSeleccionado(cmbNombre),
                COLOR_SOFT_GRAY
        ));

        panelDatos.add(crearFilaConfirmacion(
                "FECHA GUARDADA",
                valor(txtFecha),
                COLOR_PALE_GREEN
        ));

        panelDatos.add(crearFilaConfirmacion(
                "TURNO GUARDADO",
                valor(txtTurno),
                COLOR_YELLOW
        ));

        JTextArea txtRutaArchivo = new JTextArea(
                "-------------------------------------"
                
        );
        txtRutaArchivo.setEditable(false);
        txtRutaArchivo.setFocusable(false);
        txtRutaArchivo.setLineWrap(true);
        txtRutaArchivo.setWrapStyleWord(true);
        txtRutaArchivo.setFont(new Font("Arial", Font.BOLD, 15));
        txtRutaArchivo.setForeground(new Color(65, 65, 65));
        txtRutaArchivo.setBackground(new Color(238, 242, 238));
        txtRutaArchivo.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(160, 175, 160),
                                1
                        ),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)
                )
        );

        panelCentro.add(lblCompletado, BorderLayout.NORTH);
        panelCentro.add(panelDatos, BorderLayout.CENTER);
        panelCentro.add(txtRutaArchivo, BorderLayout.SOUTH);
        dialogo.getContentPane().add(panelCentro, BorderLayout.CENTER);

        /* BOTÓN ÚNICO, GRANDE Y CLARO */
        JPanel panelBoton = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 18)
        );
        panelBoton.setBackground(Color.WHITE);
        panelBoton.setBorder(
                BorderFactory.createMatteBorder(
                        1,
                        0,
                        0,
                        0,
                        new Color(200, 200, 200)
                )
        );

        JButton btnAceptarCerrar = crearBotonConfirmacion(
                "ACEPTAR Y CERRAR",
                COLOR_NAVY,
                Color.WHITE
        );
        btnAceptarCerrar.setPreferredSize(new Dimension(350, 70));

        btnAceptarCerrar.addActionListener(e -> {
            dialogo.dispose();              // Cierra la última alerta
            GrifoTurnoApp.this.dispose();    // Cierra turno y vuelve al panel principal
        });

        panelBoton.add(btnAceptarCerrar);
        dialogo.getContentPane().add(panelBoton, BorderLayout.SOUTH);

        dialogo.getRootPane().setDefaultButton(btnAceptarCerrar);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private boolean confirmarRegistroTurnoOperativo() {

        final boolean[] confirmado = { false };

        final boolean cierrePendiente = estadoTurnoActual != null
                && estadoTurnoActual.cierrePendiente;

        final Color colorCabecera = cierrePendiente
                ? new Color(176, 45, 45)
                : COLOR_NAVY;

        JDialog dialogo = new JDialog(
                this,
                "Confirmar registro de turno",
                true
        );

        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.setSize(760, 540);
        dialogo.setResizable(false);
        dialogo.getContentPane().setLayout(new BorderLayout());

        /* CABECERA GRANDE */
        JPanel panelCabecera = new JPanel(new BorderLayout(0, 5));
        panelCabecera.setBackground(colorCabecera);
        panelCabecera.setBorder(
                BorderFactory.createEmptyBorder(18, 25, 18, 25)
        );

        JLabel lblTituloConfirmacion = new JLabel(
                cierrePendiente
                        ? "CIERRE DE TURNO PENDIENTE"
                        : "CONFIRMAR REGISTRO DE TURNO",
                SwingConstants.CENTER
        );
        lblTituloConfirmacion.setFont(
                new Font("Arial", Font.BOLD, 30)
        );
        lblTituloConfirmacion.setForeground(Color.WHITE);

        JLabel lblSubtituloConfirmacion = new JLabel(
                cierrePendiente
                        ? "Existe un turno anterior que todavía falta cerrar"
                        : "Revise cuidadosamente la información",
                SwingConstants.CENTER
        );
        lblSubtituloConfirmacion.setFont(
                new Font("Arial", Font.PLAIN, 18)
        );
        lblSubtituloConfirmacion.setForeground(Color.WHITE);

        panelCabecera.add(lblTituloConfirmacion, BorderLayout.CENTER);
        panelCabecera.add(lblSubtituloConfirmacion, BorderLayout.SOUTH);
        dialogo.getContentPane().add(panelCabecera, BorderLayout.NORTH);

        /* DATOS IMPORTANTES */
        JPanel panelCentro = new JPanel(new BorderLayout(0, 18));
        panelCentro.setBackground(new Color(248, 250, 252));
        panelCentro.setBorder(
                BorderFactory.createEmptyBorder(25, 45, 20, 45)
        );

        JPanel panelDatos = new JPanel(new GridLayout(3, 1, 0, 12));
        panelDatos.setOpaque(false);

        panelDatos.add(crearFilaConfirmacion(
                "TRABAJADOR",
                valorSeleccionado(cmbNombre),
                COLOR_SOFT_GRAY
        ));

        panelDatos.add(crearFilaConfirmacion(
                "FECHA OPERATIVA",
                valor(txtFecha),
                COLOR_PALE_GREEN
        ));

        panelDatos.add(crearFilaConfirmacion(
                "TURNO",
                valor(txtTurno),
                COLOR_YELLOW
        ));

        JLabel lblAvisoConfirmacion = new JLabel(
                "<html><div style='text-align:center;'>"
                + "Al confirmar se guardará toda la información del turno.<br>"
                + "La plantilla se cerrará después del mensaje final."
                + "</div></html>",
                SwingConstants.CENTER
        );
        lblAvisoConfirmacion.setFont(
                new Font("Arial", Font.BOLD, 18)
        );
        lblAvisoConfirmacion.setForeground(new Color(70, 70, 70));

        panelCentro.add(panelDatos, BorderLayout.CENTER);
        panelCentro.add(lblAvisoConfirmacion, BorderLayout.SOUTH);
        dialogo.getContentPane().add(panelCentro, BorderLayout.CENTER);

        /* BOTONES GRANDES */
        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 25, 18)
        );
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setBorder(
                BorderFactory.createMatteBorder(
                        1,
                        0,
                        0,
                        0,
                        new Color(200, 200, 200)
                )
        );

        JButton btnVolver = crearBotonConfirmacion(
                "NO, VOLVER",
                new Color(225, 225, 225),
                Color.BLACK
        );

        JButton btnConfirmar = crearBotonConfirmacion(
                cierrePendiente
                        ? "SÍ, CERRAR TURNO"
                        : "SÍ, REGISTRAR TURNO",
                new Color(46, 125, 50),
                Color.WHITE
        );

        btnVolver.addActionListener(e -> {
            confirmado[0] = false;
            dialogo.dispose();
        });

        btnConfirmar.addActionListener(e -> {
            confirmado[0] = true;
            dialogo.dispose();
        });

        panelBotones.add(btnVolver);
        panelBotones.add(btnConfirmar);
        dialogo.getContentPane().add(panelBotones, BorderLayout.SOUTH);

        dialogo.getRootPane().setDefaultButton(btnConfirmar);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);

        return confirmado[0];
    }

    private JPanel crearFilaConfirmacion(
            String titulo,
            String dato,
            Color colorDato) {

        JPanel fila = new JPanel(new GridLayout(1, 2, 12, 0));
        fila.setOpaque(false);

        JLabel lblTitulo = new JLabel(
                titulo,
                SwingConstants.CENTER
        );
        lblTitulo.setOpaque(true);
        lblTitulo.setBackground(COLOR_SOFT_GRAY);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitulo.setBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100), 1)
        );

        JLabel lblDato = new JLabel(
                dato == null || dato.trim().isEmpty() ? "SIN DATO" : dato,
                SwingConstants.CENTER
        );
        lblDato.setOpaque(true);
        lblDato.setBackground(colorDato);
        lblDato.setFont(new Font("Arial", Font.BOLD, 27));
        lblDato.setBorder(
                BorderFactory.createLineBorder(COLOR_NAVY, 2)
        );

        fila.add(lblTitulo);
        fila.add(lblDato);

        return fila;
    }

    private JButton crearBotonConfirmacion(
            String texto,
            Color fondo,
            Color textoColor) {

        JButton boton = new JButton(texto);
        boton.setPreferredSize(new Dimension(285, 68));
        boton.setFont(new Font("Arial", Font.BOLD, 21));
        boton.setBackground(fondo);
        boton.setForeground(textoColor);
        boton.setFocusPainted(false);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80), 2)
        );

        return boton;
    }
}
