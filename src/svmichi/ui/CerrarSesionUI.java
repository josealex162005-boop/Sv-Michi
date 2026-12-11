package svmichi.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import svmichi.controladores.ImagenesUtil;

/**
 * Diálogo personalizado para confirmación de cierre de sesión.
 * Diseño fiel al mockup visual (Material/Pastel).
 */
public class CerrarSesionUI extends JDialog {

    private JButton btnVolver;
    private JButton btnCerrarSesion;

    public CerrarSesionUI(Frame parent) {
        super(parent, true); 
        setUndecorated(true); 
        setSize(480, 360);
        setLocationRelativeTo(parent);
        
        // CRÍTICO: Hace que el fondo del JDialog sea transparente para que 
        // el PanelRedondeado se vea perfecto sin esquinas grises o blancas.
        setBackground(new Color(0, 0, 0, 0)); 

        // Panel principal con borde redondeado
        PanelRedondeado pnlPrincipal = new PanelRedondeado(35);
        pnlPrincipal.setBackground(Color.WHITE);
        pnlPrincipal.setLayout(new GridBagLayout());
        
        // Borde sutil gris claro como en la imagen
        pnlPrincipal.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. Imagen del Michi
        JLabel lblIcono = new JLabel();
        lblIcono.setHorizontalAlignment(SwingConstants.CENTER);
        ImageIcon michiIcon = ImagenesUtil.cargar("/Resources/Iconos/MichiDespedida.png", 110, 110);
        if (michiIcon != null) {
            lblIcono.setIcon(michiIcon);
        } else {
            lblIcono.setText("🐱"); 
            lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        }
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 0, 15, 0);
        pnlPrincipal.add(lblIcono, gbc);

        // 2. Título
        JLabel lblTitulo = new JLabel("¿Ya te vas?", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Verdana", Font.BOLD, 26));
        lblTitulo.setForeground(Color.decode("#333333"));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        pnlPrincipal.add(lblTitulo, gbc);

        // 3. Texto descriptivo
        JLabel lblMensaje = new JLabel("<html><center>Asegúrate de haber guardado tus cambios y realizado el corte<br>de caja si es necesario.</center></html>", SwingConstants.CENTER);
        lblMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblMensaje.setForeground(Color.decode("#777777")); // Gris intermedio
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 30, 35, 30);
        pnlPrincipal.add(lblMensaje, gbc);

        // 4. Contenedor de Botones
        JPanel pnlBotones = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlBotones.setOpaque(false);

        // --- BOTÓN VOLVER ---
        btnVolver = new JButton("VOLVER");
        estilizarBoton(btnVolver, Color.WHITE, Color.decode("#333333"), false);
        btnVolver.addActionListener(e -> dispose());

        // --- BOTÓN CERRAR SESIÓN ---
        btnCerrarSesion = new JButton("CERRAR SESIÓN");
        estilizarBoton(btnCerrarSesion, MenuPrincipalUI.COLOR_PRIMARIO, Color.WHITE, true);
        
        // Agregamos el icono de salida al botón rosa
        ImageIcon iconoSalir = ImagenesUtil.cargar("/Resources/Iconos/CerrarSesion.png", 22, 22);
        if (iconoSalir != null) {
            btnCerrarSesion.setIcon(iconoSalir);
            btnCerrarSesion.setIconTextGap(10); // Separación entre icono y texto
        }

        pnlBotones.add(btnVolver);
        pnlBotones.add(btnCerrarSesion);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 30, 30, 30);
        pnlPrincipal.add(pnlBotones, gbc);

        add(pnlPrincipal);
    }

    /**
     * Método centralizado para aplicar los estilos de los botones según la imagen.
     */
    private void estilizarBoton(JButton btn, Color fondo, Color texto, boolean esPrimario) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setPreferredSize(new Dimension(0, 45)); // Altura uniforme para ambos botones

        if (!esPrimario) {
            // Borde gris redondeado para el botón "Volver"
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#CCCCCC"), 2, true),
                new EmptyBorder(5, 15, 5, 15)
            ));
        } else {
            // Sin borde para el botón rosa
            btn.setBorderPainted(false);
            btn.setOpaque(true);
        }
    }

    public void addLogoutAction(ActionListener action) {
        btnCerrarSesion.addActionListener(action);
    }

    // Clase interna para el fondo con esquinas redondeadas
    class PanelRedondeado extends JPanel {
        private int arco;
        public PanelRedondeado(int arco) { 
            this.arco = arco; 
            setOpaque(false); 
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}