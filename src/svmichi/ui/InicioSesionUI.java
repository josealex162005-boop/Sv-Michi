package svmichi.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Interfaz Gráfica de Usuario para el inicio de sesión del sistema SV-Michi.
 * Se ha desacoplado la lógica para seguir una arquitectura en capas.
 */
public class InicioSesionUI extends JFrame {

    // --- PALETA DE COLORES (Estilo Material/Pastel) ---
    private final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");   // Rosa Intenso
    private final Color COLOR_SECUNDARIO = Color.decode("#FFD1E8"); // Rosa Claro
    private final Color COLOR_ACENTO = Color.decode("#BDBCBC");     // Gris funcional
    private final Color TEXTO_PRINCIPAL = Color.decode("#333333");  // Gris oscuro
    private final Color FONDO_GENERAL = Color.decode("#FFFFFF");    // Blanco
    private final Color COLOR_ERROR = Color.decode("#FF4D4D");      // Rojo para validaciones

    // --- TIPOGRAFÍA ---
    private final Font FONT_TITULO = new Font("Verdana", Font.BOLD, 26);
    private final Font FONT_TEXTO_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font FONT_BOTONES = new Font("Segoe UI", Font.BOLD, 14);
    
    // --- COMPONENTES ---
    private CampoTextoPersonalizado txtUsuario;
    private CampoTextoPersonalizado txtPassword;
    private JLabel lblMensajeError;
    private JButton btnIngresar;

    public InicioSesionUI() {
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("SV-Michi - Iniciar Sesión");
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_SECUNDARIO);
        getContentPane().setLayout(new GridBagLayout());
    }

    private void inicializarComponentes() {
        PanelRedondeado cardPanel = new PanelRedondeado(20); 
        cardPanel.setBackground(FONDO_GENERAL);
        cardPanel.setPreferredSize(new Dimension(400, 450));
        cardPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        // 1. Título
        JLabel lblTitulo = new JLabel("Iniciar Sesión", SwingConstants.CENTER);
        lblTitulo.setFont(FONT_TITULO);
        lblTitulo.setForeground(TEXTO_PRINCIPAL);
        gbc.gridy = 0;
        gbc.insets = new Insets(30, 30, 20, 30);
        cardPanel.add(lblTitulo, gbc);

        // 2. Campo de Usuario
        gbc.gridy = 1;
        gbc.insets = new Insets(10, 30, 10, 30);
        txtUsuario = new CampoTextoPersonalizado("👤", "Nombre de usuario", false);
        cardPanel.add(txtUsuario, gbc);

        // 3. Campo de Contraseña
        gbc.gridy = 2;
        txtPassword = new CampoTextoPersonalizado("🔒", "Contraseña", true);
        cardPanel.add(txtPassword, gbc);

        // 4. Etiqueta de Error
        lblMensajeError = new JLabel(" ", SwingConstants.CENTER);
        lblMensajeError.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMensajeError.setForeground(COLOR_ERROR);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 30, 10, 30);
        cardPanel.add(lblMensajeError, gbc);

        // 5. Botón de Ingreso
        btnIngresar = new JButton("INGRESAR");
        btnIngresar.setFont(FONT_BOTONES);
        btnIngresar.setForeground(FONDO_GENERAL);
        btnIngresar.setBackground(COLOR_PRIMARIO);
        btnIngresar.setFocusPainted(false);
        btnIngresar.setBorderPainted(false);
        btnIngresar.setOpaque(true);
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 30, 20, 30);
        cardPanel.add(btnIngresar, gbc);

        // 6. Pie de página
        JLabel lblFooter = new JLabel("SV-Michi v1.0 © 2026", SwingConstants.CENTER);
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(COLOR_ACENTO);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 30, 20, 30);
        cardPanel.add(lblFooter, gbc);

        getContentPane().add(cardPanel);
    }

    // --- MÉTODOS DE INTERACCIÓN PARA EL CONTROLADOR ---
    public String getUsuario() { 
        return txtUsuario.getTextoIngresado(); 
    }
    
    public String getPassword() { 
        return txtPassword.getTextoIngresado(); 
    }

    public void setMensajeError(String mensaje) {
        lblMensajeError.setText(mensaje);
    }

    public void setErrorVisual(boolean usuarioError, boolean passwordError) {
        txtUsuario.setEstadoError(usuarioError);
        txtPassword.setEstadoError(passwordError);
    }

    public void addLoginListener(ActionListener listener) {
        btnIngresar.addActionListener(listener);
    }

    // --- CLASES INTERNAS PERSONALIZADAS ---
    class PanelRedondeado extends JPanel {
        private int radioBorde;
        public PanelRedondeado(int radio) {
            this.radioBorde = radio;
            setOpaque(false); 
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radioBorde, radioBorde);
            g2.dispose();
        }
    }

    class CampoTextoPersonalizado extends JPanel {
        private JTextField textField;
        private boolean passwordVisible = false;
        private JLabel lblIcon;
        private final String miPlaceholder; // Guardamos el texto del placeholder de forma segura

        public CampoTextoPersonalizado(String iconText, String placeholder, boolean esPassword) {
            this.miPlaceholder = placeholder;
            setLayout(new BorderLayout());
            setBackground(FONDO_GENERAL);
            setPreferredSize(new Dimension(0, 40));
            setEstadoError(false);

            lblIcon = new JLabel(iconText);
            lblIcon.setForeground(COLOR_ACENTO);
            lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
            lblIcon.setBorder(new EmptyBorder(0, 0, 0, 10));
            add(lblIcon, BorderLayout.WEST);

            if (esPassword) {
                textField = new JPasswordField();
                JLabel lblOjo = new JLabel("👁");
                lblOjo.setForeground(COLOR_ACENTO);
                lblOjo.setCursor(new Cursor(Cursor.HAND_CURSOR));
                lblOjo.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        String textoActual = (textField instanceof JPasswordField) 
                                ? new String(((JPasswordField) textField).getPassword()) 
                                : textField.getText();
                                
                        // El ojo solo funciona si no está el placeholder puesto
                        if (!textoActual.equals(miPlaceholder)) {
                            passwordVisible = !passwordVisible;
                            if (passwordVisible) {
                                ((JPasswordField) textField).setEchoChar((char) 0);
                                lblOjo.setForeground(COLOR_PRIMARIO);
                            } else {
                                ((JPasswordField) textField).setEchoChar('•');
                                lblOjo.setForeground(COLOR_ACENTO);
                            }
                        }
                    }
                });
                add(lblOjo, BorderLayout.EAST);
            } else {
                textField = new JTextField();
            }

            textField.setBorder(null);
            textField.setFont(FONT_TEXTO_NORMAL);
            textField.setForeground(COLOR_ACENTO);
            textField.setText(placeholder);

            // Limpiar error al escribir
            textField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyTyped(KeyEvent e) {
                    setEstadoError(false);
                    lblMensajeError.setText(" ");
                }
            });

            // Lógica de Placeholder
            textField.addFocusListener(new FocusListener() {
                @Override
                public void focusGained(FocusEvent e) {
                    String textoActual = (textField instanceof JPasswordField) 
                            ? new String(((JPasswordField) textField).getPassword()) 
                            : textField.getText();

                    if (textoActual.equals(miPlaceholder)) {
                        textField.setText("");
                        textField.setForeground(TEXTO_PRINCIPAL);
                        if (esPassword && !passwordVisible) ((JPasswordField) textField).setEchoChar('•');
                    }
                }
                @Override
                public void focusLost(FocusEvent e) {
                    if (textField.getText().isEmpty()) {
                        textField.setForeground(COLOR_ACENTO);
                        textField.setText(miPlaceholder);
                        if (esPassword) ((JPasswordField) textField).setEchoChar((char) 0);
                    }
                }
            });

            if (esPassword) ((JPasswordField) textField).setEchoChar((char) 0);
            add(textField, BorderLayout.CENTER);
        }

        public void setEstadoError(boolean error) {
            Color colorBorde = error ? COLOR_ERROR : COLOR_ACENTO;
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(colorBorde, 1, true),
                    new EmptyBorder(5, 10, 5, 10)
            ));
            if (lblIcon != null) lblIcon.setForeground(colorBorde);
        }

        public String getTextoIngresado() {
            String textoReal = (textField instanceof JPasswordField) 
                    ? new String(((JPasswordField) textField).getPassword()) 
                    : textField.getText();

            // CORRECCIÓN CRÍTICA: Comparamos contra la cadena de texto literal, no contra el color
            if (textoReal.equals(miPlaceholder)) {
                return ""; 
            }
            return textoReal;
        }
    }
}