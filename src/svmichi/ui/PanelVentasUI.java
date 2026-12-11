package svmichi.ui;

import svmichi.model.Usuario;
import svmichi.controladores.ImagenesUtil;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Vista del Punto de Venta (POS) con paleta de colores estricta.
 * Diseño dividido en catálogo de productos y carrito de compras actual.
 * Incluye diálogo estético para confirmación de ventas.
 */
public class PanelVentasUI extends JPanel {

    // Paleta de colores ESTRICTA del sistema SV-Michi
    public static final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");   // Rosa Intenso
    public static final Color COLOR_SECUNDARIO = Color.decode("#FFD1E8"); // Rosa Pastel
    public static final Color COLOR_ACENTO = Color.decode("#BDBCBC");     // Gris
    public static final Color COLOR_ERROR = Color.decode("#FF7070");      // Coral
    public static final Color COLOR_TEXTO = Color.decode("#333333");      // Negro Carbón
    public static final Color FONDO_GENERAL = Color.decode("#FFFFFF");    // Blanco Puro
    public static final Color FONDO_IMAGEN = Color.decode("#F2F2F2");     // Gris para imagen
    public static final Color BORDE_TARJETA = new Color(225, 225, 225);   // Gris suave bordes
    public static final Color VERDE_EXITO = new Color(40, 167, 69);       // Verde cambio

    // Tipografías
    public static final Font FONT_TITULO = new Font("Verdana", Font.BOLD, 26);
    public static final Font FONT_SUBTITULO = new Font("Verdana", Font.BOLD, 16);
    public static final Font FONT_TEXTO = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_TEXTO_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BOTON = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_ETIQUETA = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_TOTAL = new Font("Verdana", Font.BOLD, 32);

    private JTextField txtBuscador;
    private JPanel pnlGridProductos;
    private JPanel pnlContenedorCarrito;
    private JLabel lblTotalPagar;
    private JTextField txtEfectivo;
    private JTextField txtCambio;
    private JButton btnConfirmarCompra;

    public PanelVentasUI(Usuario usuarioLogueado) {
        setLayout(new BorderLayout(20, 20));
        setBackground(COLOR_SECUNDARIO); 
        setBorder(new EmptyBorder(30, 40, 30, 40));

        add(crearCabecera(usuarioLogueado), BorderLayout.NORTH);

        JPanel pnlSplit = new JPanel(new BorderLayout(25, 0));
        pnlSplit.setOpaque(false);
        pnlSplit.add(crearPanelIzquierdo(), BorderLayout.CENTER);
        pnlSplit.add(crearPanelDerecho(), BorderLayout.EAST);

        add(pnlSplit, BorderLayout.CENTER);
    }

    private JPanel crearCabecera(Usuario usuario) {
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        pnlCabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Punto de Venta");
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

    private JPanel crearPanelIzquierdo() {
        PanelRedondeado pnlIzquierdo = new PanelRedondeado(25, FONDO_GENERAL);
        pnlIzquierdo.setBackground(FONDO_GENERAL);
        pnlIzquierdo.setLayout(new BorderLayout(0, 20));
        pnlIzquierdo.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel pnlBuscador = new JPanel(new BorderLayout(10, 0));
        pnlBuscador.setBackground(FONDO_GENERAL);
        pnlBuscador.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(15, COLOR_ACENTO),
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

        pnlGridProductos = new JPanel(new GridLayout(0, 3, 20, 20));
        pnlGridProductos.setOpaque(false);
        
        JPanel pnlWrapperGrid = new JPanel(new BorderLayout());
        pnlWrapperGrid.setOpaque(false);
        pnlWrapperGrid.add(pnlGridProductos, BorderLayout.NORTH);

        JScrollPane scrollProductos = new JScrollPane(pnlWrapperGrid);
        scrollProductos.setBorder(null);
        scrollProductos.setOpaque(false);
        scrollProductos.getViewport().setOpaque(false);
        scrollProductos.getVerticalScrollBar().setUnitIncrement(16);

        pnlIzquierdo.add(pnlBuscador, BorderLayout.NORTH);
        pnlIzquierdo.add(scrollProductos, BorderLayout.CENTER);

        return pnlIzquierdo;
    }

    private JPanel crearPanelDerecho() {
        JPanel pnlDerecho = new JPanel(new BorderLayout(0, 15));
        pnlDerecho.setOpaque(false);
        pnlDerecho.setPreferredSize(new Dimension(340, 0));

        JLabel lblVentaActual = new JLabel("Venta Actual");
        lblVentaActual.setFont(FONT_SUBTITULO);
        lblVentaActual.setForeground(COLOR_TEXTO);
        
        pnlContenedorCarrito = new JPanel();
        pnlContenedorCarrito.setLayout(new BoxLayout(pnlContenedorCarrito, BoxLayout.Y_AXIS));
        pnlContenedorCarrito.setOpaque(false);
        
        JPanel pnlWrapperCarrito = new JPanel(new BorderLayout());
        pnlWrapperCarrito.setOpaque(false);
        pnlWrapperCarrito.add(pnlContenedorCarrito, BorderLayout.NORTH);

        JScrollPane scrollCarrito = new JScrollPane(pnlWrapperCarrito);
        scrollCarrito.setBorder(null);
        scrollCarrito.setOpaque(false);
        scrollCarrito.getViewport().setOpaque(false);
        scrollCarrito.getVerticalScrollBar().setUnitIncrement(16);
        scrollCarrito.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));

        pnlDerecho.add(lblVentaActual, BorderLayout.NORTH);
        pnlDerecho.add(scrollCarrito, BorderLayout.CENTER);
        pnlDerecho.add(crearPanelCheckout(), BorderLayout.SOUTH);

        return pnlDerecho;
    }

    private JPanel crearPanelCheckout() {
        JPanel pnlCheckout = new JPanel();
        pnlCheckout.setLayout(new BoxLayout(pnlCheckout, BoxLayout.Y_AXIS));
        pnlCheckout.setOpaque(false);

        PanelRedondeado pnlTotal = new PanelRedondeado(20, FONDO_GENERAL);
        pnlTotal.setBackground(FONDO_GENERAL);
        pnlTotal.setLayout(new GridLayout(2, 1, 0, 5));
        pnlTotal.setBorder(new EmptyBorder(15, 20, 15, 20));
        pnlTotal.setMaximumSize(new Dimension(400, 90));

        JLabel lblTextoTotal = new JLabel("TOTAL A PAGAR", SwingConstants.CENTER);
        lblTextoTotal.setFont(FONT_ETIQUETA);
        lblTextoTotal.setForeground(COLOR_ACENTO);

        lblTotalPagar = new JLabel("$0.00", SwingConstants.CENTER);
        lblTotalPagar.setFont(FONT_TOTAL);
        lblTotalPagar.setForeground(COLOR_PRIMARIO);

        pnlTotal.add(lblTextoTotal);
        pnlTotal.add(lblTotalPagar);

        JPanel pnlMontos = new JPanel(new GridLayout(4, 1, 0, 5));
        pnlMontos.setOpaque(false);
        pnlMontos.setBorder(new EmptyBorder(15, 0, 15, 0));

        JLabel lblEfectivo = new JLabel("Efectivo:");
        lblEfectivo.setFont(FONT_TEXTO_BOLD);
        lblEfectivo.setForeground(COLOR_TEXTO);
        txtEfectivo = new JTextField();
        estilizarInput(txtEfectivo, COLOR_TEXTO, true);

        JLabel lblCambio = new JLabel("Cambio:");
        lblCambio.setFont(FONT_TEXTO_BOLD);
        lblCambio.setForeground(COLOR_TEXTO);
        txtCambio = new JTextField("$0.00");
        estilizarInput(txtCambio, VERDE_EXITO, false);

        pnlMontos.add(lblEfectivo); pnlMontos.add(txtEfectivo);
        pnlMontos.add(lblCambio); pnlMontos.add(txtCambio);

        btnConfirmarCompra = new BotonRedondeado("CONFIRMAR COMPRA", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 20);
        btnConfirmarCompra.setPreferredSize(new Dimension(340, 50));
        btnConfirmarCompra.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Ventas.png", 22, 22));
        btnConfirmarCompra.setIconTextGap(10);

        pnlCheckout.add(pnlTotal);
        pnlCheckout.add(pnlMontos);
        pnlCheckout.add(btnConfirmarCompra);

        return pnlCheckout;
    }

    private void estilizarInput(JTextField txt, Color colorTexto, boolean editable) {
        txt.setFont(FONT_TEXTO);
        txt.setForeground(colorTexto);
        txt.setBackground(FONDO_GENERAL);
        txt.setEditable(editable);
        txt.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(12, FONDO_GENERAL),
                new EmptyBorder(8, 12, 8, 12)
        ));
    }

    // --- GETTERS ---
    public JTextField getTxtBuscador() { return txtBuscador; }
    public JPanel getPnlGridProductos() { return pnlGridProductos; }
    public JPanel getPnlContenedorCarrito() { return pnlContenedorCarrito; }
    public JLabel getLblTotalPagar() { return lblTotalPagar; }
    public JTextField getTxtEfectivo() { return txtEfectivo; }
    public JTextField getTxtCambio() { return txtCambio; }
    public JButton getBtnConfirmarCompra() { return btnConfirmarCompra; }

    // --- CLASES INTERNAS ---

    public static class TarjetaProducto extends PanelRedondeado {
        private JButton btnAgregar;

        public TarjetaProducto(String nombre, String stockStr, String precio, ImageIcon imagen) {
            super(20, BORDE_TARJETA);
            setBackground(FONDO_GENERAL);
            setLayout(new BorderLayout(0, 15));
            setBorder(new EmptyBorder(12, 12, 12, 12));
            setPreferredSize(new Dimension(180, 270));

            PanelRedondeado pnlImg = new PanelRedondeado(15, FONDO_IMAGEN);
            pnlImg.setBackground(FONDO_IMAGEN);
            pnlImg.setLayout(new BorderLayout());
            pnlImg.setPreferredSize(new Dimension(0, 130));
            pnlImg.add(new JLabel(imagen, SwingConstants.CENTER), BorderLayout.CENTER);

            JPanel pnlInfo = new JPanel(new BorderLayout());
            pnlInfo.setOpaque(false);

            JPanel pnlTextos = new JPanel();
            pnlTextos.setLayout(new BoxLayout(pnlTextos, BoxLayout.Y_AXIS));
            pnlTextos.setOpaque(false);

            JLabel lblNombre = new JLabel("<html><div style='width: 120px; font-weight: bold;'>" + nombre + "</div></html>");
            lblNombre.setFont(FONT_TEXTO_BOLD);
            JLabel lblStock = new JLabel("Stock: " + stockStr + " uds.");
            lblStock.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblStock.setForeground(COLOR_ACENTO);

            pnlTextos.add(lblNombre);
            pnlTextos.add(Box.createVerticalStrut(4));
            pnlTextos.add(lblStock);

            JPanel pnlBottom = new JPanel(new BorderLayout());
            pnlBottom.setOpaque(false);
            JLabel lblPrecio = new JLabel(precio);
            lblPrecio.setFont(FONT_TEXTO_BOLD);
            lblPrecio.setForeground(COLOR_PRIMARIO);

            btnAgregar = new BotonRedondeado("+", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 38);
            btnAgregar.setPreferredSize(new Dimension(38, 38));
            
            pnlBottom.add(lblPrecio, BorderLayout.WEST);
            pnlBottom.add(btnAgregar, BorderLayout.EAST);

            pnlInfo.add(pnlTextos, BorderLayout.NORTH);
            pnlInfo.add(pnlBottom, BorderLayout.SOUTH);

            add(pnlImg, BorderLayout.NORTH);
            add(pnlInfo, BorderLayout.CENTER);
        }
        public JButton getBtnAgregar() { return btnAgregar; }
    }

    public static class TarjetaCarrito extends PanelRedondeado {
        private JButton btnEliminar, btnMenos, btnMas;
        private JLabel lblCantidad;

        public TarjetaCarrito(String nombre, String precioUnitario, String subtotal, int cantidad) {
            super(15, FONDO_GENERAL);
            setBackground(FONDO_GENERAL);
            
            setLayout(new BorderLayout(5, 10));
            setBorder(new EmptyBorder(15, 15, 15, 15));
            
            Dimension dimSegura = new Dimension(340, 130);
            setPreferredSize(dimSegura);
            setMinimumSize(dimSegura);
            setMaximumSize(new Dimension(400, 130));

            JPanel pnlTop = new JPanel(new BorderLayout());
            pnlTop.setOpaque(false);
            JLabel lblNombre = new JLabel(nombre);
            lblNombre.setFont(FONT_TEXTO_BOLD);
            
            btnEliminar = new JButton(ImagenesUtil.cargar("/Resources/Iconos/Eliminar.png", 16, 16));
            btnEliminar.setContentAreaFilled(false); 
            btnEliminar.setBorderPainted(false);
            btnEliminar.setCursor(new Cursor(Cursor.HAND_CURSOR));
            pnlTop.add(lblNombre, BorderLayout.CENTER); 
            pnlTop.add(btnEliminar, BorderLayout.EAST);

            JLabel lblPrecioU = new JLabel(precioUnitario);
            lblPrecioU.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblPrecioU.setForeground(COLOR_ACENTO);
            lblPrecioU.setBorder(new EmptyBorder(2, 0, 10, 0)); 

            JPanel pnlBottom = new JPanel(new BorderLayout());
            pnlBottom.setOpaque(false);
            
            JPanel pnlControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            pnlControles.setOpaque(false);
            pnlControles.setBorder(BorderFactory.createCompoundBorder(
                    new BordeRedondeado(15, COLOR_ACENTO), 
                    new EmptyBorder(4, 8, 4, 8)
            ));

            btnMenos = new JButton("-"); 
            btnMas = new JButton("+");
            
            Font fontControles = new Font("Segoe UI", Font.BOLD, 18);
            btnMenos.setFont(fontControles);
            btnMas.setFont(fontControles);
            btnMenos.setForeground(COLOR_ACENTO);
            btnMas.setForeground(COLOR_PRIMARIO);

            btnMenos.setContentAreaFilled(false); btnMenos.setBorderPainted(false);
            btnMas.setContentAreaFilled(false); btnMas.setBorderPainted(false);
            btnMenos.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnMas.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            lblCantidad = new JLabel(String.valueOf(cantidad), SwingConstants.CENTER);
            lblCantidad.setFont(FONT_TEXTO_BOLD);
            lblCantidad.setPreferredSize(new Dimension(30, 24));
            
            pnlControles.add(btnMenos); 
            pnlControles.add(lblCantidad); 
            pnlControles.add(btnMas);

            JLabel lblSubtotal = new JLabel(subtotal);
            lblSubtotal.setFont(FONT_TEXTO_BOLD);
            
            pnlBottom.add(pnlControles, BorderLayout.WEST); 
            pnlBottom.add(lblSubtotal, BorderLayout.EAST);

            add(pnlTop, BorderLayout.NORTH); 
            add(lblPrecioU, BorderLayout.CENTER); 
            add(pnlBottom, BorderLayout.SOUTH);
        }
        public JButton getBtnEliminar() { return btnEliminar; }
        public JButton getBtnMenos() { return btnMenos; }
        public JButton getBtnMas() { return btnMas; }
        public JLabel getLblCantidad() { return lblCantidad; }
    }

    public static class BordeRedondeado extends AbstractBorder {
        private int radio; private Color color;
        public BordeRedondeado(int radio, Color color) { this.radio = radio; this.color = color; }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.drawRoundRect(x, y, width - 1, height - 1, radio, radio);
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
            setForeground(textoColor);
            setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Dibujar fondo dejando margen para el borde
            g2.setColor(getModel().isPressed() ? fondo.darker() : fondo);
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radio, radio);

            // Centrado manual del signo "+" para que sea perfecto
            if (getText().equals("+")) {
                g2.setColor(getForeground());
                g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth("+")) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent() - 2; 
                g2.drawString("+", x, y);
            } else {
                super.paintComponent(g);
            }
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
        private int arco; private Color colorBorde;
        public PanelRedondeado(int arco, Color colorBorde) { this.arco = arco; this.colorBorde = colorBorde; setOpaque(false); }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground()); g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arco, arco);
            g2.setColor(colorBorde); g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arco, arco);
            g2.dispose();
        }
    }

    // =========================================================================
    // GENERADOR DE DIÁLOGO EMERGENTE ESTÉTICO PARA CONFIRMAR COMPRA
    // =========================================================================
    public static boolean mostrarConfirmacionVenta(Frame parent, String totalVenta) {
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

        // Ajuste aplicado: SwingConstants.CENTER
        JLabel lblTitulo = new JLabel("¿Confirmar Venta?", SwingConstants.CENTER);
        lblTitulo.setFont(FONT_TITULO);
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        String textoMensaje = "<html><div style='text-align: center; color: #666666;'>" +
                "Estás a punto de procesar la venta<br>y actualizar el inventario.</div></html>";
        // Ajuste aplicado: SwingConstants.CENTER
        JLabel lblMensaje = new JLabel(textoMensaje, SwingConstants.CENTER);
        lblMensaje.setFont(FONT_TEXTO);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Ajuste aplicado: SwingConstants.CENTER
        JLabel lblMonto = new JLabel("Total: " + totalVenta, SwingConstants.CENTER);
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
        BotonRedondeado btnConfirmar = new BotonRedondeado("SÍ, CONFIRMAR", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 20);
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