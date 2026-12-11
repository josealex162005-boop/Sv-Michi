package svmichi.ui;

import svmichi.model.Usuario;
import svmichi.controladores.ImagenesUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Vista de la Gestión de Inventario con paleta de colores estricta y botones redondeados.
 * El manejo de eventos y apertura de JDialogs se delega al Controlador.
 */
public class PanelInventarioUI extends JPanel {

    // Paleta de colores ESTRICTA del sistema SV-Michi
    private final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");   // Rosa Intenso
    private final Color COLOR_SECUNDARIO = Color.decode("#FFD1E8"); // Rosa Pastel
    private final Color COLOR_ACENTO = Color.decode("#BDBCBC");     // Gris
    private final Color COLOR_ERROR = Color.decode("#FF7070");      // Coral para advertencias
    private final Color COLOR_TEXTO = Color.decode("#333333");      // Negro Carbón
    private final Color FONDO_GENERAL = Color.decode("#FFFFFF");    // Blanco Puro
    private final Color VERDE_BTN = new Color(40, 167, 69);         // Verde para agregar

    // Tipografías
    private final Font FONT_TITULO = new Font("Verdana", Font.BOLD, 26);
    private final Font FONT_TEXTO = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font FONT_BOTON = new Font("Segoe UI", Font.BOLD, 14);
    private final Font FONT_ETIQUETA = new Font("Segoe UI", Font.PLAIN, 13);

    // Componentes del Panel
    private JTextField txtBuscador;
    private JComboBox<String> cmbFiltroCategoria;
    private JTable tablaInventario;
    private DefaultTableModel modeloTabla;
    private JButton btnAgregar, btnEditar, btnEliminar;
    private int ultimaFilaSeleccionada = -1;

    public PanelInventarioUI(Usuario usuarioLogueado) {
        setLayout(new BorderLayout(0, 20));
        setBackground(COLOR_SECUNDARIO); 
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. Cabecera dinámica
        add(crearCabecera(usuarioLogueado), BorderLayout.NORTH);

        // 2. Contenedor Principal (Tarjeta Blanca)
        PanelRedondeado pnlCard = new PanelRedondeado(25);
        pnlCard.setBackground(FONDO_GENERAL);
        pnlCard.setLayout(new BorderLayout(0, 20));
        pnlCard.setBorder(new EmptyBorder(25, 30, 25, 30));

        // 2.1 Panel de Búsqueda y Filtros
        pnlCard.add(crearPanelFiltros(), BorderLayout.NORTH);

        // 2.2 Tabla de datos
        pnlCard.add(crearPanelTabla(), BorderLayout.CENTER);

        // 2.3 Botones de acción
        pnlCard.add(crearPanelBotones(), BorderLayout.SOUTH);

        add(pnlCard, BorderLayout.CENTER);
    }

    private JPanel crearCabecera(Usuario usuario) {
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        pnlCabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Gestión de Inventario");
        lblTitulo.setFont(FONT_TITULO);
        lblTitulo.setForeground(COLOR_TEXTO);

        JPanel pnlUsuarioInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlUsuarioInfo.setOpaque(false);

        String nombreDisplay = (usuario != null) ? usuario.getNombre() + " " + usuario.getApellido() : "Admin Usuario";
        JLabel lblSaludo = new JLabel("Hola, " + nombreDisplay);
        lblSaludo.setFont(FONT_ETIQUETA);
        lblSaludo.setForeground(COLOR_TEXTO);

        JLabel lblIconoUser = new JLabel();
        lblIconoUser.setIcon(ImagenesUtil.cargar("/Resources/Iconos/User.png", 40, 40));

        pnlUsuarioInfo.add(lblSaludo);
        pnlUsuarioInfo.add(lblIconoUser);

        pnlCabecera.add(lblTitulo, BorderLayout.WEST);
        pnlCabecera.add(pnlUsuarioInfo, BorderLayout.EAST);

        return pnlCabecera;
    }

    private JPanel crearPanelFiltros() {
        JPanel pnlFiltros = new JPanel(new BorderLayout(20, 0));
        pnlFiltros.setOpaque(false);

        // Buscador
        JPanel pnlBuscador = new JPanel(new BorderLayout(10, 0));
        pnlBuscador.setBackground(FONDO_GENERAL);
        pnlBuscador.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ACENTO, 1, true),
                new EmptyBorder(8, 15, 8, 15)
        ));

        JLabel lblIconoLupa = new JLabel();
        lblIconoLupa.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Lupa.png", 20, 20));

        txtBuscador = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(COLOR_ACENTO);
                    g2.setFont(FONT_TEXTO);
                    int y = (getHeight() - g.getFontMetrics().getHeight()) / 2 + g.getFontMetrics().getAscent();
                    g2.drawString("Buscar producto...", 5, y);
                    g2.dispose();
                }
            }
        };
        txtBuscador.setFont(FONT_TEXTO);
        txtBuscador.setForeground(COLOR_TEXTO);
        txtBuscador.setBorder(null);

        pnlBuscador.add(lblIconoLupa, BorderLayout.WEST);
        pnlBuscador.add(txtBuscador, BorderLayout.CENTER);

        // ComboBox de Categorías Maestra
        cmbFiltroCategoria = new JComboBox<>(new String[]{"Todas", "Papelería", "Fiesta", "Ropa"});
        cmbFiltroCategoria.setFont(FONT_TEXTO);
        cmbFiltroCategoria.setForeground(COLOR_TEXTO);
        cmbFiltroCategoria.setBackground(FONDO_GENERAL);
        cmbFiltroCategoria.setPreferredSize(new Dimension(200, 40));
        cmbFiltroCategoria.setFocusable(false);

        pnlFiltros.add(pnlBuscador, BorderLayout.CENTER);
        pnlFiltros.add(cmbFiltroCategoria, BorderLayout.EAST);

        return pnlFiltros;
    }

    private JPanel crearPanelTabla() {
        JPanel pnlTabla = new JPanel(new BorderLayout());
        pnlTabla.setOpaque(false);
        pnlTabla.setBorder(new EmptyBorder(20, 0, 10, 0)); 

        String[] columnas = {"ID", "Imagen", "Producto", "Categoría", "Precio Unitario", "Stock"};
        modeloTabla = new DefaultTableModel(null, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex == 1) ? Icon.class : Object.class;
            }
        };

        tablaInventario = new JTable(modeloTabla);
        tablaInventario.setRowHeight(55); 
        tablaInventario.setShowVerticalLines(false);
        tablaInventario.setGridColor(new Color(245, 245, 245)); 
        tablaInventario.setSelectionBackground(COLOR_SECUNDARIO);
        tablaInventario.setSelectionForeground(COLOR_TEXTO);
        tablaInventario.setFont(FONT_TEXTO);

        tablaInventario.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int fila = tablaInventario.rowAtPoint(e.getPoint());
                if (fila == ultimaFilaSeleccionada) {
                    tablaInventario.clearSelection();
                    ultimaFilaSeleccionada = -1;
                } else {
                    ultimaFilaSeleccionada = fila;
                }
            }
        });

        JTableHeader cabecera = tablaInventario.getTableHeader();
        cabecera.setDefaultRenderer(new HeaderPersonalizado());
        cabecera.setPreferredSize(new Dimension(cabecera.getWidth(), 45));

        // Renderers especializados
        CeldaTextoPersonalizada textoRenderer = new CeldaTextoPersonalizada();
        for (int i : new int[]{0, 2, 3, 4}) {
            tablaInventario.getColumnModel().getColumn(i).setCellRenderer(textoRenderer);
        }
        tablaInventario.getColumnModel().getColumn(1).setCellRenderer(new ImagenCellRenderer());
        tablaInventario.getColumnModel().getColumn(5).setCellRenderer(new StockCellRenderer());

        JScrollPane scrollPane = new JScrollPane(tablaInventario);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(FONDO_GENERAL);
        
        pnlTabla.add(scrollPane, BorderLayout.CENTER);
        return pnlTabla;
    }

    private JPanel crearPanelBotones() {
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlBotones.setOpaque(false);

        btnAgregar = new BotonRedondeado("+ AGREGAR", VERDE_BTN, null, FONDO_GENERAL);
        btnAgregar.setPreferredSize(new Dimension(150, 45));

        btnEditar = new BotonRedondeado("EDITAR", COLOR_PRIMARIO, null, FONDO_GENERAL);
        btnEditar.setPreferredSize(new Dimension(130, 45));
        btnEditar.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Editar.png", 20, 20));
        btnEditar.setIconTextGap(10);
        
        btnEliminar = new BotonRedondeado("ELIMINAR", FONDO_GENERAL, COLOR_ERROR, COLOR_ERROR);
        btnEliminar.setPreferredSize(new Dimension(140, 45));
        btnEliminar.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Eliminar.png", 20, 20));
        btnEliminar.setIconTextGap(10);

        pnlBotones.add(btnAgregar);
        pnlBotones.add(btnEditar);
        pnlBotones.add(btnEliminar);

        return pnlBotones;
    }

    // --- GETTERS PARA EL CONTROLADOR ---
    public JTextField getTxtBuscador() { return txtBuscador; }
    public JComboBox<String> getCmbFiltroCategoria() { return cmbFiltroCategoria; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
    public JTable getTablaInventario() { return tablaInventario; }
    public JButton getBtnAgregar() { return btnAgregar; }
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnEliminar() { return btnEliminar; }

    // --- RENDERERS INTERNOS ---
    private class HeaderPersonalizado extends DefaultTableCellRenderer {
        public HeaderPersonalizado() {
            setOpaque(true);
            setBackground(COLOR_SECUNDARIO);
            setForeground(COLOR_TEXTO);
            setFont(FONT_BOTON);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 20, 0, 0)); 
        }
    }

    private class CeldaTextoPersonalizada extends DefaultTableCellRenderer {
        public CeldaTextoPersonalizada() {
            setFont(FONT_TEXTO);
            setBorder(new EmptyBorder(0, 20, 0, 0)); 
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBackground(isSelected ? table.getSelectionBackground() : FONDO_GENERAL);
            setForeground(COLOR_TEXTO);
            return this;
        }
    }

    private class ImagenCellRenderer extends DefaultTableCellRenderer {
        public ImagenCellRenderer() { setHorizontalAlignment(SwingConstants.CENTER); }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBackground(isSelected ? table.getSelectionBackground() : FONDO_GENERAL);
            setText("");
            setIcon((value instanceof Icon) ? (Icon) value : null);
            return this;
        }
    }

    private class StockCellRenderer extends DefaultTableCellRenderer {
        public StockCellRenderer() { setBorder(new EmptyBorder(0, 20, 0, 0)); }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBackground(isSelected ? table.getSelectionBackground() : FONDO_GENERAL);
            if (value != null && value.toString().equals("0")) {
                setForeground(COLOR_ERROR);
                setFont(new Font("Segoe UI", Font.BOLD, 14));
            } else {
                setForeground(COLOR_TEXTO);
                setFont(FONT_TEXTO);
            }
            return this;
        }
    }

    private class BotonRedondeado extends JButton {
        private Color fondo, borde;
        public BotonRedondeado(String t, Color f, Color b, Color tc) {
            super(t);
            this.fondo = f; this.borde = b;
            setFont(FONT_BOTON); setForeground(tc);
            setFocusPainted(false); setContentAreaFilled(false); setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? fondo.darker() : fondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
            g2.dispose();
            super.paintComponent(g); 
        }
        @Override
        protected void paintBorder(Graphics g) {
            if (borde != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(borde);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 25, 25);
                g2.dispose();
            }
        }
    }

    private class PanelRedondeado extends JPanel {
        private int arco;
        public PanelRedondeado(int a) { this.arco = a; setOpaque(false); }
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