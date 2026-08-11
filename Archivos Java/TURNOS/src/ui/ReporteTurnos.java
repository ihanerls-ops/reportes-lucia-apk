package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

/**
 * Reporte de turnos con la misma apariencia de GrifoTurnoApp.
 *
 * Lee datos/turnos.txt y trabaja solamente en modo consulta. No modifica el
 * archivo, no recalcula ni registra turnos. La fecha y el turno se eligen con
 * JComboBox y el contenido se actualiza inmediatamente.
 *
 * Todos los bloques usan JPanel, JLabel, JTextField, JTextArea y setBounds para
 * que el diseño siga siendo sencillo de mover desde Eclipse WindowBuilder.
 */
public class ReporteTurnos extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color COLOR_FONDO = new Color(243, 247, 251);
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

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private JPanel contentPane;
    private JPanel panelDatosGenerales;
    private JPanel panelSurtidores;
    private JPanel panelPagosDeudas;
    private JPanel panelVentaCombustibles;
    private JPanel panelAjustesCierre;
    private JPanel panelObservaciones;
    private JPanel panelKristalina;

    private JComboBox<String> cmbFecha;
    private JComboBox<String> cmbTurno;
    private JTextField txtNombre;
    private JTextField txtPrecioG90;
    private JTextField txtPrecioB5;

    private final JTextField[] txtHorometroInicio = new JTextField[6];
    private final JTextField[] txtHorometroFinal = new JTextField[6];
    private final JTextField[] txtHorometroGalones = new JTextField[6];

    private final JTextField[] txtLubricanteVendido = new JTextField[4];
    private final JTextField[] txtLubricanteQuedan = new JTextField[4];
    private final JTextField[] txtLubricanteIngresos = new JTextField[4];
    private final JTextField[] txtLubricanteTotal = new JTextField[4];

    private JLabel lblGalonesTotalG90;
    private JLabel lblGalonesTotalB5;

    private JTextField txtYapeTransferencia;
    private JTextField txtEfectivoEntregado;
    private final JTextField[] txtPagoClienteNombre = new JTextField[6];
    private final JTextField[] txtPagoClienteMonto = new JTextField[6];
    private final JTextField[] txtClienteDebeNombre = new JTextField[6];
    private final JTextField[] txtClienteDebeMonto = new JTextField[6];
    private JLabel lblTotalPagosClientes;
    private JLabel lblTotalClientesDeuda;

    private final JTextField[][] txtVentaG90 = new JTextField[9][3];
    private final JTextField[][] txtVentaB5 = new JTextField[9][3];
    private JLabel lblSolesG90;
    private JLabel lblSolesB5;
    private JLabel lblTotalGeneralCombustibles;

    private JTextField txtAjusteTotalSolesSuma;
    private JTextField txtAjustePagosClientesSuma;
    private JTextField txtAjusteYapeTransferenciaSuma;
    private JTextField txtAjusteEfectivoEntregadoSuma;
    private JTextField txtAjusteClientesDebenSuma;
    private JTextField txtAjusteLubricantesSuma;
    private JTextField txtAjusteDiferenciaSuma;
    private JLabel lblTotalEnTurno;

    private JTextArea txtObservaciones;

    private final JTextField[] txtKristalinaDetalle = new JTextField[4];
    private final JTextField[] txtKristalinaPago = new JTextField[4];
    private final JTextField[] txtKristalinaDebe = new JTextField[4];
    private JTextField txtEfectivoEntregadoFinal;

    private final List<RegistroTurno> registros =
            new ArrayList<RegistroTurno>();

    private final Map<String, String> turnoPorEtiqueta =
            new LinkedHashMap<String, String>();

    private boolean actualizandoFiltros;

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    ReporteTurnos frame = new ReporteTurnos();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public ReporteTurnos() {
        setTitle("Estaciones Lucia S.A.C. - Reporte de turnos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(0, 0, 1366, 728);
        setMinimumSize(new Dimension(1100, 680));

        contentPane = new JPanel();
        contentPane.setBackground(COLOR_FONDO);
        contentPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        /*
         * POSICIONES PRINCIPALES.
         * Estas siete líneas son las que puede mover si luego desea separar
         * más los bloques desde WindowBuilder.
         */
        crearPanelDatosGenerales();       // x=25,  y=6
        crearPanelSurtidores();           // x=20,  y=61
        crearPanelPagosDeudas();          // x=836, y=61
        crearPanelVentaCombustibles();    // x=20,  y=280
        crearPanelAjustesCierre();        // x=836, y=280
        crearPanelObservaciones();        // x=20,  y=543
        crearPanelKristalina();           // x=836, y=543

        cmbFecha.addActionListener(e -> fechaSeleccionadaCambio());
        cmbTurno.addActionListener(e -> turnoSeleccionadoCambio());

        limpiarPlantilla();
        cargarHistorial();
        setLocationRelativeTo(null);
    }

    /* ==================================================================
     * DISEÑO: MISMA DISTRIBUCIÓN DE LA PLANTILLA SACAR TURNO
     * ================================================================== */

    private void crearPanelDatosGenerales() {
        panelDatosGenerales = nuevoPanel(
                25, 6, 1300, 43, new Color(239, 247, 252));

        agregarEtiqueta(panelDatosGenerales, "FECHA",
                0, 0, 203, 20, COLOR_PALE_GREEN, Color.BLACK, 14);
        agregarEtiqueta(panelDatosGenerales, "NOMBRE",
                203, 0, 335, 20, COLOR_SOFT_GRAY, Color.BLACK, 14);
        agregarEtiqueta(panelDatosGenerales, "G90",
                538, 0, 135, 20, COLOR_PALE_GREEN, Color.BLACK, 14);
        agregarEtiqueta(panelDatosGenerales, "B-5",
                673, 0, 133, 20, COLOR_PALE_GREEN, Color.BLACK, 14);
        agregarEtiqueta(panelDatosGenerales, "TURNO",
                806, 0, 494, 20, COLOR_PALE_GREEN, Color.BLACK, 14);

        cmbFecha = new JComboBox<String>();
        cmbFecha.setFont(new Font("Arial", Font.BOLD, 17));
        cmbFecha.setBackground(Color.WHITE);
        cmbFecha.setBorder(CELL_BORDER);
        cmbFecha.setBounds(0, 20, 203, 23);
        panelDatosGenerales.add(cmbFecha);

        txtNombre = agregarCampoLectura(panelDatosGenerales,
                203, 20, 335, 23, 17, Color.WHITE);
        txtPrecioG90 = agregarCampoLectura(panelDatosGenerales,
                538, 20, 135, 23, 17, Color.WHITE);
        txtPrecioB5 = agregarCampoLectura(panelDatosGenerales,
                673, 20, 133, 23, 17, Color.WHITE);

        cmbTurno = new JComboBox<String>();
        cmbTurno.setFont(new Font("Arial", Font.BOLD, 16));
        cmbTurno.setBackground(Color.WHITE);
        cmbTurno.setBorder(CELL_BORDER);
        cmbTurno.setBounds(806, 20, 494, 23);
        panelDatosGenerales.add(cmbTurno);
    }

    private void crearPanelSurtidores() {
        panelSurtidores = nuevoPanel(
                20, 61, 806, 205, new Color(247, 251, 244));

        String[] titulosSuperiores = {
                "GASOLINA G90",
                "PETRÓLEO S1-L1",
                "PETRÓLEO S1-L2",
                "GASOLINA G90"
        };
        int[] posicionesX = {0, 203, 404, 606};
        int[] anchos = {203, 201, 202, 200};

        for (int i = 0; i < titulosSuperiores.length; i++) {
            Color color = (i == 0 || i == 3)
                    ? COLOR_GREEN : COLOR_ORANGE;
            agregarEtiqueta(panelSurtidores, titulosSuperiores[i],
                    posicionesX[i], 0, anchos[i], 19,
                    color, Color.WHITE, 14);

            txtHorometroInicio[i] = agregarCampoLectura(
                    panelSurtidores, posicionesX[i], 19,
                    anchos[i], 21, 17, Color.WHITE);
            txtHorometroFinal[i] = agregarCampoLectura(
                    panelSurtidores, posicionesX[i], 40,
                    anchos[i], 20, 17, Color.WHITE);
            txtHorometroGalones[i] = agregarCampoLectura(
                    panelSurtidores, posicionesX[i], 60,
                    anchos[i], 20, 17, Color.WHITE);
        }

        agregarEtiqueta(panelSurtidores, "GASOLINA S2-L1",
                0, 97, 203, 18, COLOR_GREEN, Color.WHITE, 14);
        agregarEtiqueta(panelSurtidores, "PETRÓLEO S2-L2",
                203, 97, 201, 18, COLOR_ORANGE, Color.WHITE, 14);
        agregarEtiqueta(panelSurtidores, "LUBRICANTES",
                404, 97, 402, 18, COLOR_PURPLE, Color.WHITE, 14);

        txtHorometroInicio[4] = agregarCampoLectura(
                panelSurtidores, 0, 115, 203, 18, 17, Color.WHITE);
        txtHorometroFinal[4] = agregarCampoLectura(
                panelSurtidores, 0, 133, 203, 18, 17, Color.WHITE);
        txtHorometroGalones[4] = agregarCampoLectura(
                panelSurtidores, 0, 151, 203, 18, 17, Color.WHITE);

        txtHorometroInicio[5] = agregarCampoLectura(
                panelSurtidores, 203, 115, 201, 18, 17, Color.WHITE);
        txtHorometroFinal[5] = agregarCampoLectura(
                panelSurtidores, 203, 133, 201, 18, 17, Color.WHITE);
        txtHorometroGalones[5] = agregarCampoLectura(
                panelSurtidores, 203, 151, 201, 18, 17, Color.WHITE);

        int[] colX = {404, 489, 578, 663, 741};
        int[] colW = {85, 89, 85, 78, 65};
        String[] cabeceras = {
                "PRODUCTO", "VENDIDO", "QUEDAN", "INGRESOS", "TOTAL S/."
        };

        for (int i = 0; i < cabeceras.length; i++) {
            agregarEtiqueta(panelSurtidores, cabeceras[i],
                    colX[i], 115, colW[i], 18,
                    COLOR_LAVENDER, Color.BLACK, 10);
        }

        String[] productos = {"STIHL", "MOBIL", "HUSQVARNA", "SHELL"};

        for (int fila = 0; fila < productos.length; fila++) {
            int y = 133 + fila * 18;
            agregarEtiqueta(panelSurtidores, productos[fila],
                    404, y, 85, 18, Color.WHITE, Color.BLACK, 11);
            txtLubricanteVendido[fila] = agregarCampoLectura(
                    panelSurtidores, 489, y, 89, 18, 13, Color.WHITE);
            txtLubricanteQuedan[fila] = agregarCampoLectura(
                    panelSurtidores, 578, y, 85, 18, 13, Color.WHITE);
            txtLubricanteIngresos[fila] = agregarCampoLectura(
                    panelSurtidores, 663, y, 78, 18, 13, Color.WHITE);
            txtLubricanteTotal[fila] = agregarCampoLectura(
                    panelSurtidores, 741, y, 65, 18, 12, Color.WHITE);
        }

        agregarEtiqueta(panelSurtidores, "GALONES TOTAL G90",
                0, 169, 203, 18, COLOR_PALE_GREEN, Color.BLACK, 12);
        lblGalonesTotalG90 = agregarEtiqueta(panelSurtidores, "0",
                203, 169, 201, 18, COLOR_YELLOW, Color.BLACK, 17);

        agregarEtiqueta(panelSurtidores, "GALONES TOTAL B-5",
                0, 187, 203, 18, COLOR_PEACH, Color.BLACK, 12);
        lblGalonesTotalB5 = agregarEtiqueta(panelSurtidores, "0",
                203, 187, 201, 18, COLOR_YELLOW, Color.BLACK, 17);
    }

    private void crearPanelPagosDeudas() {
        panelPagosDeudas = nuevoPanel(
                836, 61, 494, 207, new Color(246, 250, 254));

        agregarEtiqueta(panelPagosDeudas, "YAPE / TRANSFERENCIA",
                0, 0, 256, 19, COLOR_BLUE, Color.WHITE, 13);
        agregarEtiqueta(panelPagosDeudas, "EFECTIVO ENTREGADO",
                256, 0, 238, 19, COLOR_PURPLE, Color.WHITE, 13);

        txtYapeTransferencia = agregarCampoLectura(panelPagosDeudas,
                0, 19, 256, 21, 17, COLOR_LIME);
        txtEfectivoEntregado = agregarCampoLectura(panelPagosDeudas,
                256, 19, 238, 21, 17, COLOR_LIME);

        agregarEtiqueta(panelPagosDeudas, "PAGOS DE CLIENTES",
                0, 40, 256, 20, COLOR_SOFT_GRAY, Color.BLACK, 12);
        agregarEtiqueta(panelPagosDeudas, "CLIENTES QUE DEBEN",
                256, 40, 238, 20, COLOR_SOFT_GRAY, Color.BLACK, 12);

        agregarEtiqueta(panelPagosDeudas, "NOMBRE",
                0, 60, 158, 20, Color.WHITE, COLOR_BLUE, 11);
        agregarEtiqueta(panelPagosDeudas, "MONTO",
                158, 60, 98, 20, Color.WHITE, COLOR_BLUE, 11);
        agregarEtiqueta(panelPagosDeudas, "NOMBRE",
                256, 60, 131, 20, Color.WHITE, COLOR_BLUE, 11);
        agregarEtiqueta(panelPagosDeudas, "MONTO",
                387, 60, 107, 20, Color.WHITE, COLOR_BLUE, 11);

        for (int fila = 0; fila < 6; fila++) {
            int y = 80 + fila * 18;
            txtPagoClienteNombre[fila] = agregarCampoLectura(
                    panelPagosDeudas, 0, y, 158, 18, 12, Color.WHITE);
            txtPagoClienteMonto[fila] = agregarCampoLectura(
                    panelPagosDeudas, 158, y, 98, 18, 12, Color.WHITE);
            txtClienteDebeNombre[fila] = agregarCampoLectura(
                    panelPagosDeudas, 256, y, 131, 18, 12, Color.WHITE);
            txtClienteDebeMonto[fila] = agregarCampoLectura(
                    panelPagosDeudas, 387, y, 107, 18, 12, Color.WHITE);
        }

        agregarEtiqueta(panelPagosDeudas, "TOTAL",
                0, 188, 158, 19, COLOR_LIGHT_GRAY, Color.BLACK, 12);
        lblTotalPagosClientes = agregarEtiqueta(panelPagosDeudas, "0.00",
                158, 188, 98, 19, COLOR_LIME, Color.BLACK, 14);
        agregarEtiqueta(panelPagosDeudas, "TOTAL",
                256, 188, 131, 19, COLOR_LIGHT_GRAY, Color.BLACK, 12);
        lblTotalClientesDeuda = agregarEtiqueta(panelPagosDeudas, "0.00",
                387, 188, 107, 19, COLOR_LIME, Color.BLACK, 14);
    }

    private void crearPanelVentaCombustibles() {
        panelVentaCombustibles = nuevoPanel(
                20, 280, 806, 251, new Color(247, 252, 247));

        agregarEtiqueta(panelVentaCombustibles, "VENTA DE COMBUSTIBLES",
                0, 0, 806, 19, COLOR_NAVY, Color.WHITE, 15);
        agregarEtiqueta(panelVentaCombustibles, "GASOLINA G90",
                0, 19, 404, 18, COLOR_GREEN, Color.BLACK, 13);
        agregarEtiqueta(panelVentaCombustibles, "PETRÓLEO B-5",
                414, 19, 392, 18, COLOR_PEACH, Color.BLACK, 13);

        String[] columnas = {"GALONES", "PRECIO", "TOTAL"};
        int[] xG90 = {0, 135, 270};
        int[] wG90 = {135, 135, 134};
        int[] xB5 = {414, 538, 673};
        int[] wB5 = {124, 135, 133};

        for (int i = 0; i < 3; i++) {
            agregarEtiqueta(panelVentaCombustibles, columnas[i],
                    xG90[i], 37, wG90[i], 17,
                    COLOR_SOFT_GRAY, i == 1 ? Color.RED : COLOR_PURPLE, 12);
            agregarEtiqueta(panelVentaCombustibles, columnas[i],
                    xB5[i], 37, wB5[i], 17,
                    COLOR_SOFT_GRAY, i == 1 ? Color.RED : COLOR_PURPLE, 12);
        }

        for (int fila = 0; fila < 9; fila++) {
            int y = 54 + fila * 18;
            int alto = 18;

            for (int columna = 0; columna < 3; columna++) {
                txtVentaG90[fila][columna] = agregarCampoLectura(
                        panelVentaCombustibles,
                        xG90[columna], y, wG90[columna], alto,
                        15, Color.WHITE);
                txtVentaB5[fila][columna] = agregarCampoLectura(
                        panelVentaCombustibles,
                        xB5[columna], y, wB5[columna], alto,
                        15, Color.WHITE);
            }
        }

        agregarEtiqueta(panelVentaCombustibles, "SOLES G90",
                0, 215, 135, 18, COLOR_PALE_GREEN, Color.BLACK, 11);
        lblSolesG90 = agregarEtiqueta(panelVentaCombustibles, "0.00",
                135, 215, 269, 18, COLOR_YELLOW, Color.BLACK, 15);
        agregarEtiqueta(panelVentaCombustibles, "SOLES B-5",
                414, 215, 124, 18, COLOR_PEACH, Color.BLACK, 11);
        lblSolesB5 = agregarEtiqueta(panelVentaCombustibles, "0.00",
                538, 215, 268, 18, COLOR_YELLOW, Color.BLACK, 15);

        agregarEtiqueta(panelVentaCombustibles, "TOTAL GENERAL COMBUSTIBLES",
                0, 233, 538, 18, COLOR_LIGHT_GRAY, Color.BLACK, 12);
        lblTotalGeneralCombustibles = agregarEtiqueta(
                panelVentaCombustibles, "0.00",
                538, 233, 268, 18, COLOR_YELLOW, Color.BLACK, 15);
    }

    private void crearPanelAjustesCierre() {
        panelAjustesCierre = nuevoPanel(
                836, 280, 494, 251, new Color(249, 247, 253));

        agregarEtiqueta(panelAjustesCierre, "AJUSTES Y CIERRE",
                0, 0, 494, 14, COLOR_NAVY, Color.WHITE, 13);
        agregarEtiqueta(panelAjustesCierre, "CONCEPTO",
                0, 14, 256, 18, COLOR_SOFT_GRAY, Color.BLACK, 12);
        agregarEtiqueta(panelAjustesCierre, "SUMA (+)",
                256, 14, 238, 18, COLOR_PALE_GREEN, Color.BLACK, 12);

        String[] conceptos = {
                "TOTAL SOLES",
                "PAGOS CLIENTES",
                "YAPE / TRANSFERENCIA",
                "EFECTIVO ENTREGADO",
                "CLIENTES QUE DEBEN",
                "LUBRICANTES",
                "AJUSTE / DIFERENCIA"
        };

        JTextField[] campos = new JTextField[7];

        for (int fila = 0; fila < conceptos.length; fila++) {
            int y = 32 + fila * 28;
            agregarEtiqueta(panelAjustesCierre, conceptos[fila],
                    0, y, 256, 28, Color.WHITE, Color.BLACK,
                    fila == 3 ? 14 : 12);
            campos[fila] = agregarCampoLectura(panelAjustesCierre,
                    256, y, 238, 28, 17,
                    fila == 3 ? COLOR_YELLOW : COLOR_SOFT_GRAY);
        }

        txtAjusteTotalSolesSuma = campos[0];
        txtAjustePagosClientesSuma = campos[1];
        txtAjusteYapeTransferenciaSuma = campos[2];
        txtAjusteEfectivoEntregadoSuma = campos[3];
        txtAjusteClientesDebenSuma = campos[4];
        txtAjusteLubricantesSuma = campos[5];
        txtAjusteDiferenciaSuma = campos[6];

        agregarEtiqueta(panelAjustesCierre, "TOTAL EN TURNO",
                0, 228, 256, 23, COLOR_LIGHT_GRAY, Color.BLACK, 14);
        lblTotalEnTurno = agregarEtiqueta(panelAjustesCierre, "0.00",
                256, 228, 238, 23, COLOR_YELLOW, Color.BLACK, 16);
    }

    private void crearPanelObservaciones() {
        panelObservaciones = nuevoPanel(
                20, 543, 806, 134, new Color(247, 252, 246));

        txtObservaciones = new JTextArea();
        txtObservaciones.setFont(new Font("Arial", Font.PLAIN, 14));
        txtObservaciones.setEditable(false);
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setWrapStyleWord(true);
        txtObservaciones.setBackground(new Color(249, 253, 248));
        txtObservaciones.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));

        JScrollPane scroll = new JScrollPane(txtObservaciones);
        scroll.setBorder(CELL_BORDER);
        scroll.setBounds(0, 0, 806, 134);
        panelObservaciones.add(scroll);
    }

    private void crearPanelKristalina() {
        panelKristalina = nuevoPanel(
                836, 543, 494, 134, new Color(246, 251, 252));

        agregarEtiqueta(panelKristalina, "KRISTALINA",
                0, 0, 494, 22, COLOR_SOFT_GRAY, Color.BLACK, 13);
        agregarEtiqueta(panelKristalina, "DETALLE",
                0, 22, 256, 19, COLOR_SOFT_GRAY, Color.BLACK, 12);
        agregarEtiqueta(panelKristalina, "PAGO",
                256, 22, 119, 19, COLOR_SOFT_GRAY, Color.BLACK, 12);
        agregarEtiqueta(panelKristalina, "DEBE",
                375, 22, 119, 19, COLOR_SOFT_GRAY, Color.BLACK, 12);

        for (int fila = 0; fila < 4; fila++) {
            int y = 41 + fila * 18;
            int alto = fila == 3 ? 19 : 18;
            txtKristalinaDetalle[fila] = agregarCampoLectura(
                    panelKristalina, 0, y, 256, alto, 13, Color.WHITE);
            txtKristalinaPago[fila] = agregarCampoLectura(
                    panelKristalina, 256, y, 119, alto, 13, Color.WHITE);
            txtKristalinaDebe[fila] = agregarCampoLectura(
                    panelKristalina, 375, y, 119, alto, 13, Color.WHITE);
        }

        agregarEtiqueta(panelKristalina, "EFECTIVO ENTREGADO FINAL",
                0, 114, 375, 20, COLOR_LIGHT_GRAY, Color.BLACK, 13);
        txtEfectivoEntregadoFinal = agregarCampoLectura(
                panelKristalina, 375, 114, 119, 20, 16, COLOR_YELLOW);
    }

    private JPanel nuevoPanel(
            int x, int y, int ancho, int alto, Color fondo) {

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(fondo);
        panel.setBounds(x, y, ancho, alto);
        contentPane.add(panel);
        return panel;
    }

    private JLabel agregarEtiqueta(
            JPanel panel,
            String texto,
            int x,
            int y,
            int ancho,
            int alto,
            Color fondo,
            Color textoColor,
            int tamanoFuente) {

        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setFont(new Font("Arial", Font.BOLD, tamanoFuente));
        etiqueta.setForeground(textoColor);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(fondo);
        etiqueta.setBorder(CELL_BORDER);
        etiqueta.setBounds(x, y, ancho, alto);
        panel.add(etiqueta);
        return etiqueta;
    }

    private JTextField agregarCampoLectura(
            JPanel panel,
            int x,
            int y,
            int ancho,
            int alto,
            int tamanoFuente,
            Color fondo) {

        JTextField campo = new JTextField();
        campo.setFont(new Font("Arial", Font.BOLD, tamanoFuente));
        campo.setHorizontalAlignment(SwingConstants.CENTER);
        campo.setEditable(false);
        campo.setFocusable(false);
        campo.setForeground(Color.BLACK);
        campo.setBackground(fondo);
        campo.setBorder(CELL_BORDER);
        campo.setBounds(x, y, ancho, alto);
        panel.add(campo);
        return campo;
    }

    /* ==================================================================
     * LECTURA DEL HISTORIAL Y SELECTORES AUTOMÁTICOS
     * ================================================================== */

    private void fechaSeleccionadaCambio() {
        if (!actualizandoFiltros) {
            cargarTurnosDeFechaSeleccionada();
        }
    }

    private void turnoSeleccionadoCambio() {
        if (!actualizandoFiltros) {
            actualizarPlantilla();
        }
    }

    private void cargarHistorial() {
        Path archivo = obtenerArchivoTurnos();
        registros.clear();

        if (!Files.exists(archivo)) {
            limpiarPlantilla();
            txtObservaciones.setText(
                    "NO SE ENCONTRÓ EL ARCHIVO:\n" + archivo.toAbsolutePath());
            return;
        }

        try {
            registros.addAll(leerRegistros(archivo));
            Collections.sort(registros, new Comparator<RegistroTurno>() {
                @Override
                public int compare(RegistroTurno primero, RegistroTurno segundo) {
                    return fechaHoraParaOrdenar(primero).compareTo(
                            fechaHoraParaOrdenar(segundo));
                }
            });

            if (registros.isEmpty()) {
                limpiarPlantilla();
                txtObservaciones.setText(
                        "EL ARCHIVO turnos.txt NO CONTIENE REGISTROS VÁLIDOS.");
                return;
            }

            cargarFechasDisponibles();
        } catch (IOException e) {
            limpiarPlantilla();
            txtObservaciones.setText(
                    "NO SE PUDO LEER datos/turnos.txt:\n" + e.getMessage());
        }
    }

    private static List<RegistroTurno> leerRegistros(Path archivo)
            throws IOException {

        List<RegistroTurno> encontrados = new ArrayList<RegistroTurno>();
        RegistroTurno actual = null;
        String seccionActual = "";

        try (BufferedReader lector = Files.newBufferedReader(
                archivo, StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = lector.readLine()) != null) {
                String limpia = linea.trim();

                if ("========== REGISTRO_TURNO ==========".equals(limpia)) {
                    actual = new RegistroTurno();
                    seccionActual = "";
                    continue;
                }

                if ("========== FIN_REGISTRO_TURNO ==========".equals(limpia)) {
                    if (actual != null) {
                        actual.completarDatosPrincipales();
                        if (actual.esValido()) {
                            encontrados.add(actual);
                        }
                    }
                    actual = null;
                    seccionActual = "";
                    continue;
                }

                if (actual == null || limpia.isEmpty()) {
                    continue;
                }

                if (limpia.startsWith("[") && limpia.endsWith("]")) {
                    seccionActual = limpia.substring(1, limpia.length() - 1)
                            .trim().toUpperCase();
                    continue;
                }

                int separador = linea.indexOf('=');
                if (separador < 0) {
                    continue;
                }

                String clave = linea.substring(0, separador)
                        .trim().toUpperCase();
                String valor = linea.substring(separador + 1).trim();

                actual.agregar(
                        seccionActual,
                        clave,
                        desescaparValorTxt(valor));
            }
        }

        return encontrados;
    }

    private void cargarFechasDisponibles() {
        Set<LocalDate> fechas = new TreeSet<LocalDate>(
                Collections.reverseOrder());

        for (RegistroTurno registro : registros) {
            fechas.add(registro.fechaOperativa);
        }

        actualizandoFiltros = true;
        cmbFecha.removeAllItems();

        for (LocalDate fecha : fechas) {
            cmbFecha.addItem(fecha.format(FORMATO_FECHA));
        }

        if (cmbFecha.getItemCount() > 0) {
            cmbFecha.setSelectedIndex(0);
        }

        actualizandoFiltros = false;
        cargarTurnosDeFechaSeleccionada();
    }

    private void cargarTurnosDeFechaSeleccionada() {
        LocalDate fecha = obtenerFechaSeleccionada();
        String turnoAnterior = obtenerTurnoSeleccionado();

        actualizandoFiltros = true;
        cmbTurno.removeAllItems();
        turnoPorEtiqueta.clear();

        if (fecha != null) {
            Map<String, Integer> cantidades = new LinkedHashMap<String, Integer>();

            for (RegistroTurno registro : registros) {
                if (!fecha.equals(registro.fechaOperativa)) {
                    continue;
                }

                Integer cantidad = cantidades.get(registro.turno);
                cantidades.put(registro.turno,
                        cantidad == null ? 1 : cantidad + 1);
            }

            agregarTurnoAlCombo("DIA", cantidades.get("DIA"));
            agregarTurnoAlCombo("NOCHE", cantidades.get("NOCHE"));

            for (Map.Entry<String, Integer> entrada : cantidades.entrySet()) {
                if (!"DIA".equals(entrada.getKey())
                        && !"NOCHE".equals(entrada.getKey())) {
                    agregarTurnoAlCombo(entrada.getKey(), entrada.getValue());
                }
            }
        }

        seleccionarTurnoLogico(turnoAnterior);
        actualizandoFiltros = false;
        actualizarPlantilla();
    }

    private void agregarTurnoAlCombo(String turno, Integer cantidad) {
        if (cantidad == null || cantidad.intValue() <= 0) {
            return;
        }

        String etiqueta;

        if (cantidad.intValue() == 1) {
            etiqueta = turno;
        } else {
            etiqueta = turno + " - " + cantidad + " CORTES";
        }

        turnoPorEtiqueta.put(etiqueta, turno);
        cmbTurno.addItem(etiqueta);
    }

    private void seleccionarTurnoLogico(String turnoAnterior) {
        if (cmbTurno.getItemCount() == 0) {
            return;
        }

        for (Map.Entry<String, String> entrada : turnoPorEtiqueta.entrySet()) {
            if (entrada.getValue().equals(turnoAnterior)) {
                cmbTurno.setSelectedItem(entrada.getKey());
                return;
            }
        }

        cmbTurno.setSelectedIndex(0);
    }

    private List<RegistroTurno> filtrarRegistros() {
        List<RegistroTurno> seleccionados = new ArrayList<RegistroTurno>();
        LocalDate fecha = obtenerFechaSeleccionada();
        String turno = obtenerTurnoSeleccionado();

        if (fecha == null || turno.isEmpty()) {
            return seleccionados;
        }

        for (RegistroTurno registro : registros) {
            if (fecha.equals(registro.fechaOperativa)
                    && turno.equals(registro.turno)) {
                seleccionados.add(registro);
            }
        }

        return seleccionados;
    }

    /* ==================================================================
     * CARGA DE LA PLANTILLA
     * ================================================================== */

    private void actualizarPlantilla() {
        List<RegistroTurno> seleccionados = filtrarRegistros();

        if (seleccionados.isEmpty()) {
            limpiarPlantilla();
            txtObservaciones.setText(
                    "NO HAY DATOS PARA LA FECHA Y EL TURNO SELECCIONADOS.");
            return;
        }

        txtNombre.setText(construirNombres(seleccionados));
        txtPrecioG90.setText(resumirPrecio(
                seleccionados, "PRECIO_G90_GENERAL"));
        txtPrecioB5.setText(resumirPrecio(
                seleccionados, "PRECIO_B5_GENERAL"));

        cargarHorometros(seleccionados);
        cargarLubricantes(seleccionados);

        List<MovimientoCliente> pagos = obtenerMovimientosClientes(
                seleccionados, true);
        List<MovimientoCliente> deudas = obtenerMovimientosClientes(
                seleccionados, false);

        cargarPagosYDeudas(seleccionados, pagos, deudas);

        List<FilaVenta> ventasG90 = obtenerFilasVenta(seleccionados, "G90");
        List<FilaVenta> ventasB5 = obtenerFilasVenta(seleccionados, "B5");
        cargarVentas(seleccionados, ventasG90, ventasB5);

        List<FilaKristalina> kristalina = obtenerFilasKristalina(seleccionados);
        cargarKristalina(seleccionados, kristalina);
        cargarAjustesYCierre(seleccionados);
        cargarObservaciones(
                seleccionados, pagos, deudas,
                ventasG90, ventasB5, kristalina);
    }

    private void cargarHorometros(List<RegistroTurno> seleccionados) {
        String[] bloques = {
                "BLOQUE1_G90",
                "BLOQUE2_PETROLEO_S1_L1",
                "BLOQUE3_PETROLEO_S1_L2",
                "BLOQUE4_G90",
                "BLOQUE5_G90_S2_L1",
                "BLOQUE6_PETROLEO_S2_L2"
        };

        for (int i = 0; i < bloques.length; i++) {
            txtHorometroInicio[i].setText(primerValor(
                    seleccionados, "HOROMETROS", bloques[i] + "_INICIO"));
            txtHorometroFinal[i].setText(ultimoValor(
                    seleccionados, "HOROMETROS", bloques[i] + "_FINAL"));
            txtHorometroGalones[i].setText(formatearCantidad(sumar(
                    seleccionados, "HOROMETROS", bloques[i] + "_GALONES")));
        }

        lblGalonesTotalG90.setText(formatearCantidad(sumar(
                seleccionados, "HOROMETROS", "GALONES_TOTAL_G90")));
        lblGalonesTotalB5.setText(formatearCantidad(sumar(
                seleccionados, "HOROMETROS", "GALONES_TOTAL_B5")));
    }

    private void cargarLubricantes(List<RegistroTurno> seleccionados) {
        String[] productos = {"STIHL", "MOBIL", "HUSQVARNA", "SHELL"};

        for (int i = 0; i < productos.length; i++) {
            String producto = productos[i];
            BigDecimal vendido = sumar(
                    seleccionados, "LUBRICANTES", producto + "_VENDIDO");
            BigDecimal ingresos = sumar(
                    seleccionados, "LUBRICANTES", producto + "_INGRESOS");
            BigDecimal totalProducto = BigDecimal.ZERO;

            for (RegistroTurno registro : seleccionados) {
                BigDecimal cantidad = decimal(registro.get(
                        "LUBRICANTES", producto + "_VENDIDO"));
                BigDecimal precio = decimal(registro.get(
                        "LUBRICANTES", producto + "_PRECIO_UNITARIO"));
                totalProducto = totalProducto.add(cantidad.multiply(precio));
            }

            txtLubricanteVendido[i].setText(
                    cantidadVaciaSiCero(vendido));
            txtLubricanteQuedan[i].setText(ultimoValor(
                    seleccionados, "LUBRICANTES", producto + "_QUEDAN"));
            txtLubricanteIngresos[i].setText(
                    cantidadVaciaSiCero(ingresos));
            txtLubricanteTotal[i].setText(
                    montoVacioSiCero(totalProducto));
        }
    }

    private void cargarPagosYDeudas(
            List<RegistroTurno> seleccionados,
            List<MovimientoCliente> pagos,
            List<MovimientoCliente> deudas) {

        limpiarCampos(txtPagoClienteNombre);
        limpiarCampos(txtPagoClienteMonto);
        limpiarCampos(txtClienteDebeNombre);
        limpiarCampos(txtClienteDebeMonto);

        for (int i = 0; i < Math.min(6, pagos.size()); i++) {
            txtPagoClienteNombre[i].setText(pagos.get(i).nombre);
            txtPagoClienteMonto[i].setText(pagos.get(i).monto);
        }

        for (int i = 0; i < Math.min(6, deudas.size()); i++) {
            txtClienteDebeNombre[i].setText(deudas.get(i).nombre);
            txtClienteDebeMonto[i].setText(deudas.get(i).monto);
        }

        BigDecimal totalPagos = sumar(
                seleccionados, "PAGOS_Y_DEUDAS", "PAGOS_CLIENTES_TOTAL");
        BigDecimal totalDeudas = sumar(
                seleccionados, "PAGOS_Y_DEUDAS", "CLIENTES_DEBEN_TOTAL");
        BigDecimal yape = sumar(
                seleccionados, "PAGOS_Y_DEUDAS", "YAPE_TRANSFERENCIA");
        BigDecimal efectivo = sumar(
                seleccionados, "AJUSTES_Y_CIERRE",
                "EFECTIVO_ENTREGADO_DURANTE_TURNO");

        if (efectivo.compareTo(BigDecimal.ZERO) == 0) {
            efectivo = sumar(
                    seleccionados,
                    "PAGOS_Y_DEUDAS",
                    "EFECTIVO_ENTREGADO_CABECERA");
        }

        txtYapeTransferencia.setText(formatearMonto(yape));
        txtEfectivoEntregado.setText(montoVacioSiCero(efectivo));
        lblTotalPagosClientes.setText(formatearMonto(totalPagos));
        lblTotalClientesDeuda.setText(formatearMonto(totalDeudas));
    }

    private List<MovimientoCliente> obtenerMovimientosClientes(
            List<RegistroTurno> seleccionados,
            boolean pagos) {

        List<MovimientoCliente> movimientos =
                new ArrayList<MovimientoCliente>();
        String prefijo = pagos ? "PAGO_CLIENTE_" : "CLIENTE_DEBE_";

        for (RegistroTurno registro : seleccionados) {
            for (int fila = 1; fila <= 6; fila++) {
                String nombre = registro.get(
                        "PAGOS_Y_DEUDAS", prefijo + fila + "_NOMBRE");
                String monto = registro.get(
                        "PAGOS_Y_DEUDAS", prefijo + fila + "_MONTO");

                if (!nombre.isEmpty() || !monto.isEmpty()) {
                    movimientos.add(new MovimientoCliente(
                            nombre, monto, horaRegistro(registro)));
                }
            }
        }

        return movimientos;
    }

    private void cargarVentas(
            List<RegistroTurno> seleccionados,
            List<FilaVenta> ventasG90,
            List<FilaVenta> ventasB5) {

        limpiarMatriz(txtVentaG90);
        limpiarMatriz(txtVentaB5);
        copiarFilasVenta(ventasG90, txtVentaG90);
        copiarFilasVenta(ventasB5, txtVentaB5);

        BigDecimal solesG90 = sumar(
                seleccionados, "VENTAS_COMBUSTIBLE_G90", "TOTAL_SOLES_G90");
        BigDecimal solesB5 = sumar(
                seleccionados, "VENTAS_COMBUSTIBLE_B5", "TOTAL_SOLES_B5");
        BigDecimal totalCombustibles = sumar(
                seleccionados, "VENTAS_COMBUSTIBLE_B5",
                "TOTAL_GENERAL_COMBUSTIBLES");

        lblSolesG90.setText(formatearMonto(solesG90));
        lblSolesB5.setText(formatearMonto(solesB5));
        lblTotalGeneralCombustibles.setText(
                formatearMonto(totalCombustibles));
    }

    private List<FilaVenta> obtenerFilasVenta(
            List<RegistroTurno> seleccionados,
            String combustible) {

        List<FilaVenta> filas = new ArrayList<FilaVenta>();
        String seccion = "G90".equals(combustible)
                ? "VENTAS_COMBUSTIBLE_G90"
                : "VENTAS_COMBUSTIBLE_B5";

        for (RegistroTurno registro : seleccionados) {
            for (int fila = 1; fila <= 9; fila++) {
                String prefijo = combustible + "_FILA_" + fila;
                String galones = registro.get(
                        seccion, prefijo + "_GALONES");
                String precio = registro.get(
                        seccion, prefijo + "_PRECIO");
                String total = registro.get(
                        seccion, prefijo + "_TOTAL");

                if (!galones.isEmpty() || !precio.isEmpty() || !total.isEmpty()) {
                    filas.add(new FilaVenta(
                            galones, precio, total, horaRegistro(registro)));
                }
            }
        }

        return filas;
    }

    private void copiarFilasVenta(
            List<FilaVenta> filas,
            JTextField[][] destino) {

        for (int i = 0; i < Math.min(destino.length, filas.size()); i++) {
            FilaVenta fila = filas.get(i);
            destino[i][0].setText(fila.galones);
            destino[i][1].setText(fila.precio);
            destino[i][2].setText(
                    fila.total.isEmpty()
                            ? ""
                            : formatearMonto(decimal(fila.total)));
        }
    }

    private void cargarKristalina(
            List<RegistroTurno> seleccionados,
            List<FilaKristalina> filas) {

        limpiarCampos(txtKristalinaDetalle);
        limpiarCampos(txtKristalinaPago);
        limpiarCampos(txtKristalinaDebe);

        for (int i = 0; i < Math.min(4, filas.size()); i++) {
            txtKristalinaDetalle[i].setText(filas.get(i).detalle);
            txtKristalinaPago[i].setText(filas.get(i).pago);
            txtKristalinaDebe[i].setText(filas.get(i).debe);
        }

        BigDecimal efectivoFinal = sumar(
                seleccionados, "KRISTALINA", "EFECTIVO_ENTREGADO_FINAL");
        txtEfectivoEntregadoFinal.setText(
                montoVacioSiCero(efectivoFinal));
    }

    private List<FilaKristalina> obtenerFilasKristalina(
            List<RegistroTurno> seleccionados) {

        List<FilaKristalina> filas = new ArrayList<FilaKristalina>();

        for (RegistroTurno registro : seleccionados) {
            for (int fila = 1; fila <= 4; fila++) {
                String detalle = registro.get(
                        "KRISTALINA", "KRISTALINA_" + fila + "_DETALLE");
                String pago = registro.get(
                        "KRISTALINA", "KRISTALINA_" + fila + "_PAGO");
                String debe = registro.get(
                        "KRISTALINA", "KRISTALINA_" + fila + "_DEBE");

                if (!detalle.isEmpty() || !pago.isEmpty() || !debe.isEmpty()) {
                    filas.add(new FilaKristalina(
                            detalle, pago, debe, horaRegistro(registro)));
                }
            }
        }

        return filas;
    }

    private void cargarAjustesYCierre(List<RegistroTurno> seleccionados) {
        BigDecimal totalCombustibles = sumar(
                seleccionados, "VENTAS_COMBUSTIBLE_B5",
                "TOTAL_GENERAL_COMBUSTIBLES");
        BigDecimal pagosClientes = sumar(
                seleccionados, "PAGOS_Y_DEUDAS", "PAGOS_CLIENTES_TOTAL");
        BigDecimal yape = sumar(
                seleccionados, "PAGOS_Y_DEUDAS", "YAPE_TRANSFERENCIA");
        BigDecimal efectivoDurante = sumar(
                seleccionados, "AJUSTES_Y_CIERRE",
                "EFECTIVO_ENTREGADO_DURANTE_TURNO");
        BigDecimal clientesDeben = sumar(
                seleccionados, "PAGOS_Y_DEUDAS", "CLIENTES_DEBEN_TOTAL");
        BigDecimal lubricantes = sumar(
                seleccionados, "LUBRICANTES", "TOTAL_LUBRICANTES_SOLES");
        BigDecimal totalEnTurno = sumar(
                seleccionados, "AJUSTES_Y_CIERRE", "TOTAL_EN_TURNO");
        BigDecimal efectivoFinal = sumar(
                seleccionados, "KRISTALINA", "EFECTIVO_ENTREGADO_FINAL");

        txtAjusteTotalSolesSuma.setText(formatearMonto(totalCombustibles));
        txtAjustePagosClientesSuma.setText(formatearMonto(pagosClientes));
        txtAjusteYapeTransferenciaSuma.setText(formatearMonto(yape));
        txtAjusteEfectivoEntregadoSuma.setText(
                montoVacioSiCero(efectivoDurante));
        txtAjusteClientesDebenSuma.setText(formatearMonto(clientesDeben));
        txtAjusteLubricantesSuma.setText(formatearMonto(lubricantes));
        lblTotalEnTurno.setText(formatearMonto(totalEnTurno));

        mostrarDiferencia(
                seleccionados, totalEnTurno, efectivoFinal);
    }

    private void mostrarDiferencia(
            List<RegistroTurno> seleccionados,
            BigDecimal totalEnTurno,
            BigDecimal efectivoFinal) {

        boolean existeEfectivoFinal = false;

        for (RegistroTurno registro : seleccionados) {
            if (!registro.get(
                    "KRISTALINA", "EFECTIVO_ENTREGADO_FINAL").isEmpty()) {
                existeEfectivoFinal = true;
                break;
            }
        }

        if (!existeEfectivoFinal) {
            txtAjusteDiferenciaSuma.setText("INCOMPLETO");
            txtAjusteDiferenciaSuma.setForeground(new Color(184, 101, 0));
            return;
        }

        BigDecimal diferencia = totalEnTurno
                .subtract(efectivoFinal)
                .setScale(2, RoundingMode.HALF_UP);

        if (diferencia.compareTo(BigDecimal.ZERO) > 0) {
            txtAjusteDiferenciaSuma.setText(
                    "FALTA S/ " + formatearMonto(diferencia));
            txtAjusteDiferenciaSuma.setForeground(COLOR_RED);
        } else if (diferencia.compareTo(BigDecimal.ZERO) < 0) {
            txtAjusteDiferenciaSuma.setText(
                    "SOBRA S/ " + formatearMonto(diferencia.abs()));
            txtAjusteDiferenciaSuma.setForeground(new Color(0, 128, 0));
        } else {
            txtAjusteDiferenciaSuma.setText("CUADRA");
            txtAjusteDiferenciaSuma.setForeground(new Color(0, 105, 55));
        }
    }

    private void cargarObservaciones(
            List<RegistroTurno> seleccionados,
            List<MovimientoCliente> pagos,
            List<MovimientoCliente> deudas,
            List<FilaVenta> ventasG90,
            List<FilaVenta> ventasB5,
            List<FilaKristalina> kristalina) {

        StringBuilder texto = new StringBuilder();
        texto.append("OBSERVACIONES:");

        if (seleccionados.size() > 1) {
            texto.append("\nREPORTE CONSOLIDADO DE ")
                    .append(seleccionados.size())
                    .append(" CORTES DEL MISMO TURNO.");
        }

        int numero = 1;

        for (RegistroTurno registro : seleccionados) {
            String observacion = registro.get("OBSERVACIONES", "TEXTO");

            if (!observacion.isEmpty()) {
                texto.append("\n\n")
                        .append("REGISTRO ")
                        .append(numero)
                        .append(" - ")
                        .append(horaRegistro(registro))
                        .append(" - ")
                        .append(registro.nombre)
                        .append(":\n")
                        .append(observacion);
            }

            numero++;
        }

        agregarMovimientosAdicionales(
                texto, "PAGOS DE CLIENTES ADICIONALES", pagos);
        agregarMovimientosAdicionales(
                texto, "CLIENTES QUE DEBEN ADICIONALES", deudas);
        agregarVentasAdicionales(texto, "G90", ventasG90);
        agregarVentasAdicionales(texto, "B-5", ventasB5);
        agregarKristalinaAdicional(texto, kristalina);

        txtObservaciones.setText(texto.toString());
        txtObservaciones.setCaretPosition(0);
    }

    private void agregarMovimientosAdicionales(
            StringBuilder texto,
            String titulo,
            List<MovimientoCliente> movimientos) {

        if (movimientos.size() <= 6) {
            return;
        }

        texto.append("\n\n").append(titulo).append(":");

        for (int i = 6; i < movimientos.size(); i++) {
            MovimientoCliente movimiento = movimientos.get(i);
            texto.append("\n- ")
                    .append(movimiento.hora)
                    .append(" | ")
                    .append(movimiento.nombre)
                    .append(" | S/ ")
                    .append(movimiento.monto);
        }
    }

    private void agregarVentasAdicionales(
            StringBuilder texto,
            String combustible,
            List<FilaVenta> ventas) {

        if (ventas.size() <= 9) {
            return;
        }

        texto.append("\n\nVENTAS ")
                .append(combustible)
                .append(" ADICIONALES:");

        for (int i = 9; i < ventas.size(); i++) {
            FilaVenta venta = ventas.get(i);
            texto.append("\n- ")
                    .append(venta.hora)
                    .append(" | ")
                    .append(venta.galones)
                    .append(" gal. x S/ ")
                    .append(venta.precio)
                    .append(" = S/ ")
                    .append(venta.total);
        }
    }

    private void agregarKristalinaAdicional(
            StringBuilder texto,
            List<FilaKristalina> filas) {

        if (filas.size() <= 4) {
            return;
        }

        texto.append("\n\nKRISTALINA ADICIONAL:");

        for (int i = 4; i < filas.size(); i++) {
            FilaKristalina fila = filas.get(i);
            texto.append("\n- ")
                    .append(fila.hora)
                    .append(" | ")
                    .append(fila.detalle)
                    .append(" | PAGO S/ ")
                    .append(fila.pago)
                    .append(" | DEBE S/ ")
                    .append(fila.debe);
        }
    }

    /* ==================================================================
     * CÁLCULOS, FORMATO Y LIMPIEZA
     * ================================================================== */

    private BigDecimal sumar(
            List<RegistroTurno> seleccionados,
            String seccion,
            String clave) {

        BigDecimal total = BigDecimal.ZERO;

        for (RegistroTurno registro : seleccionados) {
            total = total.add(decimal(registro.get(seccion, clave)));
        }

        return total;
    }

    private String construirNombres(List<RegistroTurno> seleccionados) {
        Set<String> nombres = new LinkedHashSet<String>();

        for (RegistroTurno registro : seleccionados) {
            if (!registro.nombre.isEmpty()) {
                nombres.add(registro.nombre);
            }
        }

        StringBuilder texto = new StringBuilder();

        for (String nombre : nombres) {
            if (texto.length() > 0) {
                texto.append(" / ");
            }
            texto.append(nombre);
        }

        return texto.toString();
    }

    private String resumirPrecio(
            List<RegistroTurno> seleccionados,
            String clave) {

        Set<String> precios = new LinkedHashSet<String>();

        for (RegistroTurno registro : seleccionados) {
            String precio = registro.get("DATOS_GENERALES", clave);

            if (precio.isEmpty() && clave.endsWith("_GENERAL")) {
                precio = registro.get(
                        "DATOS_GENERALES",
                        clave.substring(0, clave.length() - "_GENERAL".length()));
            }

            if (!precio.isEmpty()) {
                precios.add(precio);
            }
        }

        if (precios.isEmpty()) {
            return "";
        }

        if (precios.size() == 1) {
            return precios.iterator().next();
        }

        return "VARIOS";
    }

    private String primerValor(
            List<RegistroTurno> seleccionados,
            String seccion,
            String clave) {

        for (RegistroTurno registro : seleccionados) {
            String valor = registro.get(seccion, clave);
            if (!valor.isEmpty()) {
                return valor;
            }
        }

        return "";
    }

    private String ultimoValor(
            List<RegistroTurno> seleccionados,
            String seccion,
            String clave) {

        for (int i = seleccionados.size() - 1; i >= 0; i--) {
            String valor = seleccionados.get(i).get(seccion, clave);
            if (!valor.isEmpty()) {
                return valor;
            }
        }

        return "";
    }

    private BigDecimal decimal(String texto) {
        if (texto == null) {
            return BigDecimal.ZERO;
        }

        String valor = texto.trim()
                .toUpperCase()
                .replace("S/.", "")
                .replace("S/", "")
                .replace(" ", "");

        if (valor.isEmpty()
                || "-".equals(valor)
                || ".".equals(valor)
                || ",".equals(valor)) {
            return BigDecimal.ZERO;
        }

        if (valor.contains(".") && valor.contains(",")) {
            int ultimoPunto = valor.lastIndexOf('.');
            int ultimaComa = valor.lastIndexOf(',');

            if (ultimaComa > ultimoPunto) {
                valor = valor.replace(".", "").replace(',', '.');
            } else {
                valor = valor.replace(",", "");
            }
        } else {
            valor = valor.replace(',', '.');
        }

        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private String formatearMonto(BigDecimal valor) {
        if (valor == null) {
            valor = BigDecimal.ZERO;
        }
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String formatearCantidad(BigDecimal valor) {
        if (valor == null) {
            valor = BigDecimal.ZERO;
        }
        return valor.setScale(3, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
    }

    private String montoVacioSiCero(BigDecimal valor) {
        return valor == null || valor.compareTo(BigDecimal.ZERO) == 0
                ? "" : formatearMonto(valor);
    }

    private String cantidadVaciaSiCero(BigDecimal valor) {
        return valor == null || valor.compareTo(BigDecimal.ZERO) == 0
                ? "" : formatearCantidad(valor);
    }

    private void limpiarCampos(JTextField[] campos) {
        for (JTextField campo : campos) {
            if (campo != null) {
                campo.setText("");
            }
        }
    }

    private void limpiarMatriz(JTextField[][] campos) {
        for (JTextField[] fila : campos) {
            limpiarCampos(fila);
        }
    }

    private void limpiarPlantilla() {
        if (txtNombre == null) {
            return;
        }

        txtNombre.setText("");
        txtPrecioG90.setText("");
        txtPrecioB5.setText("");
        limpiarCampos(txtHorometroInicio);
        limpiarCampos(txtHorometroFinal);
        limpiarCampos(txtHorometroGalones);
        limpiarCampos(txtLubricanteVendido);
        limpiarCampos(txtLubricanteQuedan);
        limpiarCampos(txtLubricanteIngresos);
        limpiarCampos(txtLubricanteTotal);
        limpiarCampos(txtPagoClienteNombre);
        limpiarCampos(txtPagoClienteMonto);
        limpiarCampos(txtClienteDebeNombre);
        limpiarCampos(txtClienteDebeMonto);
        limpiarMatriz(txtVentaG90);
        limpiarMatriz(txtVentaB5);
        limpiarCampos(txtKristalinaDetalle);
        limpiarCampos(txtKristalinaPago);
        limpiarCampos(txtKristalinaDebe);

        lblGalonesTotalG90.setText("0");
        lblGalonesTotalB5.setText("0");
        txtYapeTransferencia.setText("0.00");
        txtEfectivoEntregado.setText("");
        lblTotalPagosClientes.setText("0.00");
        lblTotalClientesDeuda.setText("0.00");
        lblSolesG90.setText("0.00");
        lblSolesB5.setText("0.00");
        lblTotalGeneralCombustibles.setText("0.00");
        txtAjusteTotalSolesSuma.setText("0.00");
        txtAjustePagosClientesSuma.setText("0.00");
        txtAjusteYapeTransferenciaSuma.setText("0.00");
        txtAjusteEfectivoEntregadoSuma.setText("");
        txtAjusteClientesDebenSuma.setText("0.00");
        txtAjusteLubricantesSuma.setText("0.00");
        txtAjusteDiferenciaSuma.setText("SIN DATOS");
        txtAjusteDiferenciaSuma.setForeground(Color.DARK_GRAY);
        lblTotalEnTurno.setText("0.00");
        txtEfectivoEntregadoFinal.setText("");
        txtObservaciones.setText("SIN DATOS PARA MOSTRAR.");
    }

    private LocalDate obtenerFechaSeleccionada() {
        if (cmbFecha == null || cmbFecha.getSelectedItem() == null) {
            return null;
        }

        try {
            return LocalDate.parse(
                    cmbFecha.getSelectedItem().toString(), FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String obtenerTurnoSeleccionado() {
        if (cmbTurno == null || cmbTurno.getSelectedItem() == null) {
            return "";
        }

        String etiqueta = cmbTurno.getSelectedItem().toString();
        String turno = turnoPorEtiqueta.get(etiqueta);
        return turno == null ? "" : turno;
    }

    private String horaRegistro(RegistroTurno registro) {
        return registro.fechaHoraReal == null
                ? "--:--"
                : registro.fechaHoraReal.toLocalTime().format(FORMATO_HORA);
    }

    private LocalDateTime fechaHoraParaOrdenar(RegistroTurno registro) {
        return registro.fechaHoraReal == null
                ? registro.fechaOperativa.atStartOfDay()
                : registro.fechaHoraReal;
    }

    private static String desescaparValorTxt(String texto) {
        StringBuilder resultado = new StringBuilder();

        for (int i = 0; i < texto.length(); i++) {
            char actual = texto.charAt(i);

            if (actual != '\\' || i + 1 >= texto.length()) {
                resultado.append(actual);
                continue;
            }

            char siguiente = texto.charAt(i + 1);

            if (siguiente == 'n') {
                resultado.append('\n');
                i++;
            } else if (siguiente == '\\') {
                resultado.append('\\');
                i++;
            } else {
                resultado.append(actual);
            }
        }

        return resultado.toString();
    }

    private Path obtenerArchivoTurnos() {
        return Paths.get(
                System.getProperty("user.dir"),
                "datos",
                "turnos.txt").toAbsolutePath().normalize();
    }

    /* ==================================================================
     * OBJETOS SIMPLES DEL REPORTE
     * ================================================================== */

    private static final class MovimientoCliente {
        private final String nombre;
        private final String monto;
        private final String hora;

        private MovimientoCliente(String nombre, String monto, String hora) {
            this.nombre = nombre;
            this.monto = monto;
            this.hora = hora;
        }
    }

    private static final class FilaVenta {
        private final String galones;
        private final String precio;
        private final String total;
        private final String hora;

        private FilaVenta(
                String galones, String precio, String total, String hora) {
            this.galones = galones;
            this.precio = precio;
            this.total = total;
            this.hora = hora;
        }
    }

    private static final class FilaKristalina {
        private final String detalle;
        private final String pago;
        private final String debe;
        private final String hora;

        private FilaKristalina(
                String detalle, String pago, String debe, String hora) {
            this.detalle = detalle;
            this.pago = pago;
            this.debe = debe;
            this.hora = hora;
        }
    }

    private static final class RegistroTurno {
        private final Map<String, String> valores =
                new LinkedHashMap<String, String>();

        private String nombre = "";
        private String turno = "";
        private LocalDate fechaOperativa;
        private LocalDateTime fechaHoraReal;

        private void agregar(
                String seccion,
                String clave,
                String valor) {

            valores.put(clave, valor);

            if (seccion != null && !seccion.isEmpty()) {
                valores.put(seccion + "." + clave, valor);
            }
        }

        private String get(String seccion, String clave) {
            String valor = valores.get(seccion + "." + clave);
            if (valor == null) {
                valor = valores.get(clave);
            }
            return valor == null ? "" : valor.trim();
        }

        private void completarDatosPrincipales() {
            nombre = get("DATOS_GENERALES", "NOMBRE");
            turno = get("DATOS_GENERALES", "TURNO")
                    .toUpperCase().trim();

            try {
                fechaOperativa = LocalDate.parse(
                        get("DATOS_GENERALES", "FECHA_OPERATIVA"),
                        FORMATO_FECHA);
            } catch (DateTimeParseException e) {
                fechaOperativa = null;
            }

            try {
                fechaHoraReal = LocalDateTime.parse(
                        get("DATOS_GENERALES", "FECHA_HORA_REAL"),
                        FORMATO_FECHA_HORA);
            } catch (DateTimeParseException e) {
                fechaHoraReal = null;
            }
        }

        private boolean esValido() {
            return fechaOperativa != null && !turno.isEmpty();
        }
    }
}