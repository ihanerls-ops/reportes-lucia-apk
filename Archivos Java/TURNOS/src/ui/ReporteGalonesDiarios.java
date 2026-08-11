package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Reporte diario de galones guardados en datos/turnos.txt.
 *
 * Cada fila representa una FECHA_OPERATIVA. Si una fecha tiene turno DIA,
 * turno NOCHE o varios cortes por cambio de precio, todos sus registros se
 * suman para obtener el total real de galones de ese dia.
 *
 * La interfaz usa componentes Swing normales y setBounds directos para que
 * pueda editarse manualmente desde Eclipse WindowBuilder.
 */
public class ReporteGalonesDiarios extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color COLOR_FONDO = new Color(243, 248, 251);
    private static final Color COLOR_AZUL_OSCURO = new Color(49, 88, 128);
    private static final Color COLOR_VERDE = new Color(143, 181, 100);
    private static final Color COLOR_VERDE_CLARO = new Color(232, 243, 221);
    private static final Color COLOR_DURAZNO = new Color(244, 177, 131);
    private static final Color COLOR_DURAZNO_CLARO = new Color(253, 231, 215);
    private static final Color COLOR_AZUL_CLARO = new Color(225, 238, 249);
    private static final Color COLOR_LILA = new Color(126, 91, 166);
    private static final Color COLOR_LILA_CLARO = new Color(239, 230, 247);
    private static final Color COLOR_BLANCO_SUAVE = new Color(252, 253, 254);
    private static final Color COLOR_BORDE = new Color(126, 145, 157);
    private static final Color COLOR_TEXTO = new Color(35, 48, 58);

    private static final Border BORDE_CELDA =
            BorderFactory.createLineBorder(COLOR_BORDE, 1);

    private static final Locale LOCALE_PERU = new Locale("es", "PE");

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DateTimeFormatter FORMATO_PERIODO =
            DateTimeFormatter.ofPattern("MMMM yyyy", LOCALE_PERU);

    private static final String TODOS_LOS_MESES = "TODOS LOS MESES";
    private static final String BOLETEADO_SI = "SÍ";
    private static final String BOLETEADO_NO = "NO";
    private static final String BOLETEADO_ERROR = "ERROR";

    private JPanel contentPane;
    private JComboBox<String> cmbPeriodo;
    private JButton btnActualizar;
    private JLabel lblEstadoArchivo;
    private JLabel lblTotalG90;
    private JLabel lblTotalB5;
    private JLabel lblTotalGalones;
    private JLabel lblDiasRegistrados;
    private JLabel lblDetallePeriodo;
    private JTable tablaGalones;
    private DefaultTableModel modeloGalones;

    private final List<RegistroGalones> registros =
            new ArrayList<RegistroGalones>();

    private final Map<String, YearMonth> periodosPorTexto =
            new LinkedHashMap<String, YearMonth>();

    private final Map<LocalDate, String> boleteoPorFecha =
            new LinkedHashMap<LocalDate, String>();

    private boolean actualizandoFiltro;

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    ReporteGalonesDiarios frame =
                            new ReporteGalonesDiarios();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public ReporteGalonesDiarios() {
        setTitle("Estaciones Lucia S.A.C. - Galones por dia");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(0, 0, 1366, 728);
        setMinimumSize(new Dimension(1050, 650));

        contentPane = new JPanel();
        contentPane.setBackground(COLOR_FONDO);
        contentPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        /* ==============================================================
         * CABECERA Y FILTRO
         * ============================================================== */
        JPanel panelCabecera = new JPanel();
        panelCabecera.setBackground(Color.WHITE);
        panelCabecera.setBorder(BorderFactory.createLineBorder(
                new Color(184, 207, 219), 1));
        panelCabecera.setBounds(18, 10, 1312, 78);
        panelCabecera.setLayout(null);
        contentPane.add(panelCabecera);

        JLabel lblPeriodo = new JLabel("MES DEL REPORTE", SwingConstants.CENTER);
        lblPeriodo.setOpaque(true);
        lblPeriodo.setBackground(COLOR_VERDE_CLARO);
        lblPeriodo.setForeground(COLOR_TEXTO);
        lblPeriodo.setFont(new Font("Arial", Font.BOLD, 14));
        lblPeriodo.setBorder(BORDE_CELDA);
        lblPeriodo.setBounds(0, 0, 285, 27);
        panelCabecera.add(lblPeriodo);

        cmbPeriodo = new JComboBox<String>();
        cmbPeriodo.setFont(new Font("Arial", Font.BOLD, 18));
        cmbPeriodo.setBackground(Color.WHITE);
        cmbPeriodo.setForeground(COLOR_TEXTO);
        cmbPeriodo.setBounds(0, 27, 285, 48);
        panelCabecera.add(cmbPeriodo);

        JLabel lblTitulo = new JLabel(
                "REPORTE DE GALONES POR DÍA",
                SwingConstants.CENTER
        );
        lblTitulo.setForeground(COLOR_AZUL_OSCURO);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 26));
        lblTitulo.setBounds(315, 7, 670, 35);
        panelCabecera.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(
                "GASOLINA G90 + PETRÓLEO B-5",
                SwingConstants.CENTER
        );
        lblSubtitulo.setForeground(new Color(75, 91, 103));
        lblSubtitulo.setFont(new Font("Arial", Font.BOLD, 14));
        lblSubtitulo.setBounds(315, 43, 670, 24);
        panelCabecera.add(lblSubtitulo);

        btnActualizar = new JButton("ACTUALIZAR DATOS");
        btnActualizar.setFont(new Font("Arial", Font.BOLD, 16));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setBackground(new Color(70, 159, 137));
        btnActualizar.setFocusPainted(false);
        btnActualizar.setBorder(BorderFactory.createLineBorder(
                new Color(54, 133, 114), 2));
        btnActualizar.setBounds(1022, 14, 270, 48);
        panelCabecera.add(btnActualizar);

        /* ==============================================================
         * RESUMEN DEL PERIODO
         * ============================================================== */
        JPanel panelResumen = new JPanel();
        panelResumen.setBackground(COLOR_FONDO);
        panelResumen.setBounds(18, 100, 1312, 88);
        panelResumen.setLayout(null);
        contentPane.add(panelResumen);

        JLabel lblTituloG90 = new JLabel(
                "TOTAL GALONES G90",
                SwingConstants.CENTER
        );
        lblTituloG90.setOpaque(true);
        lblTituloG90.setBackground(COLOR_VERDE);
        lblTituloG90.setForeground(Color.WHITE);
        lblTituloG90.setFont(new Font("Arial", Font.BOLD, 14));
        lblTituloG90.setBorder(BORDE_CELDA);
        lblTituloG90.setBounds(0, 0, 318, 29);
        panelResumen.add(lblTituloG90);

        lblTotalG90 = new JLabel("0.000", SwingConstants.CENTER);
        lblTotalG90.setOpaque(true);
        lblTotalG90.setBackground(COLOR_VERDE_CLARO);
        lblTotalG90.setForeground(COLOR_TEXTO);
        lblTotalG90.setFont(new Font("Arial", Font.BOLD, 25));
        lblTotalG90.setBorder(BORDE_CELDA);
        lblTotalG90.setBounds(0, 29, 318, 56);
        panelResumen.add(lblTotalG90);

        JLabel lblTituloB5 = new JLabel(
                "TOTAL GALONES B-5",
                SwingConstants.CENTER
        );
        lblTituloB5.setOpaque(true);
        lblTituloB5.setBackground(COLOR_DURAZNO);
        lblTituloB5.setForeground(COLOR_TEXTO);
        lblTituloB5.setFont(new Font("Arial", Font.BOLD, 14));
        lblTituloB5.setBorder(BORDE_CELDA);
        lblTituloB5.setBounds(330, 0, 318, 29);
        panelResumen.add(lblTituloB5);

        lblTotalB5 = new JLabel("0.000", SwingConstants.CENTER);
        lblTotalB5.setOpaque(true);
        lblTotalB5.setBackground(COLOR_DURAZNO_CLARO);
        lblTotalB5.setForeground(COLOR_TEXTO);
        lblTotalB5.setFont(new Font("Arial", Font.BOLD, 25));
        lblTotalB5.setBorder(BORDE_CELDA);
        lblTotalB5.setBounds(330, 29, 318, 56);
        panelResumen.add(lblTotalB5);

        JLabel lblTituloTotal = new JLabel(
                "TOTAL GENERAL DE GALONES",
                SwingConstants.CENTER
        );
        lblTituloTotal.setOpaque(true);
        lblTituloTotal.setBackground(COLOR_AZUL_OSCURO);
        lblTituloTotal.setForeground(Color.WHITE);
        lblTituloTotal.setFont(new Font("Arial", Font.BOLD, 14));
        lblTituloTotal.setBorder(BORDE_CELDA);
        lblTituloTotal.setBounds(660, 0, 318, 29);
        panelResumen.add(lblTituloTotal);

        lblTotalGalones = new JLabel("0.000", SwingConstants.CENTER);
        lblTotalGalones.setOpaque(true);
        lblTotalGalones.setBackground(COLOR_AZUL_CLARO);
        lblTotalGalones.setForeground(COLOR_AZUL_OSCURO);
        lblTotalGalones.setFont(new Font("Arial", Font.BOLD, 25));
        lblTotalGalones.setBorder(BORDE_CELDA);
        lblTotalGalones.setBounds(660, 29, 318, 56);
        panelResumen.add(lblTotalGalones);

        JLabel lblTituloDias = new JLabel(
                "DÍAS CON REGISTRO",
                SwingConstants.CENTER
        );
        lblTituloDias.setOpaque(true);
        lblTituloDias.setBackground(COLOR_LILA);
        lblTituloDias.setForeground(Color.WHITE);
        lblTituloDias.setFont(new Font("Arial", Font.BOLD, 14));
        lblTituloDias.setBorder(BORDE_CELDA);
        lblTituloDias.setBounds(990, 0, 322, 29);
        panelResumen.add(lblTituloDias);

        lblDiasRegistrados = new JLabel("0", SwingConstants.CENTER);
        lblDiasRegistrados.setOpaque(true);
        lblDiasRegistrados.setBackground(COLOR_LILA_CLARO);
        lblDiasRegistrados.setForeground(COLOR_LILA);
        lblDiasRegistrados.setFont(new Font("Arial", Font.BOLD, 25));
        lblDiasRegistrados.setBorder(BORDE_CELDA);
        lblDiasRegistrados.setBounds(990, 29, 322, 56);
        panelResumen.add(lblDiasRegistrados);

        /* ==============================================================
         * TABLA PRINCIPAL
         * ============================================================== */
        JPanel panelTabla = new JPanel();
        panelTabla.setBackground(Color.WHITE);
        panelTabla.setBorder(BORDE_CELDA);
        panelTabla.setBounds(18, 201, 1312, 428);
        panelTabla.setLayout(null);
        contentPane.add(panelTabla);

        JLabel lblTituloTabla = new JLabel(
                "GALONES VENDIDOS POR FECHA OPERATIVA",
                SwingConstants.CENTER
        );
        lblTituloTabla.setOpaque(true);
        lblTituloTabla.setBackground(COLOR_AZUL_OSCURO);
        lblTituloTabla.setForeground(Color.WHITE);
        lblTituloTabla.setFont(new Font("Arial", Font.BOLD, 17));
        lblTituloTabla.setBorder(BORDE_CELDA);
        lblTituloTabla.setBounds(0, 0, 1310, 34);
        panelTabla.add(lblTituloTabla);

        modeloGalones = new DefaultTableModel(
                new Object[][] {},
                new String[] {
                        "FECHA",
                        "GALONES G90",
                        "GALONES B-5",
                        "TOTAL GALONES",
                        "BOLETEADO"
                }
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaGalones = new JTable(modeloGalones);
        tablaGalones.setFont(new Font("Arial", Font.BOLD, 18));
        tablaGalones.setForeground(COLOR_TEXTO);
        tablaGalones.setBackground(Color.WHITE);
        tablaGalones.setRowHeight(42);
        tablaGalones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaGalones.setSelectionBackground(new Color(204, 229, 241));
        tablaGalones.setSelectionForeground(Color.BLACK);
        tablaGalones.setGridColor(new Color(181, 194, 203));
        tablaGalones.setShowGrid(true);
        tablaGalones.setFillsViewportHeight(true);
        tablaGalones.setDefaultEditor(Object.class, null);
        tablaGalones.setDefaultRenderer(Object.class, new RendererFilas());

        JTableHeader cabeceraTabla = tablaGalones.getTableHeader();
        cabeceraTabla.setFont(new Font("Arial", Font.BOLD, 15));
        cabeceraTabla.setBackground(new Color(222, 233, 240));
        cabeceraTabla.setForeground(COLOR_TEXTO);
        cabeceraTabla.setReorderingAllowed(false);
        cabeceraTabla.setPreferredSize(new Dimension(0, 38));

        tablaGalones.getColumnModel().getColumn(0).setPreferredWidth(210);
        tablaGalones.getColumnModel().getColumn(1).setPreferredWidth(255);
        tablaGalones.getColumnModel().getColumn(2).setPreferredWidth(255);
        tablaGalones.getColumnModel().getColumn(3).setPreferredWidth(310);
        tablaGalones.getColumnModel().getColumn(4).setPreferredWidth(280);

        JScrollPane scrollGalones = new JScrollPane(tablaGalones);
        scrollGalones.setBorder(BorderFactory.createEmptyBorder());
        scrollGalones.setBounds(0, 34, 1310, 392);
        panelTabla.add(scrollGalones);

        /* ==============================================================
         * INFORMACION INFERIOR
         * ============================================================== */
        lblDetallePeriodo = new JLabel(
                "CADA FECHA SUMA TURNO DÍA, TURNO NOCHE Y SUS CORTES",
                SwingConstants.LEFT
        );
        lblDetallePeriodo.setOpaque(true);
        lblDetallePeriodo.setBackground(COLOR_BLANCO_SUAVE);
        lblDetallePeriodo.setForeground(new Color(65, 80, 91));
        lblDetallePeriodo.setFont(new Font("Arial", Font.BOLD, 13));
        lblDetallePeriodo.setBorder(BorderFactory.createCompoundBorder(
                BORDE_CELDA,
                BorderFactory.createEmptyBorder(0, 12, 0, 8)
        ));
        lblDetallePeriodo.setBounds(18, 641, 850, 36);
        contentPane.add(lblDetallePeriodo);

        lblEstadoArchivo = new JLabel(
                "CARGANDO datos/turnos.txt...",
                SwingConstants.CENTER
        );
        lblEstadoArchivo.setOpaque(true);
        lblEstadoArchivo.setBackground(COLOR_VERDE_CLARO);
        lblEstadoArchivo.setForeground(COLOR_TEXTO);
        lblEstadoArchivo.setFont(new Font("Arial", Font.BOLD, 13));
        lblEstadoArchivo.setBorder(BORDE_CELDA);
        lblEstadoArchivo.setBounds(880, 641, 450, 36);
        contentPane.add(lblEstadoArchivo);

        cmbPeriodo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!actualizandoFiltro) {
                    actualizarReporte();
                }
            }
        });

        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarHistorial();
            }
        });

        setLocationRelativeTo(null);
        cargarHistorial();
    }

    /**
     * Vuelve a leer datos/turnos.txt. Tambien puede llamarse desde otro panel.
     */
    public void recargarDatos() {
        cargarHistorial();
    }

    private void cargarHistorial() {
        String periodoAnterior = obtenerTextoSeleccionado();
        Path archivo = obtenerArchivoTurnos();

        registros.clear();
        periodosPorTexto.clear();
        boleteoPorFecha.clear();

        if (!Files.exists(archivo)) {
            limpiarFiltroYReporte();
            lblEstadoArchivo.setText("NO SE ENCONTRÓ datos/turnos.txt");
            lblEstadoArchivo.setBackground(new Color(255, 229, 214));
            return;
        }

        try {
            registros.addAll(leerRegistros(archivo));
            boleteoPorFecha.putAll(leerEstadosBoleteo(archivo));

            if (registros.isEmpty()) {
                limpiarFiltroYReporte();
                lblEstadoArchivo.setText("EL ARCHIVO NO TIENE TURNOS VÁLIDOS");
                lblEstadoArchivo.setBackground(new Color(255, 238, 207));
                return;
            }

            cargarPeriodos(periodoAnterior);
            lblEstadoArchivo.setText(
                    registros.size() + " REGISTROS CARGADOS CORRECTAMENTE"
            );
            lblEstadoArchivo.setBackground(COLOR_VERDE_CLARO);

        } catch (IOException e) {
            limpiarFiltroYReporte();
            lblEstadoArchivo.setText("ERROR AL LEER datos/turnos.txt");
            lblEstadoArchivo.setBackground(new Color(255, 218, 218));
        }
    }

    private void cargarPeriodos(String periodoAnterior) {
        Set<YearMonth> periodos = new TreeSet<YearMonth>(
                Collections.reverseOrder()
        );

        for (RegistroGalones registro : registros) {
            periodos.add(YearMonth.from(registro.fechaOperativa));
        }

        actualizandoFiltro = true;
        cmbPeriodo.removeAllItems();
        cmbPeriodo.addItem(TODOS_LOS_MESES);

        for (YearMonth periodo : periodos) {
            String texto = periodo.format(FORMATO_PERIODO)
                    .toUpperCase(LOCALE_PERU);
            periodosPorTexto.put(texto, periodo);
            cmbPeriodo.addItem(texto);
        }

        if (contieneOpcion(periodoAnterior)) {
            cmbPeriodo.setSelectedItem(periodoAnterior);
        } else if (cmbPeriodo.getItemCount() > 1) {
            cmbPeriodo.setSelectedIndex(1);
        } else {
            cmbPeriodo.setSelectedIndex(0);
        }

        actualizandoFiltro = false;
        actualizarReporte();
    }

    private void actualizarReporte() {
        modeloGalones.setRowCount(0);

        if (registros.isEmpty()) {
            limpiarTotales();
            return;
        }

        YearMonth periodoSeleccionado = obtenerPeriodoSeleccionado();
        Map<LocalDate, ResumenDia> resumenPorFecha =
                new TreeMap<LocalDate, ResumenDia>(
                        Collections.reverseOrder()
                );

        int registrosIncluidos = 0;

        for (RegistroGalones registro : registros) {
            if (periodoSeleccionado != null
                    && !periodoSeleccionado.equals(
                            YearMonth.from(registro.fechaOperativa))) {
                continue;
            }

            ResumenDia resumen = resumenPorFecha.get(
                    registro.fechaOperativa
            );

            if (resumen == null) {
                resumen = new ResumenDia(registro.fechaOperativa);
                resumenPorFecha.put(registro.fechaOperativa, resumen);
            }

            resumen.galonesG90 = resumen.galonesG90.add(
                    registro.galonesG90
            );
            resumen.galonesB5 = resumen.galonesB5.add(
                    registro.galonesB5
            );
            resumen.cantidadRegistros++;
            registrosIncluidos++;
        }

        BigDecimal totalG90 = BigDecimal.ZERO;
        BigDecimal totalB5 = BigDecimal.ZERO;

        for (ResumenDia resumen : resumenPorFecha.values()) {
            BigDecimal totalDia = resumen.galonesG90.add(
                    resumen.galonesB5
            );

            modeloGalones.addRow(new Object[] {
                    resumen.fecha.format(FORMATO_FECHA),
                    formatearGalones(resumen.galonesG90),
                    formatearGalones(resumen.galonesB5),
                    formatearGalones(totalDia),
                    obtenerEstadoBoleteo(resumen.fecha)
            });

            totalG90 = totalG90.add(resumen.galonesG90);
            totalB5 = totalB5.add(resumen.galonesB5);
        }

        BigDecimal totalGeneral = totalG90.add(totalB5);

        lblTotalG90.setText(formatearGalones(totalG90));
        lblTotalB5.setText(formatearGalones(totalB5));
        lblTotalGalones.setText(formatearGalones(totalGeneral));
        lblDiasRegistrados.setText(String.valueOf(resumenPorFecha.size()));

        String periodoTexto = obtenerTextoSeleccionado();
        if (periodoTexto.isEmpty()) {
            periodoTexto = "SIN PERÍODO";
        }

        lblDetallePeriodo.setText(
                "  " + periodoTexto
                + "  |  " + resumenPorFecha.size() + " DÍAS"
                + "  |  " + registrosIncluidos + " TURNOS / CORTES SUMADOS"
        );
    }

    private static List<RegistroGalones> leerRegistros(Path archivo)
            throws IOException {

        List<RegistroGalones> encontrados =
                new ArrayList<RegistroGalones>();

        RegistroGalones actual = null;
        String seccionActual = "";

        try (BufferedReader lector = Files.newBufferedReader(
                archivo,
                StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = lector.readLine()) != null) {
                String limpia = linea.trim();

                if ("========== REGISTRO_TURNO ==========".equals(limpia)) {
                    actual = new RegistroGalones();
                    seccionActual = "";
                    continue;
                }

                if ("========== FIN_REGISTRO_TURNO ==========".equals(limpia)) {
                    agregarSiEsValido(encontrados, actual);
                    actual = null;
                    seccionActual = "";
                    continue;
                }

                if (actual == null || limpia.isEmpty()) {
                    continue;
                }

                if (limpia.startsWith("[") && limpia.endsWith("]")) {
                    seccionActual = limpia.substring(1, limpia.length() - 1)
                            .trim()
                            .toUpperCase(LOCALE_PERU);
                    continue;
                }

                int posicionIgual = linea.indexOf('=');

                if (posicionIgual < 0) {
                    continue;
                }

                String clave = linea.substring(0, posicionIgual)
                        .trim()
                        .toUpperCase(LOCALE_PERU);
                String valor = linea.substring(posicionIgual + 1).trim();

                actual.agregar(seccionActual, clave, valor);
            }

            agregarSiEsValido(encontrados, actual);
        }

        return encontrados;
    }

    /**
     * Lee solamente los bloques RESULTADO_BOLETEO escritos después de un
     * cierre definitivo. Un intento con error no puede borrar un resultado
     * correcto que ya exista para la misma fecha.
     */
    private static Map<LocalDate, String> leerEstadosBoleteo(Path archivo)
            throws IOException {

        Map<LocalDate, String> estados =
                new LinkedHashMap<LocalDate, String>();

        boolean dentroResultado = false;
        String fechaTexto = "";
        String estadoTexto = "";

        try (BufferedReader lector = Files.newBufferedReader(
                archivo,
                StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = lector.readLine()) != null) {
                String limpia = linea.trim();

                if ("========== RESULTADO_BOLETEO =========="
                        .equals(limpia)) {
                    dentroResultado = true;
                    fechaTexto = "";
                    estadoTexto = "";
                    continue;
                }

                if ("========== FIN_RESULTADO_BOLETEO =========="
                        .equals(limpia)) {
                    if (dentroResultado) {
                        registrarEstadoBoleteo(
                                estados,
                                fechaTexto,
                                estadoTexto
                        );
                    }

                    dentroResultado = false;
                    fechaTexto = "";
                    estadoTexto = "";
                    continue;
                }

                if (!dentroResultado) {
                    continue;
                }

                int posicionIgual = linea.indexOf('=');
                if (posicionIgual < 0) {
                    continue;
                }

                String clave = linea.substring(0, posicionIgual)
                        .trim()
                        .toUpperCase(LOCALE_PERU);
                String valor = linea.substring(posicionIgual + 1).trim();

                if ("FECHA_OPERATIVA".equals(clave)) {
                    fechaTexto = valor;
                } else if ("ESTADO".equals(clave)) {
                    estadoTexto = valor;
                }
            }
        }

        return estados;
    }

    private static void registrarEstadoBoleteo(
            Map<LocalDate, String> estados,
            String fechaTexto,
            String estadoTexto) {

        LocalDate fecha;

        try {
            fecha = LocalDate.parse(fechaTexto, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            return;
        }

        String estado = estadoTexto == null
                ? ""
                : estadoTexto.trim().toUpperCase(LOCALE_PERU);

        if ("BOLETEADO_CORRECTAMENTE".equals(estado)) {
            estados.put(fecha, BOLETEADO_SI);
        } else if ("ERROR_BOLETEO".equals(estado)
                && !BOLETEADO_SI.equals(estados.get(fecha))) {
            estados.put(fecha, BOLETEADO_ERROR);
        }
    }

    private String obtenerEstadoBoleteo(LocalDate fecha) {
        String estado = boleteoPorFecha.get(fecha);
        return estado == null ? BOLETEADO_NO : estado;
    }

    private static void agregarSiEsValido(
            List<RegistroGalones> encontrados,
            RegistroGalones registro) {

        if (registro == null) {
            return;
        }

        registro.completarDatos();

        if (registro.fechaOperativa != null) {
            encontrados.add(registro);
        }
    }

    private YearMonth obtenerPeriodoSeleccionado() {
        return periodosPorTexto.get(obtenerTextoSeleccionado());
    }

    private String obtenerTextoSeleccionado() {
        Object seleccionado = cmbPeriodo.getSelectedItem();
        return seleccionado == null ? "" : seleccionado.toString().trim();
    }

    private boolean contieneOpcion(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return false;
        }

        for (int i = 0; i < cmbPeriodo.getItemCount(); i++) {
            if (texto.equals(cmbPeriodo.getItemAt(i))) {
                return true;
            }
        }

        return false;
    }

    private Path obtenerArchivoTurnos() {
        return Paths.get(
                System.getProperty("user.dir"),
                "datos",
                "turnos.txt"
        ).toAbsolutePath().normalize();
    }

    private void limpiarFiltroYReporte() {
        actualizandoFiltro = true;
        cmbPeriodo.removeAllItems();
        actualizandoFiltro = false;
        modeloGalones.setRowCount(0);
        limpiarTotales();
        lblDetallePeriodo.setText("SIN DATOS PARA MOSTRAR");
    }

    private void limpiarTotales() {
        lblTotalG90.setText("0.000");
        lblTotalB5.setText("0.000");
        lblTotalGalones.setText("0.000");
        lblDiasRegistrados.setText("0");
    }

    private static BigDecimal numero(String texto) {
        if (texto == null) {
            return BigDecimal.ZERO;
        }

        String limpio = texto.trim()
                .replace("S/", "")
                .replace("s/", "")
                .replace(" ", "");

        if (limpio.isEmpty()) {
            return BigDecimal.ZERO;
        }

        if (limpio.contains(",") && limpio.contains(".")) {
            limpio = limpio.replace(",", "");
        } else if (limpio.contains(",")) {
            limpio = limpio.replace(',', '.');
        }

        try {
            return new BigDecimal(limpio);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private static String formatearGalones(BigDecimal cantidad) {
        if (cantidad == null) {
            cantidad = BigDecimal.ZERO;
        }

        return cantidad.setScale(3, RoundingMode.HALF_UP).toPlainString();
    }

    private static final class RegistroGalones {
        private final Map<String, String> valores =
                new LinkedHashMap<String, String>();

        private LocalDate fechaOperativa;
        private BigDecimal galonesG90 = BigDecimal.ZERO;
        private BigDecimal galonesB5 = BigDecimal.ZERO;

        private void agregar(String seccion, String clave, String valor) {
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

        private void completarDatos() {
            try {
                fechaOperativa = LocalDate.parse(
                        get("DATOS_GENERALES", "FECHA_OPERATIVA"),
                        FORMATO_FECHA
                );
            } catch (DateTimeParseException e) {
                fechaOperativa = null;
            }

            String totalG90 = get("HOROMETROS", "GALONES_TOTAL_G90");
            String totalB5 = get("HOROMETROS", "GALONES_TOTAL_B5");

            if (!totalG90.isEmpty()) {
                galonesG90 = numero(totalG90);
            } else {
                galonesG90 = numero(get(
                        "HOROMETROS",
                        "BLOQUE1_G90_GALONES"
                )).add(numero(get(
                        "HOROMETROS",
                        "BLOQUE4_G90_GALONES"
                ))).add(numero(get(
                        "HOROMETROS",
                        "BLOQUE5_G90_S2_L1_GALONES"
                )));
            }

            if (!totalB5.isEmpty()) {
                galonesB5 = numero(totalB5);
            } else {
                galonesB5 = numero(get(
                        "HOROMETROS",
                        "BLOQUE2_PETROLEO_S1_L1_GALONES"
                )).add(numero(get(
                        "HOROMETROS",
                        "BLOQUE3_PETROLEO_S1_L2_GALONES"
                ))).add(numero(get(
                        "HOROMETROS",
                        "BLOQUE6_PETROLEO_S2_L2_GALONES"
                )));
            }
        }
    }

    private static final class ResumenDia {
        private final LocalDate fecha;
        private BigDecimal galonesG90 = BigDecimal.ZERO;
        private BigDecimal galonesB5 = BigDecimal.ZERO;
        private int cantidadRegistros;

        private ResumenDia(LocalDate fecha) {
            this.fecha = fecha;
        }
    }

    private static final class RendererFilas
            extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        private RendererFilas() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(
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
            setFont(new Font("Arial", Font.BOLD, 18));

            if (!isSelected) {
                setForeground(COLOR_TEXTO);

                if (row % 2 == 0) {
                    setBackground(Color.WHITE);
                } else {
                    setBackground(new Color(243, 248, 251));
                }

                if (column == 1) {
                    setBackground(new Color(241, 248, 234));
                } else if (column == 2) {
                    setBackground(new Color(254, 240, 229));
                } else if (column == 3) {
                    setBackground(new Color(231, 241, 250));
                } else if (column == 4) {
                    String estado = value == null
                            ? BOLETEADO_NO
                            : value.toString().trim();

                    if (BOLETEADO_SI.equals(estado)) {
                        setBackground(new Color(220, 242, 224));
                        setForeground(new Color(35, 112, 55));
                    } else if (BOLETEADO_ERROR.equals(estado)) {
                        setBackground(new Color(255, 225, 225));
                        setForeground(new Color(178, 45, 45));
                    } else {
                        setBackground(new Color(255, 244, 204));
                        setForeground(new Color(135, 93, 20));
                    }
                }
            }

            return this;
        }
    }
}