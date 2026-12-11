package svmichi.ui;

import svmichi.controladores.ImagenesUtil;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Interfaz emergente dual para Agregar y Editar Productos en el Inventario.
 * Diseño estricto basado en mockup, con área punteada para imágenes y inputs personalizados.
 */
public class BotonesInventarioUI extends JDialog {

    // Paleta de colores ESTRICTA
    public static final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");
    public static final Color COLOR_ACENTO = Color.decode("#BDBCBC");
    public static final Color COLOR_TEXTO = Color.decode("#333333");
    public static final Color FONDO_GENERAL = Color.decode("#FFFFFF");
    public static final Color FONDO_IMAGEN = Color.decode("#F8F9FA"); // Gris súper claro para el fondo punteado
    public static final Color COLOR_ERROR = Color.decode("#FF7070");

    // Tipografías
    public static final Font FONT_TITULO = new Font("Verdana", Font.BOLD, 22);
    public static final Font FONT_ETIQUETA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOTON = new Font("Segoe UI", Font.BOLD, 14);

    // Componentes del formulario
    private JLabel lblTitulo;
    private JTextField txtNombre;
    private JComboBox<String> cmbCategoria;
    private JTextField txtPrecio;
    private JTextField txtStock;
    private JLabel lblImagenPreview;
    private JButton btnSeleccionarArchivo;
    private JButton btnGuardar;
    private JLabel lblCerrar;

    public BotonesInventarioUI(Frame parent) {
        super(parent, true); // Modal
        setUndecorated(true);
        setSize(420, 720); // Ventana más alta para acomodar el área de la imagen
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0)); // Fondo transparente para curvas reales

        PanelRedondeado pnlFondo = new PanelRedondeado(25, COLOR_ACENTO);
        pnlFondo.setBackground(FONDO_GENERAL);
        pnlFondo.setLayout(new BorderLayout());
        pnlFondo.setBorder(new EmptyBorder(25, 30, 25, 30));

        // 1. Cabecera (Icono + Título + Botón Cerrar)
        pnlFondo.add(crearCabecera(), BorderLayout.NORTH);

        // 2. Cuerpo del Formulario
        pnlFondo.add(crearFormulario(), BorderLayout.CENTER);

        // 3. Footer (Botón Guardar)
        pnlFondo.add(crearFooter(), BorderLayout.SOUTH);

        add(pnlFondo);
    }

    private JPanel crearCabecera() {
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        pnlCabecera.setOpaque(false);
        pnlCabecera.setBorder(new EmptyBorder(0, 0, 20, 0));

        lblTitulo = new JLabel("Agregar Producto");
        lblTitulo.setFont(FONT_TITULO);
        lblTitulo.setForeground(COLOR_TEXTO);
        // Preparamos para el icono de caja/inventario superior
        lblTitulo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/AgregarProducto.png", 24, 24));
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

        // --- NOMBRE DEL PRODUCTO ---
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Nombre del producto"), gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        txtNombre = crearTextField();
        pnlForm.add(txtNombre, gbc);

        // --- CATEGORÍA ---
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Categoría"), gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        cmbCategoria = new JComboBox<>(new String[]{"Ropa", "Papelería", "Fiesta"});
        cmbCategoria.setFont(FONT_INPUT);
        cmbCategoria.setForeground(COLOR_TEXTO);
        cmbCategoria.setBackground(FONDO_GENERAL);
        cmbCategoria.setBorder(new BordeRedondeado(10, COLOR_ACENTO));
        cmbCategoria.setFocusable(false);
        cmbCategoria.setPreferredSize(new Dimension(0, 40));
        pnlForm.add(cmbCategoria, gbc);

        // --- PRECIO UNITARIO (Input con símbolo $) ---
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Precio Unitario"), gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearInputDinero(), gbc);

        // --- STOCK ---
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Stock"), gbc);
        
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        txtStock = crearTextField();
        pnlForm.add(txtStock, gbc);

        // --- IMAGEN DEL PRODUCTO (Área de subida) ---
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearEtiqueta("Imagen del producto"), gbc);

        // 1. Caja punteada de previsualización
        gbc.insets = new Insets(0, 0, 10, 0);
        gbc.gridy = fila++;
        pnlForm.add(crearAreaImagenPunteada(), gbc);

        // 2. Falso Input "Seleccionar archivo"
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.gridy = fila++;
        btnSeleccionarArchivo = crearBotonSeleccionarArchivo();
        pnlForm.add(btnSeleccionarArchivo, gbc);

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

    // --- MÉTODOS PÚBLICOS PARA CONFIGURAR LA VISTA ---

    public void setModoEdicion(boolean esEdicion) {
        if (esEdicion) {
            lblTitulo.setText("Editar Producto");
            lblTitulo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/EditarProducto.png", 24, 24));
        } else {
            lblTitulo.setText("Agregar Producto");
            lblTitulo.setIcon(ImagenesUtil.cargar("/Resources/Iconos/AgregarProducto.png", 24, 24));
        }
    }

    // --- CONSTRUCTORES DE ELEMENTOS UI PERSONALIZADOS ---

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_ETIQUETA);
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    private JTextField crearTextField() {
        JTextField txt = new JTextField();
        txt.setFont(FONT_INPUT);
        txt.setForeground(COLOR_TEXTO);
        txt.setPreferredSize(new Dimension(0, 40));
        txt.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(10, COLOR_ACENTO),
                new EmptyBorder(5, 12, 5, 12)
        ));
        return txt;
    }

    private JPanel crearInputDinero() {
        JPanel pnlDinero = new JPanel(new BorderLayout());
        pnlDinero.setOpaque(false);
        pnlDinero.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(10, COLOR_ACENTO),
                new EmptyBorder(5, 12, 5, 12)
        ));
        pnlDinero.setPreferredSize(new Dimension(0, 40));

        JLabel lblDolar = new JLabel("$  ");
        lblDolar.setFont(FONT_INPUT);
        lblDolar.setForeground(COLOR_ACENTO); // Símbolo $ en gris

        txtPrecio = new JTextField();
        txtPrecio.setFont(FONT_INPUT);
        txtPrecio.setForeground(COLOR_TEXTO);
        txtPrecio.setBorder(null); // Sin borde porque el panel ya tiene borde
        txtPrecio.setOpaque(false);

        pnlDinero.add(lblDolar, BorderLayout.WEST);
        pnlDinero.add(txtPrecio, BorderLayout.CENTER);
        return pnlDinero;
    }

    private JPanel crearAreaImagenPunteada() {
        // Panel con fondo gris claro y borde punteado
        JPanel pnlPunteado = new JPanel(new BorderLayout());
        pnlPunteado.setBackground(FONDO_IMAGEN);
        pnlPunteado.setBorder(BorderFactory.createCompoundBorder(
                new BordePunteado(COLOR_ACENTO, 15),
                new EmptyBorder(15, 15, 15, 15)
        ));
        pnlPunteado.setPreferredSize(new Dimension(0, 110));

        // Etiqueta interna con icono y texto
        lblImagenPreview = new JLabel("Imagen placeholder", SwingConstants.CENTER);
        lblImagenPreview.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblImagenPreview.setForeground(COLOR_ACENTO);
        lblImagenPreview.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Placeholder.png", 32, 32));
        lblImagenPreview.setVerticalTextPosition(JLabel.BOTTOM);
        lblImagenPreview.setHorizontalTextPosition(JLabel.CENTER);
        lblImagenPreview.setIconTextGap(8);

        pnlPunteado.add(lblImagenPreview, BorderLayout.CENTER);
        return pnlPunteado;
    }

    private JButton crearBotonSeleccionarArchivo() {
        // Un botón que visualmente simula ser un JTextField con el texto especificado en el diseño
        JButton btn = new JButton();
        btn.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btn.setBackground(FONDO_GENERAL);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 40));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(10, COLOR_ACENTO),
                new EmptyBorder(0, 12, 0, 12)
        ));

        // Uso de HTML para poner "Seleccionar archivo" normal y el resto en gris
        String textoHTML = "<html><span style='color:#333333;'>Seleccionar archivo&nbsp;&nbsp;</span>"
                         + "<span style='color:#777777;'>Ningún archivo seleccionado</span></html>";
        
        JLabel lblTextoArchivo = new JLabel(textoHTML);
        lblTextoArchivo.setFont(FONT_INPUT);
        btn.add(lblTextoArchivo);

        return btn;
    }

    // --- GETTERS PARA EL CONTROLADOR ---
    public JTextField getTxtNombre() { return txtNombre; }
    public JComboBox<String> getCmbCategoria() { return cmbCategoria; }
    public JTextField getTxtPrecio() { return txtPrecio; }
    public JTextField getTxtStock() { return txtStock; }
    public JLabel getLblImagenPreview() { return lblImagenPreview; }
    public JButton getBtnSeleccionarArchivo() { return btnSeleccionarArchivo; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JLabel getLblCerrar() { return lblCerrar; }

    // =========================================================================
    // CLASES INTERNAS DE ESTILOS Y BORDES
    // =========================================================================

    /**
     * Borde estricto punteado (Dashed) utilizado para el área de la imagen.
     */
    public static class BordePunteado extends AbstractBorder {
        private Color color;
        private int radio;

        public BordePunteado(Color color, int radio) {
            this.color = color;
            this.radio = radio;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            // Patrón de línea punteada: 6px pintados, 5px transparentes
            Stroke stroke = new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{6f, 5f}, 0);
            g2.setStroke(stroke);
            g2.drawRoundRect(x, y, width - 1, height - 1, radio, radio);
            g2.dispose();
        }
    }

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
        private int radio = 20; // Radio más suave y pronunciado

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
            // Se dibuja un poco más pequeño para no solaparse y "morder" el borde
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radio, radio);
            g2.dispose();
            super.paintComponent(g); 
        }

        @Override
        protected void paintBorder(Graphics g) {
            if (colorBorde != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(colorBorde);
                g2.setStroke(new BasicStroke(2f)); // Borde más grueso y nítido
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
    
    // --- GENERADOR DE DIÁLOGO DE CONFIRMACIÓN DE ELIMINACIÓN ---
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

        JPanel pnlCentro = new JPanel();
        pnlCentro.setLayout(new BoxLayout(pnlCentro, BoxLayout.Y_AXIS));
        pnlCentro.setOpaque(false);

        JLabel lblIcono = new JLabel(ImagenesUtil.cargar("/Resources/Iconos/Advertencia.png", 80, 80));
        lblIcono.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = new JLabel("¿Estás seguro?");
        lblTitulo.setFont(FONT_TITULO);
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        String textoMensaje = "<html><div style='text-align: center; color: #666666;'>" +
                "Esta acción no se puede deshacer y el registro se borrará<br>permanentemente.</div></html>";
        JLabel lblMensaje = new JLabel(textoMensaje);
        lblMensaje.setFont(FONT_INPUT);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblElemento = new JLabel("\"" + nombreElemento + "\"");
        lblElemento.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblElemento.setForeground(COLOR_ERROR);
        lblElemento.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlCentro.add(lblIcono);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(lblTitulo);
        pnlCentro.add(Box.createVerticalStrut(15));
        pnlCentro.add(lblMensaje);
        pnlCentro.add(Box.createVerticalStrut(20));
        pnlCentro.add(lblElemento);

        JPanel pnlBotones = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlBotones.setOpaque(false);
        pnlBotones.setBorder(new EmptyBorder(25, 0, 0, 0));

        // Botón Cancelar (Blanco con borde gris)
        BotonRedondeado btnCancelar = new BotonRedondeado("CANCELAR", FONDO_GENERAL, COLOR_ACENTO, COLOR_TEXTO);
        btnCancelar.setPreferredSize(new Dimension(0, 45));
        btnCancelar.addActionListener(e -> {
            confirmado[0] = false;
            dialog.dispose();
        });

        // Botón Eliminar (Fondo coral con borde coral para mantener las dimensiones perfectas)
        BotonRedondeado btnEliminar = new BotonRedondeado("SÍ, ELIMINAR", COLOR_ERROR, COLOR_ERROR, FONDO_GENERAL);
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
}