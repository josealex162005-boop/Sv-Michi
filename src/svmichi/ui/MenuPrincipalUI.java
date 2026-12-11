package svmichi.ui;

import svmichi.model.Usuario;
import svmichi.controladores.ImagenesUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import svmichi.controladores.ControladorLogin;
import svmichi.logica.UsuarioServicio;

/**
 * Vista Principal del sistema SV-Michi. Diseñada para ser gestionada
 * externamente por un MenuController.
 */
public class MenuPrincipalUI extends JFrame {

    // --- CONSTANTES DE DISEÑO ---
    public static final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");
    public static final Color COLOR_SECUNDARIO = Color.decode("#FFD1E8");
    public static final Color COLOR_ACENTO = Color.decode("#BDBCBC");
    public static final Color TEXTO_PRINCIPAL = Color.decode("#333333");
    public static final Color FONDO_GENERAL = Color.decode("#FFFFFF");

    public static final Font FONT_TITULO = new Font("Verdana", Font.BOLD, 26);
    public static final Font FONT_TEXTO_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOTONES = new Font("Segoe UI", Font.BOLD, 14);

    // --- COMPONENTES ---
    private JPanel pnlContenedorTarjetas;
    private JPanel pnlCuerpoMenu;
    private CardLayout cardLayout;
    private ArrayList<BotonMenu> listaBotonesMenu;
    private final Usuario usuarioSesion;

    public MenuPrincipalUI(Usuario usuario) {
        this.usuarioSesion = usuario;
        this.listaBotonesMenu = new ArrayList<>();
        configurarFrame();
        inicializarEstructuraBase();
    }

    private void configurarFrame() {
        setTitle("SV-Michi - Gestión de Ventas (" + usuarioSesion.getNombre() + ")");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarEstructuraBase() {
        cardLayout = new CardLayout();
        pnlContenedorTarjetas = new JPanel(cardLayout);

        // Agregamos el Sidebar y el contenedor de tarjetas (paneles)
        add(crearSidebar(), BorderLayout.WEST);
        add(pnlContenedorTarjetas, BorderLayout.CENTER);
    }

    // --- MÉTODOS PARA EL CONTROLADOR (API de la Vista) ---
    public void registrarPanel(JPanel panel, String id) {
        pnlContenedorTarjetas.add(panel, id);
    }

    public void agregarBotonMenu(String iconPath, String texto, String cardId) {
        BotonMenu btn = new BotonMenu(iconPath, texto, false, cardId);
        listaBotonesMenu.add(btn);
        pnlCuerpoMenu.add(btn);
        
        pnlCuerpoMenu.add(Box.createRigidArea(new Dimension(0, 8)));
        pnlCuerpoMenu.revalidate();
        pnlCuerpoMenu.repaint();
    }

    public void mostrarPanel(String cardId) {
        // Actualizar estado visual de los botones
        for (BotonMenu btn : listaBotonesMenu) {
            btn.setActivo(btn.getCardName().equals(cardId));
        }
        cardLayout.show(pnlContenedorTarjetas, cardId);
    }

    // --- CONSTRUCCIÓN DE COMPONENTES VISUALES ---
    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(COLOR_PRIMARIO);
        sidebar.setPreferredSize(new Dimension(260, 0));

        // 1. Header (Logo y Usuario)
        sidebar.add(crearHeaderSidebar(), BorderLayout.NORTH);

        // 2. Cuerpo del Menú (Botones dinámicos)
        pnlCuerpoMenu = new JPanel();
        pnlCuerpoMenu.setBackground(COLOR_PRIMARIO);
        pnlCuerpoMenu.setLayout(new BoxLayout(pnlCuerpoMenu, BoxLayout.Y_AXIS));
        pnlCuerpoMenu.setBorder(new EmptyBorder(10, 15, 0, 15));
        sidebar.add(pnlCuerpoMenu, BorderLayout.CENTER);

        // 3. Footer (Cerrar Sesión)
        sidebar.add(crearFooterSidebar(), BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel crearHeaderSidebar() {
        JPanel pnlHeader = new JPanel();
        pnlHeader.setBackground(COLOR_PRIMARIO);
        pnlHeader.setLayout(new BoxLayout(pnlHeader, BoxLayout.Y_AXIS));
        pnlHeader.setBorder(new EmptyBorder(30, 0, 20, 0));

        JLabel lblLogo = new JLabel("", SwingConstants.CENTER);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblLogo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Logo.png ", 80, 80));

        JLabel lblUser = new JLabel(usuarioSesion.getNombre(), SwingConstants.CENTER);
        lblUser.setFont(FONT_BOTONES);
        lblUser.setForeground(FONDO_GENERAL);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblUser.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel lblRol = new JLabel(usuarioSesion.getRol().getNombreRol(), SwingConstants.CENTER);
        lblRol.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblRol.setForeground(COLOR_SECUNDARIO);
        lblRol.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlHeader.add(lblLogo);
        pnlHeader.add(lblUser);
        pnlHeader.add(lblRol);
        return pnlHeader;
    }

private JPanel crearFooterSidebar() {
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlFooter.setBackground(COLOR_PRIMARIO);
        pnlFooter.setBorder(new EmptyBorder(10, 15, 20, 10));

        JLabel lblLogout = new JLabel("Cerrar sesión");
        lblLogout.setIcon(ImagenesUtil.cargar("/Resources/Iconos/CerrarSesion.png", 20, 20));
        lblLogout.setFont(FONT_TEXTO_NORMAL);
        lblLogout.setForeground(FONDO_GENERAL);
        lblLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblLogout.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 1. Instanciamos el diálogo de confirmación (pasa 'this' como padre)
                CerrarSesionUI dialogoCierre = new CerrarSesionUI(MenuPrincipalUI.this);
                
                // 2. Definimos qué pasa cuando el usuario confirma "Cerrar Sesión"
                dialogoCierre.addLogoutAction(event -> {
                    dialogoCierre.dispose(); // Cierra el mensaje emergente
                    MenuPrincipalUI.this.dispose(); // Cierra el menú principal
                    
                    // 3. Retornamos al Login mediante su controlador
                    SwingUtilities.invokeLater(() -> {
                        InicioSesionUI vistaLogin = new InicioSesionUI();
                        // Pasamos el servicio necesario para la lógica de autenticación
                        new ControladorLogin(vistaLogin, new UsuarioServicio());
                        vistaLogin.setVisible(true);
                    });
                });

                // 4. Mostramos el diálogo (al ser modal, detiene el flujo aquí)
                dialogoCierre.setVisible(true);
            }
        });

        pnlFooter.add(lblLogout);
        return pnlFooter;
    }
    // --- CLASE INTERNA: BOTÓN PERSONALIZADO ---
    class BotonMenu extends JPanel {

        private boolean isActive;
        private JLabel lblContent;
        private String cardName;

        public BotonMenu(String iconPath, String text, boolean isActive, String cardName) {
            this.isActive = isActive;
            this.cardName = cardName;
            configurarBoton(iconPath, text);
            agregarEventos();
        }

        private void configurarBoton(String iconPath, String text) {
            setLayout(new BorderLayout());
            setPreferredSize(new Dimension(230, 45));
            setMaximumSize(new Dimension(230, 45));
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            lblContent = new JLabel("  " + text);
            lblContent.setIcon(ImagenesUtil.cargar(iconPath, 22, 22));
            actualizarEstilo();
            add(lblContent, BorderLayout.CENTER);
        }

        private void agregarEventos() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    mostrarPanel(cardName);
                }
            });
        }

        public void setActivo(boolean estado) {
            this.isActive = estado;
            actualizarEstilo();
            repaint();
        }

        public String getCardName() {
            return cardName;
        }

        private void actualizarEstilo() {
            if (isActive) {
                lblContent.setForeground(COLOR_PRIMARIO);
                lblContent.setFont(FONT_BOTONES);
            } else {
                lblContent.setForeground(FONDO_GENERAL);
                lblContent.setFont(FONT_TEXTO_NORMAL);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isActive ? FONDO_GENERAL : COLOR_PRIMARIO);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
