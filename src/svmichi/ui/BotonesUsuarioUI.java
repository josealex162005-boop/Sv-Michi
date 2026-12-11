package svmichi.ui;

import svmichi.controladores.ImagenesUtil;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Interfaz emergente dual para Agregar y Editar Usuarios.
 * Incluye además el generador del Diálogo de Confirmación para Eliminar.
 */
public class BotonesUsuarioUI extends JDialog {

    // Paleta de colores ESTRICTA (Ahora static para ser reutilizada en la confirmación)
    public static final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");
    public static final Color COLOR_ACENTO = Color.decode("#BDBCBC");
    public static final Color COLOR_TEXTO = Color.decode("#333333");
    public static final Color FONDO_GENERAL = Color.decode("#FFFFFF");
    public static final Color COLOR_ERROR = Color.decode("#FF7070"); // Coral para eliminar/advertencias
    
    // Tipografías (Ahora static)
    public static final Font FONT_TITULO = new Font("Verdana", Font.BOLD, 22);
    public static final Font FONT_ETIQUETA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOTON = new Font("Segoe UI", Font.BOLD, 14);

    // Componentes del formulario
    private JLabel lblTitulo;
    private JLabel lblUsuario; // Declarado a nivel de clase para poder ocultarlo
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtUsuario; 
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRol;
    private JButton btnGuardar;
    private JLabel lblCerrar;

    public BotonesUsuarioUI(Frame parent) {
        super(parent, true); // Modal
        setUndecorated(true); 
        // Tamaño por defecto ajustado para el modo "Agregar" (sin el campo usuario)
        setSize(400, 480); 
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0)); // Fondo transparente

        PanelRedondeado pnlFondo = new PanelRedondeado(25, COLOR_ACENTO);
        pnlFondo.setBackground(FONDO_GENERAL);
        pnlFondo.setLayout(new BorderLayout());
        pnlFondo.setBorder(new EmptyBorder(25, 30, 25, 30)); 

        pnlFondo.add(crearCabecera(), BorderLayout.NORTH);
        pnlFondo.add(crearFormulario(), BorderLayout.CENTER);
        pnlFondo.add(crearFooter(), BorderLayout.SOUTH);

        add(pnlFondo);
    }

    private JPanel crearCabecera() {
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        pnlCabecera.setOpaque(false);
        pnlCabecera.setBorder(new EmptyBorder(0, 0, 25, 0)); 

        lblTitulo = new JLabel("Agregar Usuario");
        lblTitulo.setFont(FONT_TITULO);
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/AgregarUsuario.png", 24, 24));
        lblTitulo.setIconTextGap(10);

        lblCerrar = new JLabel("X");
        lblCerrar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCerrar.setForeground(COLOR_ACENTO);
        lblCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        lblCerrar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { lblCerrar.setForeground(Color.RED); }
            @Override
            public void mouseExited(MouseEvent e) { lblCerrar.setForeground(COLOR_ACENTO); }
            @Override
            public void mouseClicked(MouseEvent e) { dispose(); } 
        });

        pnlCabecera.add(lblTitulo, BorderLayout.WEST);
        pnlCabecera.add(lblCerrar, BorderLayout.EAST);

        return pnlCabecera;
    }

    private JPanel crearFormulario() {
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int fila = 0;

        // --- NOMBRE ---
        gbc.insets = new Insets(0, 0, 6, 0); 
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Nombre"), gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0); 
        gbc.gridy = fila++;
        txtNombre = crearTextField();
        pnlForm.add(txtNombre, gbc);

        // --- APELLIDO ---
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Apellido"), gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        txtApellido = crearTextField();
        pnlForm.add(txtApellido, gbc);

        // --- USUARIO --- 
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        lblUsuario = crearEtiqueta("Usuario");
        pnlForm.add(lblUsuario, gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        txtUsuario = crearTextField();
        pnlForm.add(txtUsuario, gbc);

        // Se ocultan por defecto para el modo "Agregar"
        lblUsuario.setVisible(false);
        txtUsuario.setVisible(false);

        // --- CONTRASEÑA ---
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Contraseña"), gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        txtPassword = new JPasswordField();
        estilizarInput(txtPassword);
        pnlForm.add(txtPassword, gbc);

        // --- ROL ---
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Rol"), gbc);
        
        gbc.insets = new Insets(0, 0, 20, 0); 
        gbc.gridy = fila++;
        cmbRol = new JComboBox<>(new String[]{"Cajero", "Admin"});
        cmbRol.setFont(FONT_INPUT);
        cmbRol.setForeground(COLOR_TEXTO);
        cmbRol.setBackground(FONDO_GENERAL);
        cmbRol.setBorder(new BordeRedondeado(10, COLOR_ACENTO));
        cmbRol.setFocusable(false);
        cmbRol.setPreferredSize(new Dimension(0, 40));
        pnlForm.add(cmbRol, gbc);

        return pnlForm;
    }

    private JPanel crearFooter() {
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setOpaque(false);

        btnGuardar = new BotonRedondeado("GUARDAR CAMBIOS", COLOR_PRIMARIO, null, FONDO_GENERAL);
        btnGuardar.setPreferredSize(new Dimension(0, 45)); 
        btnGuardar.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Guardar.png", 20, 20));
        btnGuardar.setIconTextGap(10);

        pnlFooter.add(btnGuardar, BorderLayout.CENTER);
        return pnlFooter;
    }

    /**
     * Alterna la interfaz entre el modo Agregar y Editar.
     * Muestra el campo Usuario solo cuando es edición y ajusta el tamaño de la ventana.
     */
    public void setModoEdicion(boolean esEdicion) {
        lblUsuario.setVisible(esEdicion);
        txtUsuario.setVisible(esEdicion);

        if (esEdicion) {
            lblTitulo.setText("Editar Usuario");
            lblTitulo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/EditarUsuario.png", 24, 24));
            setSize(400, 560); // Expande la ventana para acomodar el campo Usuario
        } else {
            lblTitulo.setText("Agregar Usuario");
            lblTitulo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/AgregarUsuario.png", 24, 24));
            setSize(400, 480); // Contrae la ventana para mantener los espacios coherentes
        }

        // Si la ventana ya tiene un padre, la vuelve a centrar con el nuevo tamaño
        if (getOwner() != null) {
            setLocationRelativeTo(getOwner());
        }
        
        revalidate();
        repaint();
    }

    // --- MÉTODOS DE UTILIDAD PARA ESTILOS ---
    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_ETIQUETA);
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    private JTextField crearTextField() {
        JTextField txt = new JTextField();
        estilizarInput(txt);
        return txt;
    }

    private void estilizarInput(JTextField txt) {
        txt.setFont(FONT_INPUT);
        txt.setForeground(COLOR_TEXTO);
        txt.setPreferredSize(new Dimension(0, 40));
        txt.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(10, COLOR_ACENTO),
                new EmptyBorder(5, 12, 5, 12) 
        ));
    }

    // --- METODO CRÍTICO DE EXTRACCIÓN SEGURA ---
    /**
     * Recupera la contraseña escrita convirtiendo el char[] nativo a String de forma limpia.
     * Evita que el sistema lea texto deprecado o referencias de memoria basura.
     * @return Cadena de texto limpia con la contraseña ingresada.
     */
    public String getPasswordIngresada() {
        if (txtPassword == null) return "";
        return new String(txtPassword.getPassword()); // Conversión limpia y segura
    }

    // --- GETTERS PARA EL CONTROLADOR ---
    public JTextField getTxtNombre() { return txtNombre; }
    public JTextField getTxtApellido() { return txtApellido; }
    public JTextField getTxtUsuario() { return txtUsuario; } 
    public JPasswordField getTxtPassword() { return txtPassword; }
    public JComboBox<String> getCmbRol() { return cmbRol; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JLabel getLblCerrar() { return lblCerrar; }

    // =========================================================================
    // GENERADOR DE DIÁLOGO DE CONFIRMACIÓN DE ELIMINACIÓN
    // =========================================================================

    /**
     * Crea y muestra el diálogo estético de confirmación basado en el mockup.
     * @return true si el usuario presiona "SÍ, ELIMINAR", false si cancela.
     */
    public static boolean mostrarConfirmacionEliminar(Frame parent, String nombreElemento) {
        final boolean[] confirmado = {false};

        JDialog dialog = new JDialog(parent, true);
        dialog.setUndecorated(true);
        dialog.setSize(420, 360);
        dialog.setLocationRelativeTo(parent);
        dialog.setBackground(new Color(0, 0, 0, 0));

        PanelRedondeado pnlFondo = new PanelRedondeado(25, COLOR_ACENTO);
        pnlFondo.setBackground(FONDO_GENERAL);
        pnlFondo.setLayout(new BorderLayout());
        pnlFondo.setBorder(new EmptyBorder(30, 40, 30, 40));

        // CONTENIDO CENTRAL (Alineación vertical centrada)
        JPanel pnlCentro = new JPanel();
        pnlCentro.setLayout(new BoxLayout(pnlCentro, BoxLayout.Y_AXIS));
        pnlCentro.setOpaque(false);

        // Icono de Advertencia
        JLabel lblIcono = new JLabel(ImagenesUtil.cargar("/Resources/Iconos/Advertencia.png", 80, 80));
        lblIcono.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Título principal
        JLabel lblTitulo = new JLabel("¿Estás seguro?");
        lblTitulo.setFont(FONT_TITULO);
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Mensaje secundario
        String textoMensaje = "<html><div style='text-align: center; color: #666666;'>" +
                "Esta acción no se puede deshacer y el registro se borrará<br>permanentemente.</div></html>";
        JLabel lblMensaje = new JLabel(textoMensaje);
        lblMensaje.setFont(FONT_INPUT);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Nombre del elemento a borrar
        JLabel lblElemento = new JLabel("\"" + nombreElemento + "\"");
        lblElemento.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblElemento.setForeground(COLOR_ERROR);
        lblElemento.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Agregando elementos con espacios verticales uniformes
        pnlCentro.add(lblIcono);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(lblTitulo);
        pnlCentro.add(Box.createVerticalStrut(15));
        pnlCentro.add(lblMensaje);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(lblElemento);

        // PANEL DE BOTONES INFERIOR
        JPanel pnlBotones = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlBotones.setOpaque(false);
        pnlBotones.setBorder(new EmptyBorder(25, 0, 0, 0));

        BotnonRedondeadoAux btnCancelar = new BotnonRedondeadoAux("CANCELAR", FONDO_GENERAL, COLOR_ACENTO, COLOR_TEXTO);
        btnCancelar.setPreferredSize(new Dimension(0, 45));
        btnCancelar.addActionListener(e -> {
            confirmado[0] = false;
            dialog.dispose();
        });

        BotnonRedondeadoAux btnEliminar = new BotnonRedondeadoAux("SÍ, ELIMINAR", COLOR_ERROR, null, FONDO_GENERAL);
        btnEliminar.setPreferredSize(new Dimension(0, 45));
        btnEliminar.addActionListener(e -> {
            confirmado[0] = true;
            dialog.dispose();
        });

        pnlBotones.add(btnCancelar);
        pnlBotones.add(btnEliminar);

        pnlFondo.add(pnlCentro, BorderLayout.CENTER);
        pnlFondo.add(pnlBotones, BorderLayout.SOUTH);

        dialog.add(pnlFondo);
        dialog.setVisible(true);

        return confirmado[0];
    }

    // =========================================================================
    // CLASES INTERNAS ESTÁTICAS PARA SOPORTE DE BORDES Y RENDERIZADO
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
            g2.drawRoundRect(x, y, width - 1, height - 1, radio, radio);
            g2.dispose();
        }
    }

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

    // Botón interno auxiliar exclusivo para el método estático de confirmación
    private static class BotnonRedondeadoAux extends JButton {
        private Color colorFondo;
        private Color colorBorde;
        private int radio = 15;

        public BotnonRedondeadoAux(String texto, Color fondo, Color borde, Color textoColor) {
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
}