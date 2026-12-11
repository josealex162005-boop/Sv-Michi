package svmichi.ui;

import svmichi.controladores.ImagenesUtil;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Interfaz emergente para la creación y edición de apartados, así como para la confirmación de liquidaciones.
 * Implementa un diseño personalizado con bordes redondeados y una estética coherente con la marca SV-Michi.
 */
public class BotonesApartadosUI extends JDialog {

    // --- CONFIGURACIÓN DE PALETA DE COLORES ---
    public static final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");   // Rosa corporativo
    public static final Color COLOR_ACENTO = Color.decode("#BDBCBC");     // Gris para bordes y detalles
    public static final Color COLOR_TEXTO = Color.decode("#333333");      // Gris oscuro para legibilidad
    public static final Color FONDO_GENERAL = Color.decode("#FFFFFF");    // Blanco puro para contenedores
    public static final Color VERDE_NUEVO = new Color(40, 167, 69);       // Verde para montos positivos/liquidados
    public static final Color FONDO_INACTIVO = new Color(250, 250, 250);  // Gris muy tenue para campos no editables

    // --- CONFIGURACIÓN DE TIPOGRAFÍAS ---
    public static final Font FONT_TITULO = new Font("Verdana", Font.BOLD, 22);
    public static final Font FONT_ETIQUETA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOTON = new Font("Segoe UI", Font.BOLD, 14);

    // --- COMPONENTES DE INTERFAZ ---
    private JLabel lblTitulo;
    private JTextField txtNombreCliente;
    private JTextField txtProducto;
    private JTextField txtTotalApartado;
    private JLabel lblPagoInicial;
    private JLabel lblMontoRestante;
    private JButton btnGuardar;
    private JButton btnCancelar;

    /**
     * Constructor principal del diálogo modal.
     * @param parent Marco padre para posicionamiento y bloqueo.
     */
    public BotonesApartadosUI(Frame parent) {
        super(parent, true); // Configuración como diálogo modal
        setUndecorated(true); // Elimina la barra de título nativa de Windows/OS
        setSize(420, 620); // Dimensiones basadas en el diseño vertical
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0)); // Transparencia para permitir bordes redondeados externos

        // Panel principal con bordes redondeados y sombra simulada
        PanelRedondeado pnlFondo = new PanelRedondeado(25, COLOR_ACENTO);
        pnlFondo.setBackground(FONDO_GENERAL);
        pnlFondo.setLayout(new BorderLayout());
        pnlFondo.setBorder(new EmptyBorder(25, 30, 25, 30)); 

        // Ensamblado de secciones
        pnlFondo.add(crearCabecera(), BorderLayout.NORTH);
        pnlFondo.add(crearFormulario(), BorderLayout.CENTER);
        pnlFondo.add(crearFooter(), BorderLayout.SOUTH);

        add(pnlFondo);
    }

    /**
     * Crea la sección superior con el título e icono dinámico.
     */
    private JPanel crearCabecera() {
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        pnlCabecera.setOpaque(false);
        pnlCabecera.setBorder(new EmptyBorder(0, 0, 20, 0)); 

        lblTitulo = new JLabel("Crear Apartado");
        lblTitulo.setFont(FONT_TITULO);
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/ApartadosRosa.png", 26, 26)); 
        lblTitulo.setIconTextGap(10);

        pnlCabecera.add(lblTitulo, BorderLayout.WEST);
        return pnlCabecera;
    }

    /**
     * Construye el cuerpo del formulario utilizando GridBagLayout para control preciso de espaciado.
     */
    private JPanel crearFormulario() {
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int fila = 0;

        // Campo: Nombre del Cliente
        gbc.insets = new Insets(0, 0, 6, 0); 
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Nombre del Cliente"), gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0); 
        gbc.gridy = fila++;
        txtNombreCliente = new JTextField();
        estilizarInput(txtNombreCliente, true);
        pnlForm.add(txtNombreCliente, gbc);

        // Campo: Producto (Buscador/Seleccionador)
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Producto"), gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        txtProducto = new JTextField();
        pnlForm.add(crearInputConIcono(txtProducto, "/Resources/Iconos/CajaPlaceholder.png", true), gbc);

        // Campo: Total (Sincronizado con el precio unitario del producto)
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Total Apartado"), gbc);
        
        gbc.insets = new Insets(0, 0, 20, 0);
        gbc.gridy = fila++;
        txtTotalApartado = new JTextField("0.00");
        pnlForm.add(crearInputMoneda(txtTotalApartado, false), gbc);

        // Tarjeta visual con el desglose del 25% inicial y el 75% restante
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearTarjetaResumen(), gbc);

        return pnlForm;
    }

    /**
     * Crea un panel estilizado que muestra el resumen de pagos.
     */
    private JPanel crearTarjetaResumen() {
        PanelRedondeado card = new PanelRedondeado(15, COLOR_ACENTO);
        card.setBackground(FONDO_INACTIVO);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Detalle del pago inicial requerido (25%)
        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        JLabel lblLblPago = new JLabel("Pago Inicial (25%):");
        lblLblPago.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblLblPago.setForeground(COLOR_ACENTO.darker());
        
        lblPagoInicial = new JLabel("$0.00");
        lblPagoInicial.setFont(FONT_BOTON);
        lblPagoInicial.setForeground(COLOR_TEXTO);
        
        row1.add(lblLblPago, BorderLayout.WEST);
        row1.add(lblPagoInicial, BorderLayout.EAST);

        // Separador estético
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(230, 230, 230));
        sep.setBackground(new Color(230, 230, 230));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // Detalle del monto que quedará pendiente de liquidación
        JPanel row2 = new JPanel(new BorderLayout());
        row2.setOpaque(false);
        JLabel lblLblRestante = new JLabel("Monto Restante (75%):");
        lblLblRestante.setFont(FONT_ETIQUETA);
        lblLblRestante.setForeground(COLOR_TEXTO);
        
        lblMontoRestante = new JLabel("$0.00");
        lblMontoRestante.setFont(new Font("Verdana", Font.BOLD, 16));
        lblMontoRestante.setForeground(VERDE_NUEVO);
        
        row2.add(lblLblRestante, BorderLayout.WEST);
        row2.add(lblMontoRestante, BorderLayout.EAST);

        card.add(row1);
        card.add(Box.createVerticalStrut(12));
        card.add(sep);
        card.add(Box.createVerticalStrut(12));
        card.add(row2);

        return card;
    }

    /**
     * Crea los botones de acción inferior (Cancelar y Confirmar).
     */
    private JPanel crearFooter() {
        JPanel pnlFooter = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlFooter.setOpaque(false);
        pnlFooter.setBorder(new EmptyBorder(10, 0, 0, 0));

        btnCancelar = new BotonRedondeado("CANCELAR", FONDO_GENERAL, COLOR_ACENTO, COLOR_TEXTO);
        btnCancelar.setPreferredSize(new Dimension(0, 45));
        btnCancelar.addActionListener(e -> dispose()); 

        btnGuardar = new BotonRedondeado("CREAR APARTADO", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL);
        btnGuardar.setPreferredSize(new Dimension(0, 45)); 
        btnGuardar.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Guardar.png", 20, 20));
        btnGuardar.setIconTextGap(10);

        pnlFooter.add(btnCancelar);
        pnlFooter.add(btnGuardar);
        
        return pnlFooter;
    }

    /**
     * Alterna la interfaz entre el modo de creación y el modo de edición.
     */
    public void setModoEdicion(boolean esEdicion) {
        if (esEdicion) {
            lblTitulo.setText("Editar Apartado");
            lblTitulo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Edit.png", 26, 26));
            btnGuardar.setText("GUARDAR CAMBIOS");
        } else {
            lblTitulo.setText("Crear Apartado");
            lblTitulo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/ApartadosRosa.png", 26, 26));
            btnGuardar.setText("CREAR APARTADO");
        }
    }

    // --- MÉTODOS DE ESTILIZADO DINÁMICO ---
    
    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_ETIQUETA);
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    private void estilizarInput(JTextField txt, boolean editable) {
        txt.setFont(FONT_INPUT);
        txt.setForeground(COLOR_TEXTO);
        txt.setPreferredSize(new Dimension(0, 40));
        txt.setEditable(editable);
        txt.setBackground(editable ? FONDO_GENERAL : FONDO_INACTIVO);
        txt.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(10, COLOR_ACENTO),
                new EmptyBorder(5, 12, 5, 12) 
        ));
    }

    private JPanel crearInputConIcono(JTextField txt, String rutaIcono, boolean editable) {
        JPanel pnl = new JPanel(new BorderLayout(10, 0));
        pnl.setBackground(editable ? FONDO_GENERAL : FONDO_INACTIVO);
        pnl.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(10, COLOR_ACENTO),
                new EmptyBorder(5, 12, 5, 12)
        ));
        pnl.setPreferredSize(new Dimension(0, 40));

        JLabel icon = new JLabel(ImagenesUtil.cargar(rutaIcono, 18, 18));
        txt.setFont(FONT_INPUT);
        txt.setForeground(COLOR_TEXTO);
        txt.setBorder(null);
        txt.setBackground(pnl.getBackground());
        txt.setEditable(editable);

        pnl.add(icon, BorderLayout.WEST);
        pnl.add(txt, BorderLayout.CENTER);
        
        JLabel flecha = new JLabel("v");
        flecha.setFont(new Font("Consolas", Font.PLAIN, 12));
        flecha.setForeground(COLOR_ACENTO);
        pnl.add(flecha, BorderLayout.EAST);

        return pnl;
    }

    private JPanel crearInputMoneda(JTextField txt, boolean editable) {
        JPanel pnl = new JPanel(new BorderLayout(5, 0));
        pnl.setBackground(editable ? FONDO_GENERAL : FONDO_INACTIVO);
        pnl.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(10, COLOR_ACENTO),
                new EmptyBorder(5, 12, 5, 12)
        ));
        pnl.setPreferredSize(new Dimension(0, 40));

        JLabel simbolo = new JLabel("$");
        simbolo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        simbolo.setForeground(COLOR_ACENTO);

        txt.setFont(FONT_INPUT);
        txt.setForeground(COLOR_TEXTO);
        txt.setBorder(null);
        txt.setBackground(pnl.getBackground());
        txt.setEditable(editable);

        pnl.add(simbolo, BorderLayout.WEST);
        pnl.add(txt, BorderLayout.CENTER);

        return pnl;
    }

    // --- ACCESORES (GETTERS) ---
    public JTextField getTxtNombreCliente() { return txtNombreCliente; }
    public JTextField getTxtProducto() { return txtProducto; }
    public JTextField getTxtTotalApartado() { return txtTotalApartado; }
    public JLabel getLblPagoInicial() { return lblPagoInicial; }
    public JLabel getLblMontoRestante() { return lblMontoRestante; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JButton getBtnCancelar() { return btnCancelar; }

    /**
     * Lógica estática para mostrar un cuadro de confirmación de liquidación con diseño personalizado.
     * @return true si el usuario confirma la liquidación de la deuda.
     */
    public static boolean mostrarConfirmacionLiquidar(Frame parent, String nombreCliente, String montoRestante) {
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

        JLabel lblIcono = new JLabel(ImagenesUtil.cargar("/Resources/Iconos/Advertencia.png", 80, 80)); 
        lblIcono.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = new JLabel("¿Liquidar Apartado?", SwingConstants.CENTER);
        lblTitulo.setFont(FONT_TITULO);
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        String textoMensaje = "<html><div style='text-align: center; color: #666666;'>" +
                "Confirmas recibir el pago restante para<br>completar el apartado de:</div></html>";
        JLabel lblMensaje = new JLabel(textoMensaje, SwingConstants.CENTER);
        lblMensaje.setFont(FONT_INPUT);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblElemento = new JLabel("\"" + nombreCliente + "\"", SwingConstants.CENTER);
        lblElemento.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblElemento.setForeground(COLOR_TEXTO); 
        lblElemento.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblMonto = new JLabel("Por un monto de " + montoRestante, SwingConstants.CENTER);
        lblMonto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMonto.setForeground(COLOR_PRIMARIO); 
        lblMonto.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlCentro.add(lblIcono);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(lblTitulo);
        pnlCentro.add(Box.createVerticalStrut(15));
        pnlCentro.add(lblMensaje);
        pnlCentro.add(Box.createVerticalStrut(10));
        pnlCentro.add(lblElemento);
        pnlCentro.add(Box.createVerticalStrut(5));
        pnlCentro.add(lblMonto);

        JPanel pnlBotones = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlBotones.setOpaque(false);
        pnlBotones.setBorder(new EmptyBorder(25, 0, 0, 0));

        BotonRedondeado btnCancelarConf = new BotonRedondeado("CANCELAR", FONDO_GENERAL, COLOR_ACENTO, COLOR_TEXTO);
        btnCancelarConf.setPreferredSize(new Dimension(0, 45));
        btnCancelarConf.addActionListener(e -> {
            confirmado[0] = false;
            dialog.dispose();
        });

        BotonRedondeado btnLiquidarConf = new BotonRedondeado("SÍ, LIQUIDAR", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL);
        btnLiquidarConf.setPreferredSize(new Dimension(0, 45));
        btnLiquidarConf.addActionListener(e -> {
            confirmado[0] = true;
            dialog.dispose();
        });

        pnlBotones.add(btnCancelarConf);
        pnlBotones.add(btnLiquidarConf);

        pnlFondo.add(pnlCentro, BorderLayout.CENTER);
        pnlFondo.add(pnlBotones, BorderLayout.SOUTH);

        dialog.add(pnlFondo);
        dialog.setVisible(true);

        return confirmado[0];
    }

    // --- CLASES DE SOPORTE PARA DISEÑO GRÁFICO PERSONALIZADO ---

    /**
     * Borde redondeado suave para campos de texto y componentes.
     */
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
            g2.drawRoundRect(x, y, width - 1, height - 1, radio, radio);
            g2.dispose();
        }
    }

    /**
     * Implementación de JButton con soporte para esquinas redondeadas y antialiasing.
     */
    public static class BotonRedondeado extends JButton {
        private Color colorFondo;
        private Color colorBorde;
        private int radio = 15; 

        public BotonRedondeado(String texto, Color fondo, Color borde, Color textoColor) {
            super(texto);
            this.colorFondo = fondo;
            this.colorBorde = borde;
            setFont(FONT_BOTON);
            setForeground(textoColor);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? colorFondo.darker() : colorFondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);
            g2.dispose();
            super.paintComponent(g); 
        }

        @Override
        protected void paintBorder(Graphics g) {
            if (colorBorde != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(colorBorde);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radio, radio);
                g2.dispose();
            }
        }
    }

    /**
     * Panel contenedor que implementa el fondo redondeado y el borde de contorno.
     */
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
            
            // Dibuja el cuerpo del panel
            g2.setColor(getBackground());
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arco, arco);
            
            // Dibuja el contorno
            g2.setColor(colorBorde);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arco, arco);
            
            g2.dispose();
            super.paintComponent(g);
        }
    }
}