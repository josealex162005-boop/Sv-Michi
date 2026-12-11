package svmichi.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import svmichi.db.ConexionDB;
import svmichi.controladores.ImagenesUtil;

/**
 * Ventana modal estilizada para la configuración local de MySQL en SV-Michi.
 */
public class ConfiguracionDBUI extends JDialog {

    // --- PALETA DE COLORES LOCALES PARA EVITAR ERRORES DE ACOPLAMIENTO ---
    private final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");   // Rosa Intenso
    private final Color COLOR_ACENTO = Color.decode("#BDBCBC");     // Gris funcional
    private final Color TEXTO_PRINCIPAL = Color.decode("#333333");  // Gris oscuro

    /**
     * Constructor principal compatible para iniciarse de forma independiente
     * o vinculada a una ventana padre.
     */
    public ConfiguracionDBUI(Window parent) {
        super(parent, "Configuración de Base de Datos", ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0)); // Permitir transparencia para bordes redondeados
        setSize(400, 460); // Un poco más de espacio para que respire el diseño
        setLocationRelativeTo(parent);

        // --- CONTENEDOR PRINCIPAL (Tarjeta Blanca) ---
        JPanel pnlFondo = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 25, 25); // Bordes más suaves
                g2.setColor(new Color(220, 220, 220)); // Borde sutil exterior
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 25, 25);
                g2.dispose();
            }
        };
        pnlFondo.setOpaque(false);
        pnlFondo.setBorder(new EmptyBorder(30, 35, 30, 35)); // Márgenes internos globales

        // --- CABECERA ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);
        pnlHeader.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel lblTitulo = new JLabel("Conectar Base de Datos");
        try {
            lblTitulo.setIcon(ImagenesUtil.cargar("/sv/michi/icons/database.png", 26, 26));
            lblTitulo.setIconTextGap(10); // Espacio entre icono y texto
        } catch(Exception e) {
            lblTitulo.setText("Conectar Base de Datos");
        }
        lblTitulo.setFont(new Font("Verdana", Font.BOLD, 17));
        lblTitulo.setForeground(TEXTO_PRINCIPAL);

        JLabel lblCerrar = new JLabel("X"); // Aspa más estética
        lblCerrar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCerrar.setForeground(COLOR_ACENTO);
        lblCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblCerrar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.exit(0); 
            }
        });

        pnlHeader.add(lblTitulo, BorderLayout.WEST);
        pnlHeader.add(lblCerrar, BorderLayout.EAST);

        // --- CUERPO / FORMULARIO ---
        JPanel pnlForm = new JPanel();
        pnlForm.setLayout(new BoxLayout(pnlForm, BoxLayout.Y_AXIS));
        pnlForm.setOpaque(false);

        // Instrucciones centradas y elegantes
        JLabel lblInfo = new JLabel("<html><div style='text-align: center;'>No se pudo establecer la conexión automática.<br>Ingrese las credenciales de su MySQL local.</div></html>");
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblInfo.setForeground(Color.GRAY);
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT); // Centrar en el BoxLayout
        lblInfo.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Contenedor para el texto de información con margen inferior
        JPanel pnlInfoContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pnlInfoContainer.setOpaque(false);
        pnlInfoContainer.setBorder(new EmptyBorder(0, 0, 25, 0));
        pnlInfoContainer.add(lblInfo);
        
        pnlForm.add(pnlInfoContainer);

        // Campos de texto
        JTextField txtUsuario = new JTextField("root");
        JPasswordField txtPassword = new JPasswordField();

        agregarCampoFormulario(pnlForm, "Usuario MySQL Server", txtUsuario);
        agregarCampoFormulario(pnlForm, "Contraseña MySQL Server", txtPassword);

        // --- FOOTER / BOTÓN PROBAR Y GUARDAR ---
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setOpaque(false);
        pnlFooter.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton btnConectar = new JButton("CONECTAR Y GUARDAR") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_PRIMARIO); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15); // Botón redondeado
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnConectar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConectar.setForeground(Color.WHITE);
        btnConectar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnConectar.setContentAreaFilled(false);
        btnConectar.setFocusPainted(false);
        btnConectar.setBorder(new EmptyBorder(12, 0, 12, 0));
        btnConectar.setPreferredSize(new Dimension(0, 45));

        btnConectar.addActionListener(e -> {
            String user = txtUsuario.getText().trim();
            String pass = new String(txtPassword.getPassword());

            // Validar credenciales
            if (ConexionDB.probarConexion(user, pass)) {
                ConexionDB.guardarCredenciales(user, pass); 
                JOptionPane.showMessageDialog(this, "¡Conexión establecida con éxito!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dispose(); 
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo conectar.\nVerifique que el usuario o la contraseña sean correctos\no que su servidor MySQL esté activo.", "Error de Conexión", JOptionPane.ERROR_MESSAGE);
            }
        });

        pnlFooter.add(btnConectar, BorderLayout.CENTER);

        // --- ENSAMBLAJE FINAL ---
        pnlFondo.add(pnlHeader, BorderLayout.NORTH);
        pnlFondo.add(pnlForm, BorderLayout.CENTER);
        pnlFondo.add(pnlFooter, BorderLayout.SOUTH);

        add(pnlFondo);
    }

    /**
     * Método auxiliar para crear campos uniformes, forzando su alineación y tamaño máximo.
     */
    private void agregarCampoFormulario(JPanel contenedor, String textoLabel, JComponent campo) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setOpaque(false);
        
        JLabel lbl = new JLabel(textoLabel);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Etiqueta en negrita para mejor lectura
        lbl.setForeground(TEXTO_PRINCIPAL);
        lbl.setBorder(new EmptyBorder(0, 0, 5, 0));
        
        campo.setPreferredSize(new Dimension(0, 40));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ACENTO, 1, true),
                new EmptyBorder(5, 12, 5, 12) // Padding interior más cómodo
        ));

        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(campo, BorderLayout.CENTER);
        pnl.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // TRUCO PARA BOXLAYOUT: Forzar que ocupe todo el ancho pero restrinja su alto
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        pnl.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        contenedor.add(pnl);
    }
}