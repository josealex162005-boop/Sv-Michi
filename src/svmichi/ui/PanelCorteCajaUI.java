package svmichi.ui;

import svmichi.model.Usuario;
import svmichi.controladores.ImagenesUtil;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Vista para el Corte de Caja.
 * Diseño fiel al mockup con tarjeta central e inputs personalizados.
 * Incluye lógica visual para mostrar Pérdida o Ganancia Extra dinámicamente y un diálogo de confirmación.
 */
public class PanelCorteCajaUI extends JPanel {

    // Paleta de colores ESTRICTA del sistema SV-Michi
    public static final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");   // Rosa Intenso
    public static final Color COLOR_SECUNDARIO = Color.decode("#FFD1E8"); // Rosa Pastel (Fondo panel)
    public static final Color COLOR_ACENTO = Color.decode("#BDBCBC");     // Gris (Bordes inactivos)
    public static final Color COLOR_ERROR = Color.decode("#FF7070");      // Coral para pérdida
    public static final Color COLOR_TEXTO = Color.decode("#333333");      // Negro Carbón
    public static final Color FONDO_GENERAL = Color.decode("#FFFFFF");    // Blanco Puro
    public static final Color FONDO_INACTIVO = new Color(245, 245, 245);  // Gris claro para campo bloqueado
    public static final Color VERDE_BTN = new Color(40, 167, 69);         // Verde ganancia

    // Tipografías
    public static final Font FONT_TITULO_PANEL = new Font("Verdana", Font.BOLD, 26);
    public static final Font FONT_TITULO_CARD = new Font("Verdana", Font.BOLD, 20);
    public static final Font FONT_ETIQUETA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BOTON = new Font("Segoe UI", Font.BOLD, 14);

    // Componentes de la interfaz
    private JLabel lblMontoEsperado;
    private JTextField txtEfectivoContado;
    private JLabel lblEtiquetaResultado;
    private JLabel lblValorResultado;
    private JButton btnCerrarCaja;

    public PanelCorteCajaUI(Usuario usuarioLogueado) {
        setLayout(new BorderLayout(0, 20));
        setBackground(COLOR_SECUNDARIO); 
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. Cabecera dinámica
        add(crearCabecera(usuarioLogueado), BorderLayout.NORTH);

        // 2. Contenedor Principal (Centrado)
        JPanel pnlCentrado = new JPanel(new GridBagLayout());
        pnlCentrado.setOpaque(false);
        pnlCentrado.add(crearTarjetaCorte());
        
        add(pnlCentrado, BorderLayout.CENTER);
    }

    private JPanel crearCabecera(Usuario usuario) {
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        pnlCabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Corte de Caja");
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

    private JPanel crearTarjetaCorte() {
        PanelRedondeado card = new PanelRedondeado(25, FONDO_GENERAL);
        card.setBackground(FONDO_GENERAL);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(40, 40, 40, 40));
        
        // Dimensiones fijas para que se vea como en el mockup
        card.setPreferredSize(new Dimension(450, 480));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        int fila = 0;

        // --- TÍTULO DE LA TARJETA ---
        JLabel lblTituloCard = new JLabel("Corte de Caja", SwingConstants.CENTER);
        lblTituloCard.setFont(FONT_TITULO_CARD);
        lblTituloCard.setForeground(COLOR_TEXTO);
        lblTituloCard.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Candado.png", 24, 24)); 
        lblTituloCard.setIconTextGap(10);
        
        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, 30, 0);
        card.add(lblTituloCard, gbc);

        // --- MONTO ESPERADO (Bloqueado / Gris) ---
        JLabel lblLblEsperado = new JLabel("Monto Esperado en Sistema:");
        lblLblEsperado.setFont(FONT_ETIQUETA);
        lblLblEsperado.setForeground(COLOR_TEXTO);
        
        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(lblLblEsperado, gbc);

        JPanel pnlEsperado = crearInputFalso(FONDO_INACTIVO, COLOR_ACENTO);
        lblMontoEsperado = new JLabel("$0.00");
        lblMontoEsperado.setFont(FONT_INPUT);
        lblMontoEsperado.setForeground(COLOR_TEXTO);
        pnlEsperado.add(lblMontoEsperado, BorderLayout.CENTER);
        
        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(pnlEsperado, gbc);

        // --- EFECTIVO CONTADO (Editable / Borde Rosa) ---
        JLabel lblLblContado = new JLabel("Efectivo Contado en Caja:");
        lblLblContado.setFont(FONT_ETIQUETA);
        lblLblContado.setForeground(COLOR_TEXTO);
        
        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(lblLblContado, gbc);

        JPanel pnlContado = crearInputFalso(FONDO_GENERAL, COLOR_PRIMARIO);
        JLabel lblSimbolo = new JLabel("$    ");
        lblSimbolo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblSimbolo.setForeground(COLOR_ACENTO);
        
        txtEfectivoContado = new JTextField();
        txtEfectivoContado.setFont(FONT_INPUT);
        txtEfectivoContado.setForeground(COLOR_TEXTO);
        txtEfectivoContado.setBorder(null);
        txtEfectivoContado.setOpaque(false);
        txtEfectivoContado.setHorizontalAlignment(JTextField.CENTER);
        
        pnlContado.add(lblSimbolo, BorderLayout.WEST);
        pnlContado.add(txtEfectivoContado, BorderLayout.CENTER);
        
        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, 25, 0);
        card.add(pnlContado, gbc);

        // --- SEPARADOR ---
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(230, 230, 230));
        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, 25, 0);
        card.add(sep, gbc);

        // --- FILA DE RESULTADOS (Pérdida / Ganancia) ---
        JPanel pnlResultado = new JPanel(new BorderLayout());
        pnlResultado.setOpaque(false);
        
        lblEtiquetaResultado = new JLabel("Cuadre de Caja:");
        lblEtiquetaResultado.setFont(FONT_ETIQUETA);
        lblEtiquetaResultado.setForeground(COLOR_TEXTO);
        
        lblValorResultado = new JLabel("$0.00");
        lblValorResultado.setFont(FONT_INPUT);
        lblValorResultado.setForeground(COLOR_TEXTO);
        
        pnlResultado.add(lblEtiquetaResultado, BorderLayout.WEST);
        pnlResultado.add(lblValorResultado, BorderLayout.EAST);
        
        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, 30, 0);
        card.add(pnlResultado, gbc);

        // --- BOTÓN CIERRE ---
        btnCerrarCaja = new BotonRedondeado("REALIZAR APERTURA DE CAJA", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 20);
        btnCerrarCaja.setPreferredSize(new Dimension(0, 50));
        btnCerrarCaja.setIcon(ImagenesUtil.cargar("/Resources/Iconos/CheckBlanco.png", 20, 20)); 
        btnCerrarCaja.setIconTextGap(10);
        
        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(btnCerrarCaja, gbc);

        return card;
    }

    private JPanel crearInputFalso(Color fondo, Color borde) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(fondo);
        pnl.setPreferredSize(new Dimension(0, 55));
        pnl.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(15, borde),
                new EmptyBorder(5, 20, 5, 20)
        ));
        return pnl;
    }

    public void actualizarDiferencia(double esperado, double contado) {
        double diferencia = contado - esperado;

        if (diferencia < 0) {
            lblEtiquetaResultado.setText("Pérdida:");
            lblEtiquetaResultado.setForeground(COLOR_ERROR);
            lblValorResultado.setText(String.format("-$%.2f", Math.abs(diferencia)));
            lblValorResultado.setForeground(COLOR_ERROR);
        } else if (diferencia > 0) {
            lblEtiquetaResultado.setText("Ganancia Extra:");
            lblEtiquetaResultado.setForeground(VERDE_BTN);
            lblValorResultado.setText(String.format("+$%.2f", diferencia));
            lblValorResultado.setForeground(VERDE_BTN);
        } else {
            lblEtiquetaResultado.setText("Cuadre Exacto:");
            lblEtiquetaResultado.setForeground(COLOR_TEXTO);
            lblValorResultado.setText("$0.00");
            lblValorResultado.setForeground(COLOR_TEXTO);
        }
    }

    // --- GETTERS PARA EL CONTROLADOR ---
    public JLabel getLblMontoEsperado() { return lblMontoEsperado; }
    public JTextField getTxtEfectivoContado() { return txtEfectivoContado; }
    public JButton getBtnCerrarCaja() { return btnCerrarCaja; }

    // =========================================================================
    // GENERADOR DE DIÁLOGO EMERGENTE ESTÉTICO PARA CONFIRMAR CIERRE
    // =========================================================================
    public static boolean mostrarConfirmacionCierre(Frame parent, String montoEsperado, String montoContado) {
        final boolean[] confirmado = {false};

        JDialog dialog = new JDialog(parent, true);
        dialog.setUndecorated(true);
        dialog.setSize(420, 400);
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

        // --- CORRECCIÓN AQUÍ: Agregado SwingConstants.CENTER ---
        JLabel lblTitulo = new JLabel("¿Confirmar Cierre?", SwingConstants.CENTER);
        lblTitulo.setFont(FONT_TITULO_CARD);
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        String textoMensaje = "<html><div style='text-align: center; color: #666666;'>" +
                "Estás a punto de finalizar el turno y<br>realizar el corte de caja definitivo.</div></html>";
        
        // --- CORRECCIÓN AQUÍ: Agregado SwingConstants.CENTER ---
        JLabel lblMensaje = new JLabel(textoMensaje, SwingConstants.CENTER);
        lblMensaje.setFont(FONT_BOTON);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Panel interno para alinear montos
        JPanel pnlMontos = new JPanel(new GridLayout(2, 1, 0, 5));
        pnlMontos.setOpaque(false);
        
        JLabel lblEsperado = new JLabel("Esperado: " + montoEsperado, SwingConstants.CENTER);
        lblEsperado.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblEsperado.setForeground(COLOR_ACENTO.darker());
        
        JLabel lblContado = new JLabel("Contado: " + montoContado, SwingConstants.CENTER);
        lblContado.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblContado.setForeground(COLOR_PRIMARIO);

        pnlMontos.add(lblEsperado);
        pnlMontos.add(lblContado);

        pnlCentro.add(lblIcono);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(lblTitulo);
        pnlCentro.add(Box.createVerticalStrut(15));
        pnlCentro.add(lblMensaje);
        pnlCentro.add(Box.createVerticalStrut(25));
        pnlCentro.add(pnlMontos);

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
        BotonRedondeado btnConfirmar = new BotonRedondeado("SÍ, CERRAR", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 20);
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
    // CLASES INTERNAS DE UTILIDAD GRÁFICA (Estilos) - AHORA PUBLIC STATIC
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
            g2.setStroke(new BasicStroke(2f)); 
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
            
            g2.setColor(getModel().isPressed() ? fondo.darker() : (!isEnabled() ? COLOR_ACENTO : fondo));
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radio, radio);
            
            super.paintComponent(g);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            if (borde != null && isEnabled()) {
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
            
            // Sombra suave básica simulada 
            g2.setColor(new Color(0, 0, 0, 10));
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