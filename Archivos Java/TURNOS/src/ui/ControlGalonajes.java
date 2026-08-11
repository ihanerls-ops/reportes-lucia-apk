package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Control independiente de galonajes de los tanques.
 *
 * Lee la conversion CM -> galones directamente desde:
 *     datos/tabla_A4 FULL.xlsx
 *
 * Guarda el historial solamente en:
 *     datos/registros_galonajes.txt
 *
 * No depende de GrifoTurnoApp ni de datos/turnos.txt.
 * La interfaz usa Swing normal y setBounds directos para poder editarla
 * manualmente desde Eclipse WindowBuilder.
 */
public class ControlGalonajes extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String NOMBRE_EXCEL = "tabla_A4 FULL.xlsx";
    private static final String NOMBRE_HISTORIAL = "registros_galonajes.txt";
    private static final String CABECERA_HISTORIAL =
            "FECHA | HORA | TURNO | GASOLINA | PETROLEO";

    private static final BigDecimal FONDO_NO_UTILIZABLE =
            new BigDecimal("312");
    private static final BigDecimal PASO_CM = new BigDecimal("0.5");
    private static final BigDecimal CM_MINIMO = new BigDecimal("0.0");
    private static final BigDecimal CM_MAXIMO = new BigDecimal("216.0");

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final Color COLOR_FONDO = new Color(243, 248, 251);
    private static final Color COLOR_AZUL = new Color(47, 84, 124);
    private static final Color COLOR_AZUL_CLARO = new Color(226, 239, 249);
    private static final Color COLOR_VERDE = new Color(83, 157, 126);
    private static final Color COLOR_VERDE_CLARO = new Color(229, 244, 235);
    private static final Color COLOR_DURAZNO = new Color(241, 166, 112);
    private static final Color COLOR_DURAZNO_CLARO = new Color(253, 233, 219);
    private static final Color COLOR_LILA = new Color(122, 91, 161);
    private static final Color COLOR_LILA_CLARO = new Color(239, 231, 247);
    private static final Color COLOR_GRIS_CLARO = new Color(242, 245, 247);
    private static final Color COLOR_TEXTO = new Color(35, 48, 58);
    private static final Color COLOR_BORDE = new Color(120, 139, 151);
    private static final Color COLOR_BORDE_TURNO_DIA =
            new Color(245, 158, 11);
    private static final Color COLOR_FONDO_TURNO_DIA =
            new Color(255, 251, 235);

    private static final Border BORDE_CELDA =
            BorderFactory.createLineBorder(COLOR_BORDE, 1);

    private JPanel contentPane;
    private JTextField txtFecha;
    private JTextField txtHora;
    private JComboBox<String> cmbTurno;
    private JTextField txtCmGasolina;
    private JTextField txtCmPetroleo;
    private JLabel lblGalonesGasolina;
    private JLabel lblGalonesPetroleo;
    private JLabel lblActualGasolina;
    private JLabel lblActualPetroleo;
    private JLabel lblEstadoFormulario;
    private JLabel lblEstadoExcel;
    private JLabel lblEstadoHistorial;
    private JLabel lblCantidadRegistros;
    private JComboBox<String> cmbFiltroTurno;
    private JButton btnRegistrar;
    private JButton btnEditar;
    private JButton btnCancelarEdicion;
    private JButton btnActualizar;
    private JTable tablaRegistros;
    private DefaultTableModel modeloRegistros;

    private final Map<BigDecimal, BigDecimal> tablaConversion =
            new TreeMap<BigDecimal, BigDecimal>();
    private final List<RegistroGalonaje> registros =
            new ArrayList<RegistroGalonaje>();
    private final List<RegistroGalonaje> registrosMostrados =
            new ArrayList<RegistroGalonaje>();

    private boolean modoEdicion;
    private RegistroGalonaje registroOriginal;
    private Timer reloj;

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    ControlGalonajes frame = new ControlGalonajes();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public ControlGalonajes() {
        setTitle("Estaciones Lucia S.A.C. - Control de galonajes");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(0, 0, 1366, 728);
        setMinimumSize(new Dimension(1150, 680));

        contentPane = new JPanel();
        contentPane.setBackground(COLOR_FONDO);
        contentPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        /* ==============================================================
         * CABECERA
         * ============================================================== */
        JPanel panelCabecera = new JPanel();
        panelCabecera.setBackground(Color.WHITE);
        panelCabecera.setBorder(BorderFactory.createLineBorder(
                new Color(184, 207, 219), 1));
        panelCabecera.setBounds(18, 10, 1312, 72);
        panelCabecera.setLayout(null);
        contentPane.add(panelCabecera);

        JLabel lblTitulo = new JLabel(
                "CONTROL DE GALONAJES",
                SwingConstants.CENTER
        );
        lblTitulo.setForeground(COLOR_AZUL);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 27));
        lblTitulo.setBounds(20, 7, 570, 34);
        panelCabecera.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(
                "MEDICIÓN INDEPENDIENTE DE LOS TANQUES",
                SwingConstants.CENTER
        );
        lblSubtitulo.setForeground(new Color(77, 91, 102));
        lblSubtitulo.setFont(new Font("Arial", Font.BOLD, 13));
        lblSubtitulo.setBounds(20, 42, 570, 21);
        panelCabecera.add(lblSubtitulo);

        lblEstadoExcel = new JLabel(
                "CARGANDO TABLA DE CONVERSIÓN...",
                SwingConstants.CENTER
        );
        lblEstadoExcel.setOpaque(true);
        lblEstadoExcel.setBackground(COLOR_AZUL_CLARO);
        lblEstadoExcel.setForeground(COLOR_TEXTO);
        lblEstadoExcel.setFont(new Font("Arial", Font.BOLD, 13));
        lblEstadoExcel.setBorder(BORDE_CELDA);
        lblEstadoExcel.setBounds(620, 11, 420, 48);
        panelCabecera.add(lblEstadoExcel);

        btnActualizar = new JButton("ACTUALIZAR ARCHIVOS");
        btnActualizar.setBackground(new Color(91, 139, 174));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFont(new Font("Arial", Font.BOLD, 15));
        btnActualizar.setFocusPainted(false);
        btnActualizar.setBorder(BorderFactory.createLineBorder(
                new Color(63, 107, 141), 2));
        btnActualizar.setBounds(1060, 11, 232, 48);
        panelCabecera.add(btnActualizar);

        /* ==============================================================
         * PANEL DE REGISTRO
         * ============================================================== */
        JPanel panelRegistro = new JPanel();
        panelRegistro.setBackground(Color.WHITE);
        panelRegistro.setBorder(BORDE_CELDA);
        panelRegistro.setBounds(18, 94, 448, 535);
        panelRegistro.setLayout(null);
        contentPane.add(panelRegistro);

        JLabel lblTituloRegistro = new JLabel(
                "INGRESAR MEDICIÓN",
                SwingConstants.CENTER
        );
        lblTituloRegistro.setOpaque(true);
        lblTituloRegistro.setBackground(COLOR_AZUL);
        lblTituloRegistro.setForeground(Color.WHITE);
        lblTituloRegistro.setFont(new Font("Arial", Font.BOLD, 18));
        lblTituloRegistro.setBorder(BORDE_CELDA);
        lblTituloRegistro.setBounds(0, 0, 446, 38);
        panelRegistro.add(lblTituloRegistro);

        JLabel lblFecha = new JLabel("FECHA", SwingConstants.CENTER);
        lblFecha.setOpaque(true);
        lblFecha.setBackground(COLOR_GRIS_CLARO);
        lblFecha.setFont(new Font("Arial", Font.BOLD, 13));
        lblFecha.setBorder(BORDE_CELDA);
        lblFecha.setBounds(14, 50, 128, 25);
        panelRegistro.add(lblFecha);

        txtFecha = new JTextField();
        txtFecha.setHorizontalAlignment(SwingConstants.CENTER);
        txtFecha.setFont(new Font("Arial", Font.BOLD, 17));
        txtFecha.setBackground(new Color(247, 249, 250));
        txtFecha.setBorder(BORDE_CELDA);
        txtFecha.setEditable(false);
        txtFecha.setBounds(14, 75, 128, 37);
        panelRegistro.add(txtFecha);

        JLabel lblHora = new JLabel("HORA", SwingConstants.CENTER);
        lblHora.setOpaque(true);
        lblHora.setBackground(COLOR_GRIS_CLARO);
        lblHora.setFont(new Font("Arial", Font.BOLD, 13));
        lblHora.setBorder(BORDE_CELDA);
        lblHora.setBounds(151, 50, 120, 25);
        panelRegistro.add(lblHora);

        txtHora = new JTextField();
        txtHora.setHorizontalAlignment(SwingConstants.CENTER);
        txtHora.setFont(new Font("Arial", Font.BOLD, 17));
        txtHora.setBackground(new Color(247, 249, 250));
        txtHora.setBorder(BORDE_CELDA);
        txtHora.setEditable(false);
        txtHora.setBounds(151, 75, 120, 37);
        panelRegistro.add(txtHora);

        JLabel lblTurno = new JLabel("TURNO", SwingConstants.CENTER);
        lblTurno.setOpaque(true);
        lblTurno.setBackground(COLOR_LILA_CLARO);
        lblTurno.setFont(new Font("Arial", Font.BOLD, 13));
        lblTurno.setBorder(BORDE_CELDA);
        lblTurno.setBounds(280, 50, 151, 25);
        panelRegistro.add(lblTurno);

        cmbTurno = new JComboBox<String>();
        cmbTurno.addItem("DIA");
        cmbTurno.addItem("NOCHE");
        cmbTurno.setFont(new Font("Arial", Font.BOLD, 17));
        cmbTurno.setBackground(Color.WHITE);
        cmbTurno.setEnabled(false);
        cmbTurno.setBounds(280, 75, 151, 37);
        panelRegistro.add(cmbTurno);

        JPanel panelGasolina = new JPanel();
        panelGasolina.setBackground(COLOR_VERDE_CLARO);
        panelGasolina.setBorder(BorderFactory.createLineBorder(
                new Color(121, 162, 105), 2));
        panelGasolina.setBounds(14, 126, 417, 124);
        panelGasolina.setLayout(null);
        panelRegistro.add(panelGasolina);

        JLabel lblTituloGasolina = new JLabel(
                "GASOLINA",
                SwingConstants.CENTER
        );
        lblTituloGasolina.setOpaque(true);
        lblTituloGasolina.setBackground(new Color(144, 180, 96));
        lblTituloGasolina.setForeground(Color.WHITE);
        lblTituloGasolina.setFont(new Font("Arial", Font.BOLD, 17));
        lblTituloGasolina.setBounds(0, 0, 413, 31);
        panelGasolina.add(lblTituloGasolina);

        JLabel lblCmGasolina = new JLabel(
                "CENTÍMETROS",
                SwingConstants.CENTER
        );
        lblCmGasolina.setFont(new Font("Arial", Font.BOLD, 13));
        lblCmGasolina.setBounds(12, 39, 170, 21);
        panelGasolina.add(lblCmGasolina);

        txtCmGasolina = new JTextField();
        txtCmGasolina.setHorizontalAlignment(SwingConstants.CENTER);
        txtCmGasolina.setFont(new Font("Arial", Font.BOLD, 22));
        txtCmGasolina.setBackground(Color.WHITE);
        txtCmGasolina.setBorder(BORDE_CELDA);
        txtCmGasolina.setBounds(12, 62, 170, 46);
        panelGasolina.add(txtCmGasolina);

        JLabel lblTextoGalonesGasolina = new JLabel(
                "GALONES ÚTILES",
                SwingConstants.CENTER
        );
        lblTextoGalonesGasolina.setFont(new Font("Arial", Font.BOLD, 13));
        lblTextoGalonesGasolina.setBounds(194, 39, 207, 21);
        panelGasolina.add(lblTextoGalonesGasolina);

        lblGalonesGasolina = new JLabel("--", SwingConstants.CENTER);
        lblGalonesGasolina.setOpaque(true);
        lblGalonesGasolina.setBackground(Color.WHITE);
        lblGalonesGasolina.setForeground(new Color(46, 108, 70));
        lblGalonesGasolina.setFont(new Font("Arial", Font.BOLD, 23));
        lblGalonesGasolina.setBorder(BORDE_CELDA);
        lblGalonesGasolina.setBounds(194, 62, 207, 46);
        panelGasolina.add(lblGalonesGasolina);

        lblActualGasolina = new JLabel(
                "",
                SwingConstants.CENTER
        );
        lblActualGasolina.setForeground(new Color(69, 91, 74));
        lblActualGasolina.setFont(new Font("Arial", Font.BOLD, 11));
        lblActualGasolina.setBounds(12, 108, 389, 15);
        panelGasolina.add(lblActualGasolina);

        JPanel panelPetroleo = new JPanel();
        panelPetroleo.setBackground(COLOR_DURAZNO_CLARO);
        panelPetroleo.setBorder(BorderFactory.createLineBorder(
                new Color(211, 131, 78), 2));
        panelPetroleo.setBounds(14, 261, 417, 124);
        panelPetroleo.setLayout(null);
        panelRegistro.add(panelPetroleo);

        JLabel lblTituloPetroleo = new JLabel(
                "PETRÓLEO B-5",
                SwingConstants.CENTER
        );
        lblTituloPetroleo.setOpaque(true);
        lblTituloPetroleo.setBackground(COLOR_DURAZNO);
        lblTituloPetroleo.setForeground(COLOR_TEXTO);
        lblTituloPetroleo.setFont(new Font("Arial", Font.BOLD, 17));
        lblTituloPetroleo.setBounds(0, 0, 413, 31);
        panelPetroleo.add(lblTituloPetroleo);

        JLabel lblCmPetroleo = new JLabel(
                "CENTÍMETROS",
                SwingConstants.CENTER
        );
        lblCmPetroleo.setFont(new Font("Arial", Font.BOLD, 13));
        lblCmPetroleo.setBounds(12, 39, 170, 21);
        panelPetroleo.add(lblCmPetroleo);

        txtCmPetroleo = new JTextField();
        txtCmPetroleo.setHorizontalAlignment(SwingConstants.CENTER);
        txtCmPetroleo.setFont(new Font("Arial", Font.BOLD, 22));
        txtCmPetroleo.setBackground(Color.WHITE);
        txtCmPetroleo.setBorder(BORDE_CELDA);
        txtCmPetroleo.setBounds(12, 62, 170, 46);
        panelPetroleo.add(txtCmPetroleo);

        JLabel lblTextoGalonesPetroleo = new JLabel(
                "GALONES ÚTILES",
                SwingConstants.CENTER
        );
        lblTextoGalonesPetroleo.setFont(new Font("Arial", Font.BOLD, 13));
        lblTextoGalonesPetroleo.setBounds(194, 39, 207, 21);
        panelPetroleo.add(lblTextoGalonesPetroleo);

        lblGalonesPetroleo = new JLabel("--", SwingConstants.CENTER);
        lblGalonesPetroleo.setOpaque(true);
        lblGalonesPetroleo.setBackground(Color.WHITE);
        lblGalonesPetroleo.setForeground(new Color(165, 79, 31));
        lblGalonesPetroleo.setFont(new Font("Arial", Font.BOLD, 23));
        lblGalonesPetroleo.setBorder(BORDE_CELDA);
        lblGalonesPetroleo.setBounds(194, 62, 207, 46);
        panelPetroleo.add(lblGalonesPetroleo);

        lblActualPetroleo = new JLabel(
                "",
                SwingConstants.CENTER
        );
        lblActualPetroleo.setForeground(new Color(117, 73, 43));
        lblActualPetroleo.setFont(new Font("Arial", Font.BOLD, 11));
        lblActualPetroleo.setBounds(12, 108, 389, 15);
        panelPetroleo.add(lblActualPetroleo);

        JLabel lblFondo = new JLabel(
                "EL CÁLCULO DESCUENTA 312 GALONES DE FONDO NO UTILIZABLE",
                SwingConstants.CENTER
        );
        lblFondo.setForeground(new Color(94, 74, 42));
        lblFondo.setFont(new Font("Arial", Font.BOLD, 11));
        lblFondo.setBounds(14, 392, 417, 23);
        panelRegistro.add(lblFondo);

        btnRegistrar = new JButton("REGISTRAR GALONAJE");
        btnRegistrar.setBackground(new Color(67, 166, 130));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("Arial", Font.BOLD, 19));
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.setBorder(BorderFactory.createLineBorder(
                new Color(48, 133, 103), 2));
        btnRegistrar.setBounds(14, 419, 417, 57);
        panelRegistro.add(btnRegistrar);

        btnCancelarEdicion = new JButton("CANCELAR EDICIÓN");
        btnCancelarEdicion.setBackground(new Color(134, 145, 154));
        btnCancelarEdicion.setForeground(Color.WHITE);
        btnCancelarEdicion.setFont(new Font("Arial", Font.BOLD, 13));
        btnCancelarEdicion.setFocusPainted(false);
        btnCancelarEdicion.setVisible(false);
        btnCancelarEdicion.setBounds(14, 482, 180, 38);
        panelRegistro.add(btnCancelarEdicion);

        lblEstadoFormulario = new JLabel(
                "INGRESE LOS CENTÍMETROS DEL TANQUE",
                SwingConstants.CENTER
        );
        lblEstadoFormulario.setOpaque(true);
        lblEstadoFormulario.setBackground(COLOR_AZUL_CLARO);
        lblEstadoFormulario.setForeground(COLOR_TEXTO);
        lblEstadoFormulario.setFont(new Font("Arial", Font.BOLD, 12));
        lblEstadoFormulario.setBorder(BORDE_CELDA);
        lblEstadoFormulario.setBounds(202, 482, 229, 38);
        panelRegistro.add(lblEstadoFormulario);

        /* ==============================================================
         * PANEL DEL HISTORIAL
         * ============================================================== */
        JPanel panelHistorial = new JPanel();
        panelHistorial.setBackground(Color.WHITE);
        panelHistorial.setBorder(BORDE_CELDA);
        panelHistorial.setBounds(482, 94, 848, 535);
        panelHistorial.setLayout(null);
        contentPane.add(panelHistorial);

        JLabel lblTituloHistorial = new JLabel(
                "HISTORIAL DE MEDICIONES",
                SwingConstants.CENTER
        );
        lblTituloHistorial.setOpaque(true);
        lblTituloHistorial.setBackground(COLOR_AZUL);
        lblTituloHistorial.setForeground(Color.WHITE);
        lblTituloHistorial.setFont(new Font("Arial", Font.BOLD, 18));
        lblTituloHistorial.setBorder(BORDE_CELDA);
        lblTituloHistorial.setBounds(0, 0, 846, 38);
        panelHistorial.add(lblTituloHistorial);

        JLabel lblFiltro = new JLabel("MOSTRAR", SwingConstants.CENTER);
        lblFiltro.setOpaque(true);
        lblFiltro.setBackground(COLOR_LILA_CLARO);
        lblFiltro.setFont(new Font("Arial", Font.BOLD, 13));
        lblFiltro.setBorder(BORDE_CELDA);
        lblFiltro.setBounds(12, 49, 105, 33);
        panelHistorial.add(lblFiltro);

        cmbFiltroTurno = new JComboBox<String>();
        cmbFiltroTurno.addItem("TODOS");
        cmbFiltroTurno.addItem("DIA");
        cmbFiltroTurno.addItem("NOCHE");
        cmbFiltroTurno.setFont(new Font("Arial", Font.BOLD, 15));
        cmbFiltroTurno.setBackground(Color.WHITE);
        cmbFiltroTurno.setBounds(117, 49, 168, 33);
        panelHistorial.add(cmbFiltroTurno);

        lblCantidadRegistros = new JLabel(
                "0 REGISTROS",
                SwingConstants.CENTER
        );
        lblCantidadRegistros.setOpaque(true);
        lblCantidadRegistros.setBackground(COLOR_VERDE_CLARO);
        lblCantidadRegistros.setFont(new Font("Arial", Font.BOLD, 13));
        lblCantidadRegistros.setBorder(BORDE_CELDA);
        lblCantidadRegistros.setBounds(298, 49, 180, 33);
        panelHistorial.add(lblCantidadRegistros);

        lblEstadoHistorial = new JLabel(
                "datos/" + NOMBRE_HISTORIAL,
                SwingConstants.CENTER
        );
        lblEstadoHistorial.setOpaque(true);
        lblEstadoHistorial.setBackground(COLOR_GRIS_CLARO);
        lblEstadoHistorial.setForeground(new Color(67, 79, 89));
        lblEstadoHistorial.setFont(new Font("Arial", Font.BOLD, 12));
        lblEstadoHistorial.setBorder(BORDE_CELDA);
        lblEstadoHistorial.setBounds(491, 49, 343, 33);
        panelHistorial.add(lblEstadoHistorial);

        modeloRegistros = new DefaultTableModel(
                new Object[][] {},
                new String[] {
                        "FECHA",
                        "HORA",
                        "TURNO",
                        "GASOLINA",
                        "PETRÓLEO"
                }
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaRegistros = new JTable(modeloRegistros);
        tablaRegistros.setFont(new Font("Arial", Font.BOLD, 16));
        tablaRegistros.setForeground(COLOR_TEXTO);
        tablaRegistros.setBackground(Color.WHITE);
        tablaRegistros.setRowHeight(40);
        tablaRegistros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaRegistros.setSelectionBackground(new Color(204, 229, 241));
        tablaRegistros.setSelectionForeground(Color.BLACK);
        tablaRegistros.setGridColor(new Color(182, 194, 202));
        tablaRegistros.setShowGrid(true);
        tablaRegistros.setFillsViewportHeight(true);
        tablaRegistros.setDefaultEditor(Object.class, null);
        tablaRegistros.setDefaultRenderer(Object.class, new RendererHistorial());

        JTableHeader cabeceraTabla = tablaRegistros.getTableHeader();
        cabeceraTabla.setFont(new Font("Arial", Font.BOLD, 14));
        cabeceraTabla.setBackground(new Color(220, 232, 240));
        cabeceraTabla.setForeground(COLOR_TEXTO);
        cabeceraTabla.setReorderingAllowed(false);
        cabeceraTabla.setPreferredSize(new Dimension(0, 36));

        tablaRegistros.getColumnModel().getColumn(0).setPreferredWidth(165);
        tablaRegistros.getColumnModel().getColumn(1).setPreferredWidth(105);
        tablaRegistros.getColumnModel().getColumn(2).setPreferredWidth(130);
        tablaRegistros.getColumnModel().getColumn(3).setPreferredWidth(205);
        tablaRegistros.getColumnModel().getColumn(4).setPreferredWidth(205);

        JScrollPane scrollRegistros = new JScrollPane(tablaRegistros);
        scrollRegistros.setBorder(BORDE_CELDA);
        scrollRegistros.setBounds(12, 94, 822, 372);
        panelHistorial.add(scrollRegistros);

        btnEditar = new JButton("EDITAR SELECCIONADO");
        btnEditar.setBackground(new Color(85, 130, 181));
        btnEditar.setForeground(Color.WHITE);
        btnEditar.setFont(new Font("Arial", Font.BOLD, 15));
        btnEditar.setFocusPainted(false);
        btnEditar.setBorder(BorderFactory.createLineBorder(
                new Color(58, 99, 145), 2));
        btnEditar.setBounds(12, 479, 300, 43);
        panelHistorial.add(btnEditar);

        JLabel lblAyudaEdicion = new JLabel(
                "Seleccione una fila para corregirla",
                SwingConstants.CENTER
        );
        lblAyudaEdicion.setOpaque(true);
        lblAyudaEdicion.setBackground(COLOR_GRIS_CLARO);
        lblAyudaEdicion.setForeground(new Color(72, 84, 93));
        lblAyudaEdicion.setFont(new Font("Arial", Font.BOLD, 13));
        lblAyudaEdicion.setBorder(BORDE_CELDA);
        lblAyudaEdicion.setBounds(326, 479, 508, 43);
        panelHistorial.add(lblAyudaEdicion);

        JLabel lblRuta = new JLabel(
                "ARCHIVOS INDEPENDIENTES: datos/tabla_A4 FULL.xlsx  |  datos/registros_galonajes.txt",
                SwingConstants.CENTER
        );
        lblRuta.setOpaque(true);
        lblRuta.setBackground(Color.WHITE);
        lblRuta.setForeground(new Color(67, 79, 89));
        lblRuta.setFont(new Font("Arial", Font.BOLD, 13));
        lblRuta.setBorder(BORDE_CELDA);
        lblRuta.setBounds(18, 641, 1312, 36);
        contentPane.add(lblRuta);

        /* ==============================================================
         * EVENTOS
         * ============================================================== */
        DocumentListener calculoAutomatico = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarCalculosEnPantalla();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarCalculosEnPantalla();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarCalculosEnPantalla();
            }
        };

        txtCmGasolina.getDocument().addDocumentListener(calculoAutomatico);
        txtCmPetroleo.getDocument().addDocumentListener(calculoAutomatico);

        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarOActualizar();
            }
        });

        btnEditar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarEdicionSeleccionada();
            }
        });

        btnCancelarEdicion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                volverAModoNuevo();
            }
        });

        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                recargarSistema();
            }
        });

        cmbFiltroTurno.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarTablaHistorial();
            }
        });

        setLocationRelativeTo(null);
        actualizarFechaHoraActual();
        iniciarReloj();
        recargarSistema();
    }

    /** Recarga manualmente tanto el Excel como el historial TXT. */
    public void recargarSistema() {
        cargarTablaConversionDesdeExcel();
        cargarHistorialDesdeTxt();
        actualizarCalculosEnPantalla();
    }

    private void iniciarReloj() {
        reloj = new Timer(30000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!modoEdicion) {
                    actualizarFechaHoraActual();
                }
            }
        });
        reloj.start();
    }

    private void actualizarFechaHoraActual() {
        LocalDate fecha = LocalDate.now();
        LocalTime hora = LocalTime.now();

        txtFecha.setText(fecha.format(FORMATO_FECHA));
        txtHora.setText(hora.format(FORMATO_HORA));
        cmbTurno.setSelectedItem(determinarTurno(hora));
    }

    /**
     * Misma regla efectiva del programa Python original:
     * antes de las 14:00 es DIA y desde las 14:00 es NOCHE.
     */
    private static String determinarTurno(LocalTime hora) {
        if (hora == null) {
            return "DIA";
        }
        return hora.compareTo(LocalTime.of(14, 0)) >= 0
                ? "NOCHE"
                : "DIA";
    }

    private void cargarTablaConversionDesdeExcel() {
        Path archivoExcel = obtenerArchivoExcel();
        tablaConversion.clear();

        if (!Files.exists(archivoExcel)) {
            lblEstadoExcel.setText(
                    "NO SE ENCONTRÓ datos/" + NOMBRE_EXCEL
            );
            lblEstadoExcel.setBackground(new Color(255, 225, 211));
            btnRegistrar.setEnabled(false);
            return;
        }

        try {
            tablaConversion.putAll(leerTablaExcel(archivoExcel));
            lblEstadoExcel.setText(
                    "EXCEL CARGADO: " + tablaConversion.size()
                    + " MEDIDAS DE 0.5 CM"
            );
            lblEstadoExcel.setBackground(COLOR_VERDE_CLARO);
            btnRegistrar.setEnabled(true);
        } catch (Exception e) {
            lblEstadoExcel.setText("ERROR AL LEER EL EXCEL");
            lblEstadoExcel.setBackground(new Color(255, 218, 218));
            btnRegistrar.setEnabled(false);
            mostrarErrorGrande(
                    "No se pudo leer " + NOMBRE_EXCEL + ".\n\n"
                    + mensajeSeguro(e)
            );
        }
    }

    private void cargarHistorialDesdeTxt() {
        Path archivoTxt = obtenerArchivoHistorial();
        registros.clear();

        try {
            registros.addAll(leerRegistros(archivoTxt));
            ordenarRegistros(registros);
            cargarTablaHistorial();

            if (Files.exists(archivoTxt)) {
                lblEstadoHistorial.setText(
                        "HISTORIAL CARGADO CORRECTAMENTE"
                );
                lblEstadoHistorial.setBackground(COLOR_VERDE_CLARO);
            } else {
                lblEstadoHistorial.setText(
                        "EL HISTORIAL SE CREARÁ AL REGISTRAR"
                );
                lblEstadoHistorial.setBackground(COLOR_AZUL_CLARO);
            }
        } catch (IOException e) {
            cargarTablaHistorial();
            lblEstadoHistorial.setText("ERROR AL LEER EL HISTORIAL");
            lblEstadoHistorial.setBackground(new Color(255, 218, 218));
            mostrarErrorGrande(
                    "No se pudo leer " + NOMBRE_HISTORIAL + ".\n\n"
                    + mensajeSeguro(e)
            );
        }
    }

    private void cargarTablaHistorial() {
        modeloRegistros.setRowCount(0);
        registrosMostrados.clear();

        Object seleccionado = cmbFiltroTurno.getSelectedItem();
        String filtro = seleccionado == null
                ? "TODOS"
                : seleccionado.toString();

        for (RegistroGalonaje registro : registros) {
            if (!"TODOS".equals(filtro)
                    && !filtro.equals(registro.turno)) {
                continue;
            }

            registrosMostrados.add(registro);
            modeloRegistros.addRow(new Object[] {
                    registro.fecha,
                    registro.hora,
                    registro.turno,
                    mostrarGalones(registro.gasolina),
                    mostrarGalones(registro.petroleo)
            });
        }

        lblCantidadRegistros.setText(
                registrosMostrados.size() + " REGISTROS"
        );
    }

    private void actualizarCalculosEnPantalla() {
        mostrarCalculoCampo(txtCmGasolina, lblGalonesGasolina);
        mostrarCalculoCampo(txtCmPetroleo, lblGalonesPetroleo);
    }

    private void mostrarCalculoCampo(
            JTextField campo,
            JLabel resultado) {

        String texto = campo.getText() == null
                ? ""
                : campo.getText().trim();

        if (texto.isEmpty()) {
            resultado.setText("--");
            resultado.setForeground(COLOR_TEXTO);
            return;
        }

        try {
            BigDecimal cm = validarYNormalizarCm(texto);
            BigDecimal galones = calcularGalonesUtiles(cm);
            resultado.setText(formatearGalones(galones));
            resultado.setForeground(new Color(36, 115, 70));
        } catch (IllegalArgumentException e) {
            resultado.setText("CM NO VÁLIDO");
            resultado.setForeground(new Color(184, 33, 33));
        }
    }

    private void registrarOActualizar() {
        if (tablaConversion.isEmpty()) {
            mostrarErrorGrande(
                    "Primero debe cargar correctamente " + NOMBRE_EXCEL
            );
            return;
        }

        String fecha = txtFecha.getText().trim();
        String hora = txtHora.getText().trim();
        String turno = String.valueOf(cmbTurno.getSelectedItem()).trim();

        try {
            LocalDate.parse(fecha, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            mostrarErrorGrande("La fecha debe tener el formato DD/MM/AAAA.");
            txtFecha.requestFocusInWindow();
            return;
        }

        try {
            LocalTime.parse(hora, FORMATO_HORA);
        } catch (DateTimeParseException e) {
            mostrarErrorGrande("La hora debe tener el formato HH:MM.");
            txtHora.requestFocusInWindow();
            return;
        }

        if (!"DIA".equals(turno) && !"NOCHE".equals(turno)) {
            mostrarErrorGrande("Seleccione un turno válido.");
            return;
        }

        String cmGasolina = textoLimpio(txtCmGasolina);
        String cmPetroleo = textoLimpio(txtCmPetroleo);

        if (!modoEdicion && cmGasolina.isEmpty() && cmPetroleo.isEmpty()) {
            mostrarErrorGrande(
                    "Ingrese los centímetros de gasolina o petróleo."
            );
            txtCmGasolina.requestFocusInWindow();
            return;
        }

        String gasolinaCalculada = "";
        String petroleoCalculado = "";

        try {
            if (!cmGasolina.isEmpty()) {
                gasolinaCalculada = formatearGalones(
                        calcularGalonesUtiles(
                                validarYNormalizarCm(cmGasolina)
                        )
                );
            }

            if (!cmPetroleo.isEmpty()) {
                petroleoCalculado = formatearGalones(
                        calcularGalonesUtiles(
                                validarYNormalizarCm(cmPetroleo)
                        )
                );
            }
        } catch (IllegalArgumentException e) {
            mostrarErrorGrande(e.getMessage());
            return;
        }

        int indiceOriginal = modoEdicion
                ? buscarIndice(registroOriginal.fecha, registroOriginal.turno)
                : -1;
        int indiceDestino = buscarIndice(fecha, turno);

        if (modoEdicion
                && indiceDestino >= 0
                && indiceDestino != indiceOriginal) {
            mostrarErrorGrande(
                    "Ya existe otro registro para " + fecha
                    + " - " + turno + ".\n\n"
                    + "Elija otra fecha o turno para evitar duplicados."
            );
            return;
        }

        RegistroGalonaje base;
        boolean actualizaExistente = indiceDestino >= 0
                && indiceDestino != indiceOriginal;

        if (actualizaExistente) {
            base = registros.get(indiceDestino).copiar();
        } else if (indiceOriginal >= 0) {
            base = registros.get(indiceOriginal).copiar();
        } else if (indiceDestino >= 0) {
            base = registros.get(indiceDestino).copiar();
        } else {
            base = new RegistroGalonaje();
        }

        String gasolinaFinal = gasolinaCalculada.isEmpty()
                ? base.gasolina
                : gasolinaCalculada;
        String petroleoFinal = petroleoCalculado.isEmpty()
                ? base.petroleo
                : petroleoCalculado;

        if (gasolinaFinal.isEmpty() && petroleoFinal.isEmpty()) {
            mostrarErrorGrande(
                    "El registro debe tener gasolina o petróleo."
            );
            return;
        }

        String accion = modoEdicion
                ? "GUARDAR CAMBIOS"
                : (indiceDestino >= 0
                        ? "ACTUALIZAR REGISTRO EXISTENTE"
                        : "REGISTRAR GALONAJE");

        String detalle = accion
                + "\n\nFECHA: " + fecha
                + "\nHORA: " + hora
                + "\nTURNO: " + turno
                + "\n\nGASOLINA: " + mostrarGalones(gasolinaFinal)
                + "\nPETRÓLEO: " + mostrarGalones(petroleoFinal);

        if (indiceDestino >= 0 && !modoEdicion) {
            detalle += "\n\nYA EXISTE ESTA FECHA Y TURNO."
                    + "\nSE ACTUALIZARÁ EL REGISTRO ANTERIOR.";
        }

        if (!confirmarGrande(detalle)) {
            return;
        }

        RegistroGalonaje guardado = new RegistroGalonaje();
        guardado.fecha = fecha;
        guardado.hora = hora;
        guardado.turno = turno;
        guardado.gasolina = gasolinaFinal;
        guardado.petroleo = petroleoFinal;

        try {
            if (modoEdicion && indiceOriginal >= 0) {
                registros.remove(indiceOriginal);

                if (indiceDestino == indiceOriginal) {
                    indiceDestino = -1;
                } else if (indiceDestino > indiceOriginal) {
                    indiceDestino--;
                }
            }

            if (indiceDestino >= 0 && indiceDestino < registros.size()) {
                registros.set(indiceDestino, guardado);
            } else {
                int existenteDespues = buscarIndice(fecha, turno);
                if (existenteDespues >= 0) {
                    registros.set(existenteDespues, guardado);
                } else {
                    registros.add(guardado);
                }
            }

            ordenarRegistros(registros);
            escribirRegistros(obtenerArchivoHistorial(), registros);
            cargarHistorialDesdeTxt();
            volverAModoNuevo();

            mostrarExitoGrande(
                    "GALONAJE GUARDADO CORRECTAMENTE\n\n"
                    + fecha + "  |  " + hora + "  |  " + turno
            );
        } catch (IOException e) {
            cargarHistorialDesdeTxt();
            mostrarErrorGrande(
                    "No se pudo guardar el historial.\n\n"
                    + mensajeSeguro(e)
            );
        }
    }

    private void iniciarEdicionSeleccionada() {
        int filaVista = tablaRegistros.getSelectedRow();

        if (filaVista < 0) {
            mostrarErrorGrande(
                    "Seleccione primero un registro de la tabla."
            );
            return;
        }

        int filaModelo = tablaRegistros.convertRowIndexToModel(filaVista);
        if (filaModelo < 0 || filaModelo >= registrosMostrados.size()) {
            mostrarErrorGrande("No se pudo identificar el registro.");
            return;
        }

        registroOriginal = registrosMostrados.get(filaModelo).copiar();
        modoEdicion = true;

        txtFecha.setEditable(true);
        txtHora.setEditable(true);
        cmbTurno.setEnabled(true);
        txtFecha.setBackground(Color.WHITE);
        txtHora.setBackground(Color.WHITE);

        txtFecha.setText(registroOriginal.fecha);
        txtHora.setText(registroOriginal.hora);
        cmbTurno.setSelectedItem(registroOriginal.turno);

        String cmGasolina = buscarCmDeGalones(registroOriginal.gasolina);
        String cmPetroleo = buscarCmDeGalones(registroOriginal.petroleo);
        txtCmGasolina.setText(cmGasolina);
        txtCmPetroleo.setText(cmPetroleo);

        lblActualGasolina.setText(
                "VALOR ACTUAL: " + mostrarGalones(registroOriginal.gasolina)
        );
        lblActualPetroleo.setText(
                "VALOR ACTUAL: " + mostrarGalones(registroOriginal.petroleo)
        );

        btnRegistrar.setText("GUARDAR CAMBIOS");
        btnRegistrar.setBackground(new Color(85, 130, 181));
        btnCancelarEdicion.setVisible(true);
        lblEstadoFormulario.setText("EDITANDO REGISTRO");
        lblEstadoFormulario.setBackground(COLOR_LILA_CLARO);

        txtCmGasolina.requestFocusInWindow();
    }

    private void volverAModoNuevo() {
        modoEdicion = false;
        registroOriginal = null;

        txtFecha.setEditable(false);
        txtHora.setEditable(false);
        cmbTurno.setEnabled(false);
        txtFecha.setBackground(new Color(247, 249, 250));
        txtHora.setBackground(new Color(247, 249, 250));

        txtCmGasolina.setText("");
        txtCmPetroleo.setText("");
        lblActualGasolina.setText("");
        lblActualPetroleo.setText("");

        btnRegistrar.setText("REGISTRAR GALONAJE");
        btnRegistrar.setBackground(new Color(67, 166, 130));
        btnCancelarEdicion.setVisible(false);
        lblEstadoFormulario.setText("INGRESE LOS CENTÍMETROS DEL TANQUE");
        lblEstadoFormulario.setBackground(COLOR_AZUL_CLARO);

        tablaRegistros.clearSelection();
        actualizarFechaHoraActual();
        txtCmGasolina.requestFocusInWindow();
    }

    private int buscarIndice(String fecha, String turno) {
        for (int i = 0; i < registros.size(); i++) {
            RegistroGalonaje registro = registros.get(i);
            if (registro.fecha.equals(fecha)
                    && registro.turno.equals(turno)) {
                return i;
            }
        }
        return -1;
    }

    private BigDecimal validarYNormalizarCm(String texto) {
        String limpio = texto == null
                ? ""
                : texto.trim().replace(',', '.');

        if (limpio.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese los centímetros del tanque."
            );
        }

        BigDecimal cm;
        try {
            cm = new BigDecimal(limpio);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Los centímetros deben ser un número válido."
            );
        }

        if (cm.compareTo(CM_MINIMO) < 0
                || cm.compareTo(CM_MAXIMO) > 0) {
            throw new IllegalArgumentException(
                    "La medición debe estar entre 0 y 216 centímetros."
            );
        }

        if (cm.remainder(PASO_CM).compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException(
                    "Los centímetros deben avanzar de 0.5 en 0.5."
            );
        }

        BigDecimal normalizado = cm.setScale(1, RoundingMode.UNNECESSARY);

        if (!tablaConversion.containsKey(normalizado)) {
            throw new IllegalArgumentException(
                    "La medida " + limpio + " CM no existe en el Excel."
            );
        }

        return normalizado;
    }

    private BigDecimal calcularGalonesUtiles(BigDecimal cm) {
        BigDecimal galonesTabla = tablaConversion.get(cm);

        if (galonesTabla == null) {
            throw new IllegalArgumentException(
                    "La medida " + cm.toPlainString()
                    + " CM no existe en el Excel."
            );
        }

        BigDecimal utiles = galonesTabla.subtract(FONDO_NO_UTILIZABLE);
        if (utiles.compareTo(BigDecimal.ZERO) < 0) {
            utiles = BigDecimal.ZERO;
        }

        return utiles.setScale(2, RoundingMode.HALF_UP);
    }

    private String buscarCmDeGalones(String textoGalones) {
        if (textoGalones == null || textoGalones.trim().isEmpty()) {
            return "";
        }

        BigDecimal objetivo;
        try {
            objetivo = new BigDecimal(textoGalones.trim())
                    .setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return "";
        }

        for (Map.Entry<BigDecimal, BigDecimal> entrada
                : tablaConversion.entrySet()) {
            BigDecimal calculado = entrada.getValue()
                    .subtract(FONDO_NO_UTILIZABLE);

            if (calculado.compareTo(BigDecimal.ZERO) < 0) {
                calculado = BigDecimal.ZERO;
            }

            calculado = calculado.setScale(2, RoundingMode.HALF_UP);
            if (calculado.compareTo(objetivo) == 0) {
                return entrada.getKey().toPlainString();
            }
        }

        return "";
    }

    /* ==================================================================
     * LECTURA DIRECTA DEL ARCHIVO XLSX, SIN LIBRERÍAS EXTERNAS
     * ================================================================== */

    private static Map<BigDecimal, BigDecimal> leerTablaExcel(Path archivo)
            throws IOException, ParserConfigurationException,
            SAXException {

        Map<BigDecimal, BigDecimal> resultado =
                new TreeMap<BigDecimal, BigDecimal>();

        try (ZipFile excel = new ZipFile(archivo.toFile())) {
            Document libro = leerXml(excel, "xl/workbook.xml");
            String relacionHoja = obtenerRelacionHojaTabla(libro);

            Document relaciones = leerXml(
                    excel,
                    "xl/_rels/workbook.xml.rels"
            );
            String rutaHoja = resolverRutaHoja(
                    relaciones,
                    relacionHoja
            );

            Document hoja = leerXml(excel, rutaHoja);
            NodeList filas = hoja.getElementsByTagNameNS("*", "row");

            for (int i = 0; i < filas.getLength(); i++) {
                Element fila = (Element) filas.item(i);
                int numeroFila = enteroSeguro(fila.getAttribute("r"));

                if (numeroFila < 9) {
                    continue;
                }

                BigDecimal cm = null;
                BigDecimal galones = null;
                NodeList celdas = fila.getElementsByTagNameNS("*", "c");

                for (int c = 0; c < celdas.getLength(); c++) {
                    Element celda = (Element) celdas.item(c);
                    String referencia = celda.getAttribute("r");
                    String columna = obtenerColumna(referencia);

                    if (!"B".equals(columna) && !"F".equals(columna)) {
                        continue;
                    }

                    String valor = obtenerValorCelda(celda);
                    if (valor.isEmpty()) {
                        continue;
                    }

                    try {
                        if ("B".equals(columna)) {
                            cm = new BigDecimal(valor);
                        } else {
                            galones = new BigDecimal(valor);
                        }
                    } catch (NumberFormatException e) {
                        // Una fila de texto no pertenece a la tabla numérica.
                    }
                }

                if (cm == null || galones == null) {
                    continue;
                }

                if (cm.compareTo(CM_MINIMO) < 0
                        || cm.compareTo(CM_MAXIMO) > 0
                        || cm.remainder(PASO_CM)
                                .compareTo(BigDecimal.ZERO) != 0) {
                    continue;
                }

                BigDecimal clave = cm.setScale(1, RoundingMode.UNNECESSARY);
                if (resultado.containsKey(clave)) {
                    throw new IOException(
                            "El Excel tiene centímetros duplicados: "
                            + clave.toPlainString()
                    );
                }
                resultado.put(clave, galones);
            }
        }

        validarTablaConversion(resultado);
        return resultado;
    }

    private static void validarTablaConversion(
            Map<BigDecimal, BigDecimal> tabla) throws IOException {

        BigDecimal actual = CM_MINIMO;
        int esperadas = 0;

        while (actual.compareTo(CM_MAXIMO) <= 0) {
            BigDecimal clave = actual.setScale(1, RoundingMode.UNNECESSARY);
            if (!tabla.containsKey(clave)) {
                throw new IOException(
                        "Falta la medida " + clave.toPlainString()
                        + " CM en el Excel."
                );
            }
            esperadas++;
            actual = actual.add(PASO_CM);
        }

        if (tabla.size() != esperadas) {
            throw new IOException(
                    "La tabla debe contener " + esperadas
                    + " medidas y contiene " + tabla.size() + "."
            );
        }
    }

    private static Document leerXml(ZipFile archivo, String ruta)
            throws IOException, ParserConfigurationException, SAXException {

        ZipEntry entrada = archivo.getEntry(ruta);
        if (entrada == null) {
            throw new IOException(
                    "El Excel no contiene el archivo interno: " + ruta
            );
        }

        DocumentBuilderFactory fabrica =
                DocumentBuilderFactory.newInstance();
        fabrica.setNamespaceAware(true);
        fabrica.setXIncludeAware(false);
        fabrica.setExpandEntityReferences(false);
        fabrica.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
        );
        fabrica.setFeature(
                "http://xml.org/sax/features/external-general-entities",
                false
        );
        fabrica.setFeature(
                "http://xml.org/sax/features/external-parameter-entities",
                false
        );

        DocumentBuilder constructor = fabrica.newDocumentBuilder();
        try (InputStream entradaXml = archivo.getInputStream(entrada)) {
            return constructor.parse(entradaXml);
        }
    }

    private static String obtenerRelacionHojaTabla(Document libro)
            throws IOException {

        NodeList hojas = libro.getElementsByTagNameNS("*", "sheet");
        Element seleccionada = null;

        for (int i = 0; i < hojas.getLength(); i++) {
            Element hoja = (Element) hojas.item(i);
            if ("Tabla".equalsIgnoreCase(hoja.getAttribute("name"))) {
                seleccionada = hoja;
                break;
            }
        }

        if (seleccionada == null && hojas.getLength() > 0) {
            seleccionada = (Element) hojas.item(0);
        }

        if (seleccionada == null) {
            throw new IOException("El Excel no contiene ninguna hoja.");
        }

        String relacion = seleccionada.getAttributeNS(
                "http://schemas.openxmlformats.org/officeDocument/2006/relationships",
                "id"
        );

        if (relacion.isEmpty()) {
            relacion = seleccionada.getAttribute("r:id");
        }

        if (relacion.isEmpty()) {
            throw new IOException(
                    "No se pudo identificar la hoja Tabla."
            );
        }

        return relacion;
    }

    private static String resolverRutaHoja(
            Document relaciones,
            String idRelacion) throws IOException {

        NodeList nodos = relaciones.getElementsByTagNameNS(
                "*",
                "Relationship"
        );

        for (int i = 0; i < nodos.getLength(); i++) {
            Element relacion = (Element) nodos.item(i);
            if (!idRelacion.equals(relacion.getAttribute("Id"))) {
                continue;
            }

            String destino = relacion.getAttribute("Target")
                    .replace('\\', '/');
            if (destino.startsWith("/")) {
                destino = destino.substring(1);
            } else if (!destino.startsWith("xl/")) {
                destino = "xl/" + destino;
            }

            return normalizarRutaZip(destino);
        }

        throw new IOException(
                "No se encontró la relación de la hoja Tabla."
        );
    }

    private static String normalizarRutaZip(String ruta) {
        String[] partes = ruta.split("/");
        Deque<String> segmentos = new ArrayDeque<String>();

        for (String parte : partes) {
            if (parte.isEmpty() || ".".equals(parte)) {
                continue;
            }
            if ("..".equals(parte)) {
                if (!segmentos.isEmpty()) {
                    segmentos.removeLast();
                }
            } else {
                segmentos.addLast(parte);
            }
        }

        StringBuilder resultado = new StringBuilder();
        for (String segmento : segmentos) {
            if (resultado.length() > 0) {
                resultado.append('/');
            }
            resultado.append(segmento);
        }
        return resultado.toString();
    }

    private static String obtenerColumna(String referencia) {
        StringBuilder columna = new StringBuilder();
        for (int i = 0; i < referencia.length(); i++) {
            char caracter = referencia.charAt(i);
            if (Character.isLetter(caracter)) {
                columna.append(Character.toUpperCase(caracter));
            } else {
                break;
            }
        }
        return columna.toString();
    }

    private static String obtenerValorCelda(Element celda) {
        NodeList valores = celda.getElementsByTagNameNS("*", "v");
        if (valores.getLength() == 0) {
            return "";
        }
        Node valor = valores.item(0);
        return valor == null ? "" : valor.getTextContent().trim();
    }

    private static int enteroSeguro(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /* ==================================================================
     * LECTURA Y ESCRITURA DEL HISTORIAL TXT
     * ================================================================== */

    private static List<RegistroGalonaje> leerRegistros(Path archivo)
            throws IOException {

        List<RegistroGalonaje> resultado =
                new ArrayList<RegistroGalonaje>();

        if (!Files.exists(archivo)) {
            return resultado;
        }

        try (BufferedReader lector = Files.newBufferedReader(
                archivo,
                StandardCharsets.UTF_8)) {

            String linea;
            while ((linea = lector.readLine()) != null) {
                String limpia = linea.trim();

                if (limpia.isEmpty()
                        || limpia.toUpperCase().startsWith("FECHA")) {
                    continue;
                }

                String[] partes = linea.split("\\|", -1);
                if (partes.length < 5) {
                    continue;
                }

                RegistroGalonaje registro = new RegistroGalonaje();
                registro.fecha = partes[0].trim();
                registro.hora = partes[1].trim();
                registro.turno = partes[2].trim().toUpperCase();
                registro.gasolina = partes[3].trim();
                registro.petroleo = partes[4].trim();

                if (registro.esValido()) {
                    resultado.add(registro);
                }
            }
        }

        return resultado;
    }

    private static void escribirRegistros(
            Path archivo,
            List<RegistroGalonaje> datos) throws IOException {

        Files.createDirectories(archivo.getParent());
        Path temporal = archivo.getParent().resolve(
                NOMBRE_HISTORIAL + ".tmp"
        );

        try (BufferedWriter escritor = Files.newBufferedWriter(
                temporal,
                StandardCharsets.UTF_8)) {

            escritor.write(CABECERA_HISTORIAL);
            escritor.newLine();

            for (RegistroGalonaje registro : datos) {
                escritor.write(registro.fecha);
                escritor.write(" | ");
                escritor.write(registro.hora);
                escritor.write(" | ");
                escritor.write(registro.turno);
                escritor.write(" | ");
                escritor.write(registro.gasolina);
                escritor.write(" | ");
                escritor.write(registro.petroleo);
                escritor.newLine();
            }
        }

        try {
            Files.move(
                    temporal,
                    archivo,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(
                    temporal,
                    archivo,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    private static void ordenarRegistros(List<RegistroGalonaje> datos) {
        Collections.sort(datos, new Comparator<RegistroGalonaje>() {
            @Override
            public int compare(
                    RegistroGalonaje primero,
                    RegistroGalonaje segundo) {

                LocalDate fechaPrimero = fechaSegura(primero.fecha);
                LocalDate fechaSegundo = fechaSegura(segundo.fecha);

                int comparacionFecha = fechaSegundo.compareTo(fechaPrimero);
                if (comparacionFecha != 0) {
                    return comparacionFecha;
                }

                int turnoPrimero = "NOCHE".equals(primero.turno) ? 2 : 1;
                int turnoSegundo = "NOCHE".equals(segundo.turno) ? 2 : 1;
                int comparacionTurno = Integer.compare(
                        turnoSegundo,
                        turnoPrimero
                );
                if (comparacionTurno != 0) {
                    return comparacionTurno;
                }

                return segundo.hora.compareTo(primero.hora);
            }
        });
    }

    private static LocalDate fechaSegura(String texto) {
        try {
            return LocalDate.parse(texto, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            return LocalDate.MIN;
        }
    }

    private Path obtenerCarpetaDatos() {
        return Paths.get(
                System.getProperty("user.dir"),
                "datos"
        ).toAbsolutePath().normalize();
    }

    private Path obtenerArchivoExcel() {
        Path enDatos = obtenerCarpetaDatos().resolve(NOMBRE_EXCEL);
        if (Files.exists(enDatos)) {
            return enDatos;
        }

        Path enRaiz = Paths.get(
                System.getProperty("user.dir"),
                NOMBRE_EXCEL
        ).toAbsolutePath().normalize();

        return Files.exists(enRaiz) ? enRaiz : enDatos;
    }

    private Path obtenerArchivoHistorial() {
        return obtenerCarpetaDatos().resolve(NOMBRE_HISTORIAL);
    }

    private static String textoLimpio(JTextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private static String formatearGalones(BigDecimal galones) {
        if (galones == null) {
            return "";
        }
        return galones.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String mostrarGalones(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return "--";
        }

        try {
            return new BigDecimal(texto.trim())
                    .setScale(2, RoundingMode.HALF_UP)
                    .toPlainString();
        } catch (NumberFormatException e) {
            return texto.trim();
        }
    }

    private boolean confirmarGrande(String mensaje) {
        JLabel etiqueta = crearEtiquetaDialogo(mensaje, new Color(51, 65, 85));
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                etiqueta,
                "Confirmar registro",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        return respuesta == JOptionPane.YES_OPTION;
    }

    private void mostrarExitoGrande(String mensaje) {
        JLabel etiqueta = crearEtiquetaDialogo(mensaje, new Color(31, 122, 75));
        JOptionPane.showMessageDialog(
                this,
                etiqueta,
                "Registro guardado",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void mostrarErrorGrande(String mensaje) {
        JLabel etiqueta = crearEtiquetaDialogo(mensaje, new Color(177, 38, 38));
        JOptionPane.showMessageDialog(
                this,
                etiqueta,
                "Revise los datos",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static JLabel crearEtiquetaDialogo(
            String mensaje,
            Color color) {

        String html = mensajeSeguro(mensaje)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");

        JLabel etiqueta = new JLabel(
                "<html><div style='width:430px;text-align:center;'>"
                + html
                + "</div></html>",
                SwingConstants.CENTER
        );
        etiqueta.setFont(new Font("Arial", Font.BOLD, 18));
        etiqueta.setForeground(color);
        etiqueta.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return etiqueta;
    }

    private static String mensajeSeguro(Throwable error) {
        if (error == null) {
            return "Error desconocido.";
        }
        return mensajeSeguro(error.getMessage());
    }

    private static String mensajeSeguro(String mensaje) {
        return mensaje == null || mensaje.trim().isEmpty()
                ? "Error desconocido."
                : mensaje.trim();
    }

    private static final class RegistroGalonaje {
        private String fecha = "";
        private String hora = "";
        private String turno = "";
        private String gasolina = "";
        private String petroleo = "";

        private boolean esValido() {
            if (fecha.isEmpty() || hora.isEmpty()) {
                return false;
            }
            if (!"DIA".equals(turno) && !"NOCHE".equals(turno)) {
                return false;
            }
            try {
                LocalDate.parse(fecha, FORMATO_FECHA);
                LocalTime.parse(hora, FORMATO_HORA);
                return true;
            } catch (DateTimeParseException e) {
                return false;
            }
        }

        private RegistroGalonaje copiar() {
            RegistroGalonaje copia = new RegistroGalonaje();
            copia.fecha = fecha;
            copia.hora = hora;
            copia.turno = turno;
            copia.gasolina = gasolina;
            copia.petroleo = petroleo;
            return copia;
        }
    }

    private static final class RendererHistorial
            extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        private RendererHistorial() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            super.getTableCellRendererComponent(
                    table,
                    value,
                    isSelected,
                    hasFocus,
                    row,
                    column
            );

            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Arial", Font.BOLD, 16));

            Object valorTurno = table.getModel().getValueAt(row, 2);
            boolean esTurnoDia = valorTurno != null
                    && "DIA".equalsIgnoreCase(valorTurno.toString().trim());

            if (esTurnoDia) {
                int bordeIzquierdo = column == 0 ? 3 : 0;
                int bordeDerecho = column == table.getColumnCount() - 1
                        ? 3
                        : 0;

                setBorder(BorderFactory.createMatteBorder(
                        3,
                        bordeIzquierdo,
                        3,
                        bordeDerecho,
                        COLOR_BORDE_TURNO_DIA
                ));
            } else {
                setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
            }

            if (!isSelected) {
                setForeground(COLOR_TEXTO);

                if (esTurnoDia) {
                    setBackground(COLOR_FONDO_TURNO_DIA);

                    if (column == 2) {
                        setForeground(new Color(146, 64, 14));
                    } else if (column == 3) {
                        setBackground(new Color(242, 249, 226));
                    } else if (column == 4) {
                        setBackground(new Color(255, 239, 222));
                    }
                } else {
                    setBackground(row % 2 == 0
                            ? Color.WHITE
                            : new Color(245, 249, 251));

                    if (column == 3) {
                        setBackground(new Color(239, 247, 232));
                    } else if (column == 4) {
                        setBackground(new Color(254, 238, 226));
                    }
                }
            }

            return this;
        }
    }
}
