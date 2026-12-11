package svmichi.ui;

import svmichi.model.Usuario;
import svmichi.controladores.ImagenesUtil;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Vista para la Apertura de Caja.
 * Diseño centrado, limpio y estrictamente basado en el mockup.
 * Incluye diálogo estético para confirmar la apertura.
 */
public class PanelAperturaCajaUI extends JPanel {

    // Paleta de colores ESTRICTA del sistema SV-Michi
    public static final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");   // Rosa Intenso
    public static final Color COLOR_SECUNDARIO = Color.decode("#FFD1E8"); // Rosa Pastel
    public static final Color COLOR_ACENTO = Color.decode("#BDBCBC");     // Gris
    public static final Color COLOR_TEXTO = Color.decode("#333333");      // Negro Carbón
    public static final Color FONDO_GENERAL = Color.decode("#FFFFFF");    // Blanco Puro

    // Tipografías
    public static final Font FONT_TITULO_PANEL = new Font("Verdana", Font.BOLD, 26);
    public static final Font FONT_TITULO_TARJETA = new Font("Verdana", Font.BOLD, 22);
    public static final Font FONT_TEXTO = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_BOTON = new Font("Segoe UI", Font.BOLD, 14);

    // Componentes expuestos para el controlador
    private JTextField txtMontoInicial;
    private JButton btnGuardarApertura;

    public PanelAperturaCajaUI(Usuario usuarioLogueado) {
        setLayout(new BorderLayout());
        setBackground(COLOR_SECUNDARIO); 
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. Cabecera (Título y Usuario)
        add(crearCabecera(usuarioLogueado), BorderLayout.NORTH);

        // 2. Contenedor Central (Para centrar la tarjeta)
        JPanel pnlCentro = new JPanel(new GridBagLayout());
        pnlCentro.setOpaque(false);
        pnlCentro.add(crearTarjetaApertura());

        add(pnlCentro, BorderLayout.CENTER);
    }

    private JPanel crearCabecera(Usuario usuario) {
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        pnlCabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Apertura de Caja");
        lblTitulo.setFont(FONT_TITULO_PANEL);
        lblTitulo.setForeground(COLOR_TEXTO);

        JPanel pnlUsuarioInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlUsuarioInfo.setOpaque(false);

        String nombreDisplay = (usuario != null) ? usuario.getNombre() + " " + usuario.getApellido() : "Admin Usuario";
        JLabel lblSaludo = new JLabel("Hola, " + nombreDisplay);
        lblSaludo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSaludo.setForeground(COLOR_TEXTO);

        JLabel lblIconoUser = new JLabel();
        lblIconoUser.setIcon(ImagenesUtil.cargar("/Resources/Iconos/User.png", 40, 40));

        pnlUsuarioInfo.add(lblSaludo);
        pnlUsuarioInfo.add(lblIconoUser);

        pnlCabecera.add(lblTitulo, BorderLayout.WEST);
        pnlCabecera.add(pnlUsuarioInfo, BorderLayout.EAST);

        return pnlCabecera;
    }

    private JPanel crearTarjetaApertura() {
        PanelRedondeado tarjeta = new PanelRedondeado(25, FONDO_GENERAL);
        tarjeta.setBackground(FONDO_GENERAL);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(new EmptyBorder(40, 50, 40, 50));
        tarjeta.setPreferredSize(new Dimension(500, 320));

        // --- Icono y Título de la tarjeta ---
        JPanel pnlTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        pnlTitulo.setOpaque(false);
        
        JLabel lblIconoCaja = new JLabel();
        lblIconoCaja.setIcon(ImagenesUtil.cargar("/Resources/Iconos/CandadoAbierto.png", 32, 32));
        
        JLabel lblTituloTarjeta = new JLabel("Apertura de Caja");
        lblTituloTarjeta.setFont(FONT_TITULO_TARJETA);
        lblTituloTarjeta.setForeground(COLOR_TEXTO);
        
        pnlTitulo.add(lblIconoCaja);
        pnlTitulo.add(lblTituloTarjeta);

        // --- Subtítulo / Instrucción ---
        JLabel lblInstruccion = new JLabel("Por favor, ingrese el monto en efectivo para iniciar el turno");
        lblInstruccion.setFont(FONT_TEXTO);
        lblInstruccion.setForeground(COLOR_ACENTO.darker());
        lblInstruccion.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Campo de entrada de dinero ($) ---
        JPanel pnlInput = new JPanel(new BorderLayout(10, 0));
        pnlInput.setOpaque(false);
        pnlInput.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(15, COLOR_PRIMARIO), // Borde Rosa
                new EmptyBorder(10, 20, 10, 20)
        ));
        pnlInput.setMaximumSize(new Dimension(400, 55));
        pnlInput.setPreferredSize(new Dimension(400, 55));

        JLabel lblDolar = new JLabel("$");
        lblDolar.setFont(FONT_INPUT);
        lblDolar.setForeground(COLOR_ACENTO);

        txtMontoInicial = new JTextField();
        txtMontoInicial.setFont(FONT_INPUT);
        txtMontoInicial.setForeground(COLOR_TEXTO);
        txtMontoInicial.setBorder(null);
        txtMontoInicial.setOpaque(false);
        txtMontoInicial.setHorizontalAlignment(JTextField.CENTER); // Centrar el texto escrito

        pnlInput.add(lblDolar, BorderLayout.WEST);
        pnlInput.add(txtMontoInicial, BorderLayout.CENTER);

        // --- Botón Guardar ---
        btnGuardarApertura = new BotonRedondeado("GUARDAR APERTURA", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 20);
        btnGuardarApertura.setMaximumSize(new Dimension(400, 50));
        btnGuardarApertura.setPreferredSize(new Dimension(400, 50));
        btnGuardarApertura.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnGuardarApertura.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Guardar.png", 22, 22));
        btnGuardarApertura.setIconTextGap(10);

        // Ensamblar tarjeta con espaciados
        tarjeta.add(pnlTitulo);
        tarjeta.add(Box.createVerticalStrut(15));
        tarjeta.add(lblInstruccion);
        tarjeta.add(Box.createVerticalStrut(30));
        tarjeta.add(pnlInput);
        tarjeta.add(Box.createVerticalStrut(30));
        tarjeta.add(btnGuardarApertura);

        return tarjeta;
    }

    // --- GETTERS PARA EL CONTROLADOR ---
    public JTextField getTxtMontoInicial() { return txtMontoInicial; }
    public JButton getBtnGuardarApertura() { return btnGuardarApertura; }

    // =========================================================================
    // CLASES INTERNAS DE UTILIDAD GRÁFICA (Estilos)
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
            g2.setStroke(new BasicStroke(2f)); // Borde bien definido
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
                g2.setStroke(new BasicStroke(2f));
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
            
            g2.setColor(getBackground()); 
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arco, arco);
            
            g2.setColor(colorBorde); 
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arco, arco);
            
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // =========================================================================
    // GENERADOR DE DIÁLOGO EMERGENTE ESTÉTICO PARA CONFIRMAR APERTURA
    // =========================================================================
    public static boolean mostrarConfirmacionApertura(Frame parent, String montoInicial) {
        final boolean[] confirmado = {false};

        JDialog dialog = new JDialog(parent, true);
        dialog.setUndecorated(true);
        dialog.setSize(420, 370);
        dialog.setLocationRelativeTo(parent);
        dialog.setBackground(new Color(0, 0, 0, 0)); // Transparente para esquinas curvas

        PanelRedondeado pnlFondo = new PanelRedondeado(25, COLOR_ACENTO);
        pnlFondo.setBackground(FONDO_GENERAL);
        pnlFondo.setLayout(new BorderLayout());
        pnlFondo.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel pnlCentro = new JPanel();
        pnlCentro.setLayout(new BoxLayout(pnlCentro, BoxLayout.Y_AXIS));
        pnlCentro.setOpaque(false);

        JLabel lblIcono = new JLabel(ImagenesUtil.cargar("/Resources/Iconos/Advertencia.png", 70, 70));
        lblIcono.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = new JLabel("¿Confirmar Apertura?");
        lblTitulo.setFont(FONT_TITULO_TARJETA);
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        String textoMensaje = "<html><div style='text-align: center; color: #666666;'>" +
                "Estás a punto de iniciar el turno con<br>el monto ingresado en caja.</div></html>";
        JLabel lblMensaje = new JLabel(textoMensaje);
        lblMensaje.setFont(FONT_TEXTO);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblMonto = new JLabel("Fondo Inicial: $" + montoInicial);
        lblMonto.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblMonto.setForeground(COLOR_PRIMARIO);
        lblMonto.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlCentro.add(lblIcono);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(lblTitulo);
        pnlCentro.add(Box.createVerticalStrut(15));
        pnlCentro.add(lblMensaje);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(lblMonto);

        JPanel pnlBotones = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlBotones.setOpaque(false);
        pnlBotones.setBorder(new EmptyBorder(25, 0, 0, 0));

        // Botón Cancelar (Blanco con delineado gris)
        BotonRedondeado btnCancelar = new BotonRedondeado("CANCELAR", FONDO_GENERAL, COLOR_ACENTO, COLOR_TEXTO, 20);
        btnCancelar.setPreferredSize(new Dimension(0, 45));
        btnCancelar.addActionListener(e -> {
            confirmado[0] = false;
            dialog.dispose();
        });

        // Botón Confirmar (Relleno color primario)
        BotonRedondeado btnConfirmar = new BotonRedondeado("SÍ, ABRIR", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 20);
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
}