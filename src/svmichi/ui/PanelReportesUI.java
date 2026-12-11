package svmichi.ui;

import svmichi.model.Usuario;
import svmichi.controladores.ImagenesUtil;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Vista para el Reporte de Ventas. Contiene una sección scrolleable para los
 * gráficos y un panel lateral fijo. Incluye diálogos de confirmación estéticos
 * para aplicar filtros y exportar.
 */
public class PanelReportesUI extends JPanel {

    // Paleta de colores ESTRICTA del sistema SV-Michi
    public static final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");   // Rosa Intenso
    public static final Color COLOR_SECUNDARIO = Color.decode("#FFD1E8"); // Rosa Pastel
    public static final Color COLOR_ACENTO = Color.decode("#BDBCBC");     // Gris
    public static final Color COLOR_TEXTO = Color.decode("#333333");      // Negro Carbón
    public static final Color FONDO_GENERAL = Color.decode("#FFFFFF");    // Blanco Puro
    public static final Color VERDE_GANANCIA = new Color(40, 167, 69);    // Verde para caja de ganancias

    // Tipografías
    public static final Font FONT_TITULO_PANEL = new Font("Verdana", Font.BOLD, 26);
    public static final Font FONT_SUBTITULO = new Font("Verdana", Font.BOLD, 16);
    public static final Font FONT_TEXTO = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font FONT_GANANCIA = new Font("Verdana", Font.BOLD, 36);
    public static final Font FONT_BOTON = new Font("Segoe UI", Font.BOLD, 14);

    // Componentes expuestos para el controlador
    private JLabel lblGananciasTotales;
    private JPanel pnlGraficoBarras;
    private JPanel pnlGraficoPastel;
    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JButton btnAplicarFiltros;
    private JButton btnExportarReporte;

    public PanelReportesUI(Usuario usuarioLogueado) {
        setLayout(new BorderLayout(25, 20));
        setBackground(COLOR_SECUNDARIO);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. Cabecera dinámica
        add(crearCabecera(usuarioLogueado), BorderLayout.NORTH);

        // 2. Cuerpo Principal
        JPanel pnlCuerpo = new JPanel(new BorderLayout(25, 0));
        pnlCuerpo.setOpaque(false);

        pnlCuerpo.add(crearSeccionGraficosScroll(), BorderLayout.CENTER);
        pnlCuerpo.add(crearSeccionFiltros(), BorderLayout.EAST);

        add(pnlCuerpo, BorderLayout.CENTER);
    }

    private JPanel crearCabecera(Usuario usuario) {
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        pnlCabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Reporte de Ventas");
        lblTitulo.setFont(FONT_TITULO_PANEL);
        lblTitulo.setForeground(COLOR_TEXTO);

        JPanel pnlUsuarioInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlUsuarioInfo.setOpaque(false);

        String nombreDisplay = (usuario != null) ? usuario.getNombre() + " " + usuario.getApellido() : "Admin Usuario";
        JLabel lblSaludo = new JLabel("Hola, " + nombreDisplay);
        lblSaludo.setFont(FONT_TEXTO);
        lblSaludo.setForeground(COLOR_TEXTO);

        JLabel lblIconoUser = new JLabel();
        lblIconoUser.setIcon(ImagenesUtil.cargar("/Resources/Iconos/User.png", 40, 40));

        pnlUsuarioInfo.add(lblSaludo);
        pnlUsuarioInfo.add(lblIconoUser);

        pnlCabecera.add(lblTitulo, BorderLayout.WEST);
        pnlCabecera.add(pnlUsuarioInfo, BorderLayout.EAST);

        return pnlCabecera;
    }

    private JScrollPane crearSeccionGraficosScroll() {
        PanelRedondeado pnlTarjetaContenido = new PanelRedondeado(25, FONDO_GENERAL);
        pnlTarjetaContenido.setBackground(FONDO_GENERAL);
        pnlTarjetaContenido.setLayout(new BoxLayout(pnlTarjetaContenido, BoxLayout.Y_AXIS));
        pnlTarjetaContenido.setBorder(new EmptyBorder(30, 40, 30, 40));

        pnlTarjetaContenido.add(crearCajaGanancias());
        pnlTarjetaContenido.add(Box.createVerticalStrut(40));

        pnlTarjetaContenido.add(crearEncabezadoSeccion("TOP 5 PRODUCTOS MÁS VENDIDOS", "/Resources/Iconos/Product.png"));
        pnlTarjetaContenido.add(Box.createVerticalStrut(15));

        pnlGraficoBarras = new JPanel(new BorderLayout());
        pnlGraficoBarras.setOpaque(false);
        pnlGraficoBarras.setPreferredSize(new Dimension(600, 350));
        pnlGraficoBarras.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        pnlTarjetaContenido.add(pnlGraficoBarras);

        pnlTarjetaContenido.add(Box.createVerticalStrut(50));

        pnlTarjetaContenido.add(crearEncabezadoSeccion("VENTAS POR CATEGORÍA", "/Resources/Iconos/Categoria.png"));
        pnlTarjetaContenido.add(Box.createVerticalStrut(15));

        pnlGraficoPastel = new JPanel(new BorderLayout());
        pnlGraficoPastel.setOpaque(false);
        pnlGraficoPastel.setPreferredSize(new Dimension(600, 350));
        pnlGraficoPastel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        pnlTarjetaContenido.add(pnlGraficoPastel);

        JScrollPane scroll = new JScrollPane(pnlTarjetaContenido);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        return scroll;
    }

    private JPanel crearCajaGanancias() {
        PanelRedondeado cajaVerde = new PanelRedondeado(20, VERDE_GANANCIA);
        cajaVerde.setBackground(new Color(245, 255, 245));
        cajaVerde.setLayout(new BorderLayout());
        cajaVerde.setBorder(new EmptyBorder(20, 25, 20, 25));
        cajaVerde.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel pnlTextos = new JPanel();
        pnlTextos.setLayout(new BoxLayout(pnlTextos, BoxLayout.Y_AXIS));
        pnlTextos.setOpaque(false);

        JLabel lblTituloCaja = new JLabel("GANANCIAS TOTALES DEL PERIODO:");
        lblTituloCaja.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTituloCaja.setForeground(COLOR_TEXTO);

        lblGananciasTotales = new JLabel("$0.00");
        lblGananciasTotales.setFont(FONT_GANANCIA);
        lblGananciasTotales.setForeground(VERDE_GANANCIA);

        pnlTextos.add(lblTituloCaja);
        pnlTextos.add(Box.createVerticalStrut(5));
        pnlTextos.add(lblGananciasTotales);

        JLabel lblIconoEstadistica = new JLabel();
        lblIconoEstadistica.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Graficos.png", 50, 50));

        cajaVerde.add(pnlTextos, BorderLayout.WEST);
        cajaVerde.add(lblIconoEstadistica, BorderLayout.EAST);

        return cajaVerde;
    }

    private JPanel crearEncabezadoSeccion(String titulo, String rutaIcono) {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnl.setOpaque(false);
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel icono = new JLabel(ImagenesUtil.cargar(rutaIcono, 24, 24));
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(FONT_SUBTITULO);
        lbl.setForeground(COLOR_TEXTO);

        pnl.add(icono);
        pnl.add(lbl);
        return pnl;
    }

    private JPanel crearSeccionFiltros() {
        // Uso de BorderLayout para separar la sección superior (Inputs) de la inferior (Exportar)
        JPanel pnlFiltros = new JPanel(new BorderLayout());
        pnlFiltros.setOpaque(false);
        pnlFiltros.setPreferredSize(new Dimension(300, 0));

        // --- SECCIÓN SUPERIOR (Inputs y Botón Aplicar) ---
        JPanel pnlTop = new JPanel();
        pnlTop.setLayout(new BoxLayout(pnlTop, BoxLayout.Y_AXIS));
        pnlTop.setOpaque(false);

        JPanel pnlTituloFiltros = crearEncabezadoSeccion("FILTROS DE REPORTE", "/Resources/Iconos/Calendar.png");
        pnlTop.add(pnlTituloFiltros);
        pnlTop.add(Box.createVerticalStrut(25));

        JLabel lblDesde = new JLabel("Desde:");
        lblDesde.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDesde.setForeground(COLOR_TEXTO);
        lblDesde.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlTop.add(lblDesde);
        pnlTop.add(Box.createVerticalStrut(8));

        txtFechaInicio = crearInputFecha("dd/MM/aaaa");
        pnlTop.add(txtFechaInicio.getParent());
        pnlTop.add(Box.createVerticalStrut(20));

        JLabel lblHasta = new JLabel("Hasta:");
        lblHasta.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblHasta.setForeground(COLOR_TEXTO);
        lblHasta.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlTop.add(lblHasta);
        pnlTop.add(Box.createVerticalStrut(8));

        txtFechaFin = crearInputFecha("dd/MM/aaaa");
        pnlTop.add(txtFechaFin.getParent());
        pnlTop.add(Box.createVerticalStrut(30));

        btnAplicarFiltros = new BotonRedondeado("APLICAR FILTROS", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 20);
        btnAplicarFiltros.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50)); // Altura mejorada
        btnAplicarFiltros.setPreferredSize(new Dimension(Integer.MAX_VALUE, 50));
        btnAplicarFiltros.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Check.png", 20, 20));
        btnAplicarFiltros.setIconTextGap(10);
        pnlTop.add(btnAplicarFiltros);

        pnlFiltros.add(pnlTop, BorderLayout.NORTH);

        // --- SECCIÓN INFERIOR (Botón Exportar anclado al fondo) ---
        btnExportarReporte = new BotonRedondeado("EXPORTAR REPORTE", FONDO_GENERAL, COLOR_PRIMARIO, COLOR_PRIMARIO, 20);
        btnExportarReporte.setPreferredSize(new Dimension(Integer.MAX_VALUE, 50)); // Altura mejorada
        btnExportarReporte.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Descargar.png", 20, 20));
        btnExportarReporte.setIconTextGap(10);

        pnlFiltros.add(btnExportarReporte, BorderLayout.SOUTH);

        return pnlFiltros;
    }

    private JTextField crearInputFecha(String placeholder) {
        // Uso de PanelRedondeado para que las esquinas respeten el borde curvo
        PanelRedondeado pnlInput = new PanelRedondeado(15, COLOR_ACENTO);
        pnlInput.setLayout(new BorderLayout(10, 0));
        pnlInput.setBackground(FONDO_GENERAL);
        pnlInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45)); // Altura ajustada
        pnlInput.setPreferredSize(new Dimension(Integer.MAX_VALUE, 45));
        pnlInput.setBorder(new EmptyBorder(5, 15, 5, 15));
        pnlInput.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel iconCalendario = new JLabel(ImagenesUtil.cargar("/Resources/Iconos/Apartados.png", 18, 18));

        // JTextField con Placeholder (Hint) nativo simulado gráficamente
        JTextField txt = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Si está vacío, dibuja el texto gris de fondo
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(COLOR_ACENTO);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    int y = (getHeight() - g.getFontMetrics().getHeight()) / 2 + g.getFontMetrics().getAscent();
                    g2.drawString(placeholder, 2, y);
                    g2.dispose();
                }
            }
        };

        // Repinta cuando gana/pierde el foco para mostrar/ocultar el placeholder
        txt.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                txt.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                txt.repaint();
            }
        });

        txt.setFont(FONT_INPUT);
        txt.setForeground(COLOR_TEXTO);
        txt.setBorder(null);
        txt.setOpaque(false);

        pnlInput.add(iconCalendario, BorderLayout.WEST);
        pnlInput.add(txt, BorderLayout.CENTER);

        return txt;
    }

    // --- GETTERS PARA EL CONTROLADOR ---
    public JLabel getLblGananciasTotales() {
        return lblGananciasTotales;
    }

    public JPanel getPnlGraficoBarras() {
        return pnlGraficoBarras;
    }

    public JPanel getPnlGraficoPastel() {
        return pnlGraficoPastel;
    }

    public JTextField getTxtFechaInicio() {
        return txtFechaInicio;
    }

    public JTextField getTxtFechaFin() {
        return txtFechaFin;
    }

    public JButton getBtnAplicarFiltros() {
        return btnAplicarFiltros;
    }

    public JButton getBtnExportarReporte() {
        return btnExportarReporte;
    }

    // =========================================================================
    // GENERADORES DE DIÁLOGOS ESTÉTICOS PARA CONFIRMACIONES
    // =========================================================================
    public static boolean mostrarConfirmacionFiltros(Frame parent, String fechaInicio, String fechaFin) {
        String mensaje = "<html><div style='text-align: center; color: #666666;'>"
                + "¿Deseas actualizar los gráficos con<br>el nuevo periodo seleccionado?</div></html>";
        return mostrarConfirmacionAccion(parent, "¿Aplicar Filtros?", mensaje, fechaInicio, fechaFin, "SÍ, APLICAR", "/Resources/Iconos/Advertencia.png");
    }

    public static boolean mostrarConfirmacionExportar(Frame parent, String fechaInicio, String fechaFin) {
        String mensaje = "<html><div style='text-align: center; color: #666666;'>"
                + "Se generará un documento PDF/Excel con<br>el reporte del periodo seleccionado.</div></html>";
        return mostrarConfirmacionAccion(parent, "¿Exportar Reporte?", mensaje, fechaInicio, fechaFin, "SÍ, EXPORTAR", "/Resources/Iconos/Advertencia.png");
    }

    private static boolean mostrarConfirmacionAccion(Frame parent, String tituloStr, String mensajeHtml, String desde, String hasta, String textoBtnConfirmar, String rutaIcono) {
        final boolean[] confirmado = {false};

        JDialog dialog = new JDialog(parent, true);
        dialog.setUndecorated(true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(parent);
        dialog.setBackground(new Color(0, 0, 0, 0));

        PanelRedondeado pnlFondo = new PanelRedondeado(25, COLOR_ACENTO);
        pnlFondo.setBackground(FONDO_GENERAL);
        pnlFondo.setLayout(new BorderLayout());
        pnlFondo.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel pnlCentro = new JPanel();
        pnlCentro.setLayout(new BoxLayout(pnlCentro, BoxLayout.Y_AXIS));
        pnlCentro.setOpaque(false);

        JLabel lblIcono = new JLabel(ImagenesUtil.cargar(rutaIcono, 70, 70));
        lblIcono.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- CORRECCIÓN DE ALINEACIÓN APLICADA AQUÍ ---
        JLabel lblTitulo = new JLabel(tituloStr, SwingConstants.CENTER);
        lblTitulo.setFont(FONT_SUBTITULO);
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblMensaje = new JLabel(mensajeHtml, SwingConstants.CENTER);
        lblMensaje.setFont(FONT_TEXTO);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel pnlDetalles = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        pnlDetalles.setOpaque(false);
        JLabel lblFechas = new JLabel("Periodo: " + desde + " - " + hasta, SwingConstants.CENTER);
        lblFechas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFechas.setForeground(COLOR_PRIMARIO);
        pnlDetalles.add(lblFechas);

        pnlCentro.add(lblIcono);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(lblTitulo);
        pnlCentro.add(Box.createVerticalStrut(15));
        pnlCentro.add(lblMensaje);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(pnlDetalles);

        JPanel pnlBotones = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlBotones.setOpaque(false);
        pnlBotones.setBorder(new EmptyBorder(25, 0, 0, 0));

        BotonRedondeado btnCancelar = new BotonRedondeado("CANCELAR", FONDO_GENERAL, COLOR_ACENTO, COLOR_TEXTO, 20);
        btnCancelar.setPreferredSize(new Dimension(0, 45));
        btnCancelar.addActionListener(e -> {
            confirmado[0] = false;
            dialog.dispose();
        });

        BotonRedondeado btnConfirmar = new BotonRedondeado(textoBtnConfirmar, COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 20);
        btnConfirmar.setPreferredSize(new Dimension(0, 45));
        btnConfirmar.addActionListener(e -> {
            confirmado[0] = true;
            dialog.dispose();
        });

        pnlBotones.add(btnCancelar);
        pnlBotones.add(btnConfirmar);

        pnlFondo.add(pnlCentro, BorderLayout.CENTER);
        pnlFondo.add(pnlBotones, BorderLayout.SOUTH);

        dialog.add(pnlFondo);
        dialog.setVisible(true);

        return confirmado[0];
    }

    // =========================================================================
    // CLASES INTERNAS DE UTILIDAD GRÁFICA (Estilos Públicos Estáticos)
    // =========================================================================
    public static class BordeRedondeado extends AbstractBorder {

        private int radio;
        private Color color;

        public BordeRedondeado(int radio, Color color) {
            this.radio = radio;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, width - 1, height - 1, radio, radio);
            g2.dispose();
        }
    }

    public static class BotonRedondeado extends JButton {

        private Color fondo;
        private Color borde;
        private int radio;

        public BotonRedondeado(String texto, Color fondo, Color borde, Color textoColor, int radio) {
            super(texto);
            this.fondo = fondo;
            this.borde = borde;
            this.radio = radio;
            setFont(FONT_BOTON);
            setForeground(textoColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? fondo.darker() : fondo);
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radio, radio);
            super.paintComponent(g);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            if (borde != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(borde);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radio, radio);
                g2.dispose();
            }
        }
    }

    public static class PanelRedondeado extends JPanel {

        private int arco;
        private Color colorBorde;

        public PanelRedondeado(int arco, Color colorBorde) {
            this.arco = arco;
            this.colorBorde = colorBorde;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(0, 0, 0, 8));
            g2.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, arco, arco);

            g2.setColor(getBackground());
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arco, arco);

            if (colorBorde != null && colorBorde != getBackground()) {
                g2.setColor(colorBorde);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arco, arco);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}