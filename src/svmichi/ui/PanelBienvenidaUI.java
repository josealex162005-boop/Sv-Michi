package svmichi.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import svmichi.controladores.ImagenesUtil;

/**
 * Panel de inicio que saluda al usuario al entrar al sistema.
 * Ahora es público para ser accesible desde el MenuController.
 */
public class PanelBienvenidaUI extends JPanel {

    public PanelBienvenidaUI() {
        // Configuramos el fondo usando las constantes de la vista principal
        setLayout(new BorderLayout());
        setBackground(MenuPrincipalUI.COLOR_SECUNDARIO);
        setBorder(new EmptyBorder(50, 50, 50, 50));

        // Panel central con diseño redondeado (Estilo Card)
        JPanel cardBienvenida = new PanelRedondeado(30);
        cardBienvenida.setBackground(MenuPrincipalUI.FONDO_GENERAL);
        cardBienvenida.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 20, 10, 20);

        // 1. Logo o Icono Principal
        JLabel lblLogo = new JLabel();
        // Intentamos cargar el logo grande, si no existe, usamos un emoji como respaldo
        ImageIcon icon = ImagenesUtil.cargar("/Resources/Iconos/Logo.png", 180, 180);
        if (icon != null) {
            lblLogo.setIcon(icon);
        } else {
            lblLogo.setText("🐾");
            lblLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 100));
        }
        gbc.gridy = 0;
        cardBienvenida.add(lblLogo, gbc);

        // 2. Título de Bienvenida
        JLabel lblTitulo = new JLabel("¡Bienvenido a SV-Michi!", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Verdana", Font.BOLD, 42));
        lblTitulo.setForeground(MenuPrincipalUI.COLOR_PRIMARIO);
        gbc.gridy = 1;
        gbc.insets = new Insets(20, 20, 5, 20);
        cardBienvenida.add(lblTitulo, gbc);

        // 3. Separador Estético
        JPanel separador = new JPanel();
        separador.setPreferredSize(new Dimension(150, 4));
        separador.setBackground(MenuPrincipalUI.COLOR_SECUNDARIO);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 20, 20, 20);
        cardBienvenida.add(separador, gbc);

        // 4. Texto de Instrucción
        JLabel lblInstruccion = new JLabel("Gestiona tus ventas y productos de forma sencilla.");
        lblInstruccion.setFont(MenuPrincipalUI.FONT_TEXTO_NORMAL);
        lblInstruccion.setForeground(MenuPrincipalUI.COLOR_ACENTO);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 20, 5, 20);
        cardBienvenida.add(lblInstruccion, gbc);

        JLabel lblSubInstruccion = new JLabel("Selecciona una opción del menú lateral para comenzar.");
        lblSubInstruccion.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblSubInstruccion.setForeground(MenuPrincipalUI.COLOR_ACENTO);
        gbc.gridy = 4;
        cardBienvenida.add(lblSubInstruccion, gbc);

        add(cardBienvenida, BorderLayout.CENTER);
    }

    // Clase interna para el diseño redondeado de la tarjeta
    private class PanelRedondeado extends JPanel {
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
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arco, arco);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}