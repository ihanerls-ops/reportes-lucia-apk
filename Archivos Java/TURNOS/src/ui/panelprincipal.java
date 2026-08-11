package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Panel principal de Estaciones Lucia S.A.C.
 *
 * Diseñado para una pantalla de 1366 x 768 y con controles grandes para que
 * sea fácil de utilizar. Se usan componentes Swing normales y setBounds para
 * que el diseño continúe siendo editable desde Eclipse WindowBuilder.
 */
public class panelprincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String URL_FACTURA =
            "https://estacioneslucia.01034.nova-system.vip/admin/sale/create";

    private static final Color COLOR_FONDO = new Color(244, 248, 251);
    private static final Color COLOR_AZUL_OSCURO = new Color(48, 84, 121);
    private static final Color COLOR_TEXTO = new Color(38, 51, 61);
    private static final Color COLOR_BORDE = new Color(173, 192, 204);

    private static final Color COLOR_TURNO = new Color(224, 243, 232);
    private static final Color COLOR_TURNO_ACTIVO = new Color(207, 235, 220);
    private static final Color COLOR_TURNO_BORDE = new Color(72, 151, 119);

    private static final Color COLOR_GALONES = new Color(226, 239, 251);
    private static final Color COLOR_GALONES_ACTIVO = new Color(207, 228, 247);
    private static final Color COLOR_GALONES_BORDE = new Color(75, 124, 174);

    private static final Color COLOR_FACTURA = new Color(255, 236, 220);
    private static final Color COLOR_FACTURA_ACTIVO = new Color(250, 220, 197);
    private static final Color COLOR_FACTURA_BORDE = new Color(196, 115, 67);

    private JPanel contentPane;
    private JButton btnTurno;
    private JButton btnGalones;
    private JButton btnFactura;
    private JButton btnSalir;
    private JLabel lblFechaHora;
    private JLabel lblEstado;

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    panelprincipal frame = new panelprincipal();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public panelprincipal() {
        setTitle("Estaciones Lucia S.A.C. - Panel principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(0, 0, 1366, 728);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);

        contentPane = new JPanel();
        contentPane.setBackground(COLOR_FONDO);
        contentPane.setBorder(new EmptyBorder(0, 0, 0, 0));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        crearCabecera();
        crearBotonesPrincipales();
        crearPieDePagina();
        configurarAcciones();
        iniciarReloj();
    }

    private void crearCabecera() {
        JPanel panelCabecera = new JPanel();
        panelCabecera.setBackground(Color.WHITE);
        panelCabecera.setBorder(BorderFactory.createLineBorder(
                new Color(190, 208, 219), 1));
        panelCabecera.setBounds(18, 12, 1312, 112);
        panelCabecera.setLayout(null);
        contentPane.add(panelCabecera);

        JLabel lblEmpresa = new JLabel("EL", SwingConstants.CENTER);
        lblEmpresa.setOpaque(true);
        lblEmpresa.setBackground(new Color(223, 238, 229));
        lblEmpresa.setForeground(new Color(53, 126, 96));
        lblEmpresa.setFont(new Font("Arial", Font.BOLD, 31));
        lblEmpresa.setBorder(BorderFactory.createLineBorder(
                new Color(88, 157, 128), 2));
        lblEmpresa.setBounds(24, 17, 78, 78);
        panelCabecera.add(lblEmpresa);

        JLabel lblTitulo = new JLabel(
                "PANEL PRINCIPAL",
                SwingConstants.CENTER
        );
        lblTitulo.setForeground(COLOR_AZUL_OSCURO);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 30));
        lblTitulo.setBounds(190, 16, 900, 42);
        panelCabecera.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(
                "ESTACIONES LUCIA S.A.C.",
                SwingConstants.CENTER
        );
        lblSubtitulo.setForeground(new Color(79, 94, 105));
        lblSubtitulo.setFont(new Font("Arial", Font.BOLD, 17));
        lblSubtitulo.setBounds(190, 59, 900, 28);
        panelCabecera.add(lblSubtitulo);

        lblFechaHora = new JLabel("", SwingConstants.CENTER);
        lblFechaHora.setOpaque(true);
        lblFechaHora.setBackground(new Color(237, 244, 248));
        lblFechaHora.setForeground(COLOR_TEXTO);
        lblFechaHora.setFont(new Font("Arial", Font.BOLD, 14));
        lblFechaHora.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        lblFechaHora.setBounds(1090, 29, 200, 52);
        panelCabecera.add(lblFechaHora);
    }

    private void crearBotonesPrincipales() {
        JLabel lblIndicacion = new JLabel(
                "SELECCIONE EL MÓDULO QUE DESEA UTILIZAR",
                SwingConstants.CENTER
        );
        lblIndicacion.setForeground(COLOR_TEXTO);
        lblIndicacion.setFont(new Font("Arial", Font.BOLD, 18));
        lblIndicacion.setBounds(18, 137, 1312, 34);
        contentPane.add(lblIndicacion);

        btnTurno = crearBotonModulo(
                "<html><center>"
                + "<span style='font-size:32px'>TURNO</span><br><br>"
                + "<span style='font-size:16px'>Registrar, cerrar y consultar turnos</span><br><br>"
                + "<span style='font-size:14px'>ABRIR MÓDULO</span>"
                + "</center></html>",
                COLOR_TURNO,
                COLOR_TURNO_ACTIVO,
                COLOR_TURNO_BORDE
        );
        btnTurno.setBounds(25, 181, 418, 345);
        contentPane.add(btnTurno);

        btnGalones = crearBotonModulo(
                "<html><center>"
                + "<span style='font-size:32px'>GALONES</span><br><br>"
                + "<span style='font-size:16px'>Control y medición de los tanques</span><br><br>"
                + "<span style='font-size:14px'>ABRIR MÓDULO</span>"
                + "</center></html>",
                COLOR_GALONES,
                COLOR_GALONES_ACTIVO,
                COLOR_GALONES_BORDE
        );
        btnGalones.setBounds(465, 181, 418, 345);
        contentPane.add(btnGalones);

        btnFactura = crearBotonModulo(
                "<html><center>"
                + "<span style='font-size:32px'>FACTURA</span><br><br>"
                + "<span style='font-size:16px'>Abrir facturación en Nova</span><br><br>"
                + "<span style='font-size:14px'>ABRIR MÓDULO</span>"
                + "</center></html>",
                COLOR_FACTURA,
                COLOR_FACTURA_ACTIVO,
                COLOR_FACTURA_BORDE
        );
        btnFactura.setBounds(905, 181, 418, 345);
        contentPane.add(btnFactura);
    }

    private JButton crearBotonModulo(
            String texto,
            final Color colorNormal,
            final Color colorActivo,
            Color colorBorde) {

        final JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 20));
        boton.setForeground(COLOR_TEXTO);
        boton.setBackground(colorNormal);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Border bordeExterior = BorderFactory.createLineBorder(colorBorde, 3);
        Border espacioInterior = BorderFactory.createEmptyBorder(18, 18, 18, 18);
        boton.setBorder(BorderFactory.createCompoundBorder(
                bordeExterior,
                espacioInterior
        ));

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(colorActivo);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(colorNormal);
            }
        });

        return boton;
    }

    private void crearPieDePagina() {
        JPanel panelPie = new JPanel();
        panelPie.setBackground(Color.WHITE);
        panelPie.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        panelPie.setBounds(18, 548, 1312, 105);
        panelPie.setLayout(null);
        contentPane.add(panelPie);

        lblEstado = new JLabel(
                "SISTEMA LISTO - SELECCIONE UNA OPCIÓN",
                SwingConstants.LEFT
        );
        lblEstado.setOpaque(true);
        lblEstado.setBackground(new Color(237, 247, 240));
        lblEstado.setForeground(new Color(49, 105, 76));
        lblEstado.setFont(new Font("Arial", Font.BOLD, 15));
        lblEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(166, 201, 178), 1),
                BorderFactory.createEmptyBorder(0, 18, 0, 10)
        ));
        lblEstado.setBounds(20, 20, 1010, 62);
        panelPie.add(lblEstado);

        btnSalir = new JButton("SALIR");
        btnSalir.setFont(new Font("Arial", Font.BOLD, 17));
        btnSalir.setForeground(new Color(126, 58, 58));
        btnSalir.setBackground(new Color(252, 228, 228));
        btnSalir.setFocusPainted(false);
        btnSalir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSalir.setBorder(BorderFactory.createLineBorder(
                new Color(191, 103, 103), 2));
        btnSalir.setBounds(1050, 20, 240, 62);
        panelPie.add(btnSalir);
    }

    private void configurarAcciones() {
        btnTurno.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirModuloJava("ui.GrifoTurnoApp", "TURNO");
            }
        });

        btnGalones.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirModuloJava("ui.ControlGalonajes", "GALONES");
            }
        });

        btnFactura.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirFacturacionNova();
            }
        });

        btnSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmarSalida();
            }
        });
    }

    private void abrirModuloJava(String nombreClase, String nombreModulo) {
        lblEstado.setText("ABRIENDO MÓDULO " + nombreModulo + "...");

        try {
            Class<?> claseModulo = Class.forName(nombreClase);
            Object instancia = claseModulo.getDeclaredConstructor().newInstance();

            if (!(instancia instanceof JFrame)) {
                throw new IllegalStateException(
                        "La clase " + nombreClase + " no es una ventana JFrame."
                );
            }

            final JFrame ventanaModulo = (JFrame) instancia;
            ventanaModulo.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            ventanaModulo.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    panelprincipal.this.setVisible(true);
                    panelprincipal.this.toFront();
                    lblEstado.setText("SISTEMA LISTO - SELECCIONE UNA OPCIÓN");
                }
            });

            setVisible(false);
            ventanaModulo.setLocationRelativeTo(null);
            ventanaModulo.setVisible(true);

        } catch (Exception e) {
            lblEstado.setText("NO SE PUDO ABRIR EL MÓDULO " + nombreModulo);
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo abrir el módulo " + nombreModulo + ".\n\n"
                    + "Verifique que exista la clase:\n"
                    + nombreClase + "\n\n"
                    + "Detalle: " + obtenerMensajeError(e),
                    "Error al abrir " + nombreModulo,
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void abrirFacturacionNova() {
        lblEstado.setText("ABRIENDO FACTURACIÓN NOVA...");

        try {
            URI direccion = new URI(URL_FACTURA);

            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(direccion);
            } else if (System.getProperty("os.name")
                    .toLowerCase().contains("win")) {
                new ProcessBuilder(
                        "cmd",
                        "/c",
                        "start",
                        "",
                        URL_FACTURA
                ).start();
            } else {
                throw new IllegalStateException(
                        "El equipo no permite abrir el navegador automáticamente."
                );
            }

            lblEstado.setText("FACTURACIÓN NOVA ABIERTA EN EL NAVEGADOR");

        } catch (Exception e) {
            lblEstado.setText("NO SE PUDO ABRIR FACTURACIÓN NOVA");
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo abrir la pantalla de facturación.\n\n"
                    + "Detalle: " + obtenerMensajeError(e),
                    "Error al abrir FACTURA",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void confirmarSalida() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿DESEA CERRAR EL SISTEMA?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    private void iniciarReloj() {
        final DateTimeFormatter formato = DateTimeFormatter.ofPattern(
                "dd/MM/yyyy  HH:mm:ss"
        );

        ActionListener actualizar = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lblFechaHora.setText(
                        "<html><center>FECHA Y HORA<br>"
                        + LocalDateTime.now().format(formato)
                        + "</center></html>"
                );
            }
        };

        actualizar.actionPerformed(null);
        Timer reloj = new Timer(1000, actualizar);
        reloj.start();
    }

    private String obtenerMensajeError(Exception e) {
        Throwable causa = e;

        while (causa.getCause() != null) {
            causa = causa.getCause();
        }

        String mensaje = causa.getMessage();
        return mensaje == null || mensaje.trim().isEmpty()
                ? causa.getClass().getSimpleName()
                : mensaje;
    }
}