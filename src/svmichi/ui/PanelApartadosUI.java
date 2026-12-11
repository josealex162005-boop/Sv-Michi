package svmichi.ui;

import svmichi.model.Usuario;
import svmichi.controladores.ImagenesUtil;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Vista para la Gestión de Apartados.
 * Sigue estrictamente el diseño del mockup, con colores y tipografías corporativas.
 * Los datos se cargan dinámicamente desde el ControladorApartados.
 */
public class PanelApartadosUI extends JPanel {

    // Paleta de colores ESTRICTA
    public static final Color COLOR_PRIMARIO = Color.decode("#FF5EB1");   
    public static final Color COLOR_SECUNDARIO = Color.decode("#FFD1E8"); 
    public static final Color COLOR_ACENTO = Color.decode("#BDBCBC");     
    public static final Color COLOR_TEXTO = Color.decode("#333333");      
    public static final Color FONDO_GENERAL = Color.decode("#FFFFFF");    
    public static final Color ROJO_VENCIDO = Color.decode("#E74C3C");     
    public static final Color VERDE_NUEVO = new Color(40, 167, 69);       
    public static final Color BORDE_GRIS = new Color(225, 225, 225);      

    // Tipografías
    public static final Font FONT_TITULO_PANEL = new Font("Verdana", Font.BOLD, 26);
    public static final Font FONT_SUBTITULO = new Font("Verdana", Font.BOLD, 16);
    public static final Font FONT_TEXTO = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_TEXTO_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BOTON = new Font("Segoe UI", Font.BOLD, 14);

    // Componentes expuestos (Izquierda)
    private JTextField txtBuscador;
    private JComboBox<String> cmbEstado;
    private JPanel pnlListaApartados;
    private JButton btnNuevoApartado;

    // Componentes expuestos (Derecha - Detalles)
    private JLabel lblDetalleNombre, lblDetalleFolioFecha;
    private JLabel lblDetalleProducto, lblDetallePrecioUnitario, lblDetalleSumaProd;
    private JLabel lblTotal, lblPagoInicial, lblMontoRestante;
    private JButton btnLiquidarDeuda, btnEditarApartado;

    public PanelApartadosUI(Usuario usuarioLogueado) {
        setLayout(new BorderLayout(25, 20));
        setBackground(COLOR_SECUNDARIO); 
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. Cabecera
        add(crearCabecera(usuarioLogueado), BorderLayout.NORTH);

        // 2. Contenedor Principal
        JPanel pnlSplit = new JPanel(new BorderLayout(25, 0));
        pnlSplit.setOpaque(false);
        
        pnlSplit.add(crearPanelIzquierdo(), BorderLayout.CENTER);
        pnlSplit.add(crearPanelDerecho(), BorderLayout.EAST);

        add(pnlSplit, BorderLayout.CENTER);
    }

    private JPanel crearCabecera(Usuario usuario) {
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        pnlCabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Gestión de Apartados");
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

    private JPanel crearPanelIzquierdo() {
        PanelRedondeado pnlIzquierdo = new PanelRedondeado(25, FONDO_GENERAL);
        pnlIzquierdo.setBackground(FONDO_GENERAL);
        pnlIzquierdo.setLayout(new BorderLayout(0, 20));
        pnlIzquierdo.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel pnlFiltros = new JPanel(new BorderLayout(15, 0));
        pnlFiltros.setOpaque(false);

        JPanel pnlBuscador = new JPanel(new BorderLayout(10, 0));
        pnlBuscador.setBackground(FONDO_GENERAL);
        pnlBuscador.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(15, COLOR_ACENTO),
                new EmptyBorder(8, 15, 8, 15)
        ));

        JLabel lblIconoLupa = new JLabel();
        lblIconoLupa.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Lupa.png", 20, 20));

        txtBuscador = new JTextField();
        txtBuscador.setFont(FONT_TEXTO);
        txtBuscador.setForeground(COLOR_TEXTO);
        txtBuscador.setBorder(null);

        pnlBuscador.add(lblIconoLupa, BorderLayout.WEST);
        pnlBuscador.add(txtBuscador, BorderLayout.CENTER);

        // CORRECCIÓN AQUÍ: Se usa cmbEstado y se eliminó la referencia inexistente a cmbCategoria
        cmbEstado = new JComboBox<>(new String[]{"Pendiente", "Liquidado"});
        cmbEstado.setFont(FONT_TEXTO);
        cmbEstado.setBackground(FONDO_GENERAL);
        cmbEstado.setBorder(new BordeRedondeado(10, COLOR_ACENTO));
        cmbEstado.setPreferredSize(new Dimension(130, 40));

        pnlFiltros.add(pnlBuscador, BorderLayout.CENTER);
        pnlFiltros.add(cmbEstado, BorderLayout.EAST);

        pnlListaApartados = new JPanel();
        pnlListaApartados.setLayout(new BoxLayout(pnlListaApartados, BoxLayout.Y_AXIS));
        pnlListaApartados.setOpaque(false);

        JPanel pnlWrapperGrid = new JPanel(new BorderLayout());
        pnlWrapperGrid.setOpaque(false);
        pnlWrapperGrid.add(pnlListaApartados, BorderLayout.NORTH);

        JScrollPane scrollApartados = new JScrollPane(pnlWrapperGrid);
        scrollApartados.setBorder(null);
        scrollApartados.setOpaque(false);
        scrollApartados.getViewport().setOpaque(false);
        scrollApartados.getVerticalScrollBar().setUnitIncrement(16);
        scrollApartados.getVerticalScrollBar().setPreferredSize(new Dimension(5, 0)); 

        JPanel pnlBottom = new JPanel(new BorderLayout());
        pnlBottom.setOpaque(false);
        pnlBottom.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        btnNuevoApartado = new BotonRedondeado("NUEVO APARTADO", VERDE_NUEVO, VERDE_NUEVO, FONDO_GENERAL, 20);
        btnNuevoApartado.setPreferredSize(new Dimension(0, 45));
        btnNuevoApartado.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Agregar.png", 20, 20));
        btnNuevoApartado.setIconTextGap(10);
        pnlBottom.add(btnNuevoApartado, BorderLayout.CENTER);

        pnlIzquierdo.add(pnlFiltros, BorderLayout.NORTH);
        pnlIzquierdo.add(scrollApartados, BorderLayout.CENTER);
        pnlIzquierdo.add(pnlBottom, BorderLayout.SOUTH);

        return pnlIzquierdo;
    }

    private JPanel crearPanelDerecho() {
        JPanel pnlDerecho = new JPanel(new BorderLayout(0, 15));
        pnlDerecho.setOpaque(false);
        pnlDerecho.setPreferredSize(new Dimension(380, 0));

        JLabel lblTituloSeccion = new JLabel("Detalle del Apartado");
        lblTituloSeccion.setFont(FONT_SUBTITULO);
        lblTituloSeccion.setForeground(COLOR_TEXTO);
        
        JPanel pnlContenido = new JPanel();
        pnlContenido.setLayout(new BoxLayout(pnlContenido, BoxLayout.Y_AXIS));
        pnlContenido.setOpaque(false);

        // Tarjeta 1: Cliente
        PanelRedondeado cardCliente = new PanelRedondeado(15, FONDO_GENERAL);
        cardCliente.setBackground(FONDO_GENERAL);
        cardCliente.setLayout(new GridBagLayout()); 
        cardCliente.setBorder(new EmptyBorder(0, 20, 0, 20)); 
        
        Dimension dimCardCliente = new Dimension(400, 95);
        cardCliente.setPreferredSize(dimCardCliente);
        cardCliente.setMinimumSize(dimCardCliente);
        cardCliente.setMaximumSize(dimCardCliente);
        
        lblDetalleNombre = new JLabel("Seleccione un apartado");
        lblDetalleNombre.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblDetalleNombre.setForeground(COLOR_TEXTO);
        
        lblDetalleFolioFecha = new JLabel("Folio: --  •  --/--/----");
        lblDetalleFolioFecha.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDetalleFolioFecha.setForeground(COLOR_ACENTO.darker());
        
        GridBagConstraints gbcC = new GridBagConstraints();
        gbcC.gridx = 0; gbcC.gridy = 0; 
        gbcC.anchor = GridBagConstraints.WEST; 
        gbcC.weightx = 1.0; 
        cardCliente.add(lblDetalleNombre, gbcC);
        gbcC.gridy = 1; 
        gbcC.insets = new Insets(5, 0, 0, 0);
        cardCliente.add(lblDetalleFolioFecha, gbcC);

        // Tarjeta 2: Producto
        PanelRedondeado cardProducto = new PanelRedondeado(15, FONDO_GENERAL);
        cardProducto.setBackground(FONDO_GENERAL);
        cardProducto.setLayout(new BorderLayout());
        cardProducto.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        Dimension dimCardProd = new Dimension(400, 85);
        cardProducto.setPreferredSize(dimCardProd);
        cardProducto.setMinimumSize(dimCardProd);
        cardProducto.setMaximumSize(dimCardProd);
        
        JPanel pnlProdText = new JPanel();
        pnlProdText.setLayout(new BoxLayout(pnlProdText, BoxLayout.Y_AXIS));
        pnlProdText.setOpaque(false);
        
        lblDetalleProducto = new JLabel("---");
        lblDetalleProducto.setFont(FONT_TEXTO_BOLD);
        lblDetallePrecioUnitario = new JLabel("$0.00 c/u");
        lblDetallePrecioUnitario.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDetallePrecioUnitario.setForeground(COLOR_ACENTO.darker());
        
        pnlProdText.add(lblDetalleProducto);
        pnlProdText.add(lblDetallePrecioUnitario);

        lblDetalleSumaProd = new JLabel("$0.00");
        lblDetalleSumaProd.setFont(FONT_TEXTO_BOLD);
        
        cardProducto.add(pnlProdText, BorderLayout.WEST);
        cardProducto.add(lblDetalleSumaProd, BorderLayout.EAST);

        // Tarjeta 3: Totales
        PanelRedondeado cardTotales = new PanelRedondeado(20, FONDO_GENERAL);
        cardTotales.setBackground(FONDO_GENERAL);
        cardTotales.setLayout(new BoxLayout(cardTotales, BoxLayout.Y_AXIS));
        cardTotales.setBorder(new EmptyBorder(25, 25, 25, 25)); 
        
        Dimension dimCardTotales = new Dimension(400, 220); 
        cardTotales.setPreferredSize(dimCardTotales);
        cardTotales.setMinimumSize(dimCardTotales);
        cardTotales.setMaximumSize(dimCardTotales);
        
        JPanel pnlRowTotal = crearFilaDetalle("Total:", lblTotal = new JLabel("$0.00"), FONT_TEXTO, FONT_TEXTO_BOLD);
        JPanel pnlRowAnticipo = crearFilaDetalle("Pago Inicial (25%):", lblPagoInicial = new JLabel("$0.00"), FONT_TEXTO, FONT_TEXTO_BOLD);
        
        cardTotales.add(pnlRowTotal);
        cardTotales.add(Box.createVerticalStrut(15));
        cardTotales.add(pnlRowAnticipo);
        cardTotales.add(Box.createVerticalGlue()); 
        
        JLabel lblTituloRestante = new JLabel("Monto Restante");
        lblTituloRestante.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTituloRestante.setForeground(COLOR_ACENTO.darker());
        lblTituloRestante.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblMontoRestante = new JLabel("$0.00");
        lblMontoRestante.setFont(new Font("Verdana", Font.BOLD, 42)); 
        lblMontoRestante.setForeground(VERDE_NUEVO);
        lblMontoRestante.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardTotales.add(lblTituloRestante);
        cardTotales.add(Box.createVerticalStrut(5));
        cardTotales.add(lblMontoRestante);

        pnlContenido.add(cardCliente);
        pnlContenido.add(Box.createVerticalStrut(15));
        pnlContenido.add(cardProducto);
        pnlContenido.add(Box.createVerticalStrut(15));
        pnlContenido.add(cardTotales);

        JPanel pnlBotones = new JPanel(new GridLayout(2, 1, 0, 15));
        pnlBotones.setOpaque(false);
        pnlBotones.setBorder(new EmptyBorder(10, 0, 0, 0));

        btnLiquidarDeuda = new BotonRedondeado("LIQUIDAR DEUDA", COLOR_PRIMARIO, COLOR_PRIMARIO, FONDO_GENERAL, 20);
        btnLiquidarDeuda.setPreferredSize(new Dimension(0, 50));
        btnLiquidarDeuda.setIcon(ImagenesUtil.cargar("/Resources/Iconos/Liquidar.png", 22, 22)); 
        btnLiquidarDeuda.setIconTextGap(10);

        btnEditarApartado = new BotonRedondeado("EDITAR APARTADO", FONDO_GENERAL, COLOR_ACENTO, COLOR_TEXTO, 20);
        btnEditarApartado.setPreferredSize(new Dimension(0, 50));
        btnEditarApartado.setIcon(ImagenesUtil.cargar("/Resources/Iconos/EditarDark.png", 22, 22)); 
        btnEditarApartado.setIconTextGap(10);

        pnlBotones.add(btnLiquidarDeuda);
        pnlBotones.add(btnEditarApartado);

        pnlDerecho.add(lblTituloSeccion, BorderLayout.NORTH);
        pnlDerecho.add(pnlContenido, BorderLayout.CENTER);
        pnlDerecho.add(pnlBotones, BorderLayout.SOUTH);

        return pnlDerecho;
    }

    private JPanel crearFilaDetalle(String etiqueta, JLabel lblValorRef, Font fLabel, Font fValor) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setOpaque(false);
        JLabel lblE = new JLabel(etiqueta);
        lblE.setFont(fLabel);
        lblE.setForeground(COLOR_TEXTO);
        lblValorRef.setFont(fValor);
        lblValorRef.setForeground(COLOR_TEXTO);
        pnl.add(lblE, BorderLayout.WEST);
        pnl.add(lblValorRef, BorderLayout.EAST);
        return pnl;
    }

    // --- GETTERS ---
    public JTextField getTxtBuscador() { return txtBuscador; }
    public JComboBox<String> getCmbEstado() { return cmbEstado; }
    public JPanel getPnlListaApartados() { return pnlListaApartados; }
    public JButton getBtnNuevoApartado() { return btnNuevoApartado; }
    
    public JButton getBtnLiquidarDeuda() { return btnLiquidarDeuda; }
    public JButton getBtnEditarApartado() { return btnEditarApartado; }
    
    public JLabel getLblDetalleNombre() { return lblDetalleNombre; }
    public JLabel getLblDetalleFolioFecha() { return lblDetalleFolioFecha; }
    public JLabel getLblDetalleProducto() { return lblDetalleProducto; }
    public JLabel getLblDetallePrecioUnitario() { return lblDetallePrecioUnitario; }
    public JLabel getLblDetalleSumaProd() { return lblDetalleSumaProd; }
    public JLabel getLblTotal() { return lblTotal; }
    public JLabel getLblPagoInicial() { return lblPagoInicial; }
    public JLabel getLblMontoRestante() { return lblMontoRestante; }

    // =========================================================================
    // CLASES INTERNAS (ESTILOS)
    // =========================================================================

    public static class TarjetaApartadoLista extends PanelRedondeado {
        public TarjetaApartadoLista(String folio, String fecha, String cliente, String producto, String total, String restante, String estado) {
            super(15, BORDE_GRIS); 
            setBackground(FONDO_GENERAL);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(15, 20, 15, 20)); 
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 175)); 
            setPreferredSize(new Dimension(0, 175));

            JPanel pnlContenido = new JPanel();
            pnlContenido.setLayout(new BoxLayout(pnlContenido, BoxLayout.Y_AXIS));
            pnlContenido.setOpaque(false);

            JPanel pnlTop = new JPanel(new BorderLayout());
            pnlTop.setOpaque(false);
            JLabel lblMeta = new JLabel("Folio: #" + folio + "    Fecha: " + fecha);
            lblMeta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblMeta.setForeground(COLOR_ACENTO);
            JLabel lblArrow = new JLabel(">");
            lblArrow.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            lblArrow.setForeground(COLOR_ACENTO);
            pnlTop.add(lblMeta, BorderLayout.WEST);
            pnlTop.add(lblArrow, BorderLayout.EAST);

            JPanel pnlMiddle = new JPanel();
            pnlMiddle.setLayout(new BoxLayout(pnlMiddle, BoxLayout.Y_AXIS));
            pnlMiddle.setOpaque(false);
            
            JLabel lblCliente = new JLabel(cliente);
            lblCliente.setFont(new Font("Segoe UI", Font.BOLD, 17)); 
            lblCliente.setAlignmentX(Component.LEFT_ALIGNMENT); 
            
            JLabel lblProd = new JLabel(producto);
            lblProd.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblProd.setForeground(COLOR_ACENTO.darker());
            lblProd.setAlignmentX(Component.LEFT_ALIGNMENT); 
            
            pnlMiddle.add(lblCliente);
            pnlMiddle.add(Box.createVerticalStrut(4));
            pnlMiddle.add(lblProd);

            JSeparator separador = new JSeparator();
            separador.setForeground(new Color(235, 235, 235));
            separador.setAlignmentX(Component.LEFT_ALIGNMENT); 

            JPanel pnlBottom = new JPanel(new BorderLayout());
            pnlBottom.setOpaque(false);
            pnlBottom.setAlignmentX(Component.LEFT_ALIGNMENT); 
            
            JPanel pnlPrecios = new JPanel(new GridLayout(2, 2, 20, 2));
            pnlPrecios.setOpaque(false);
            JLabel lTotal = new JLabel("Precio total");
            lTotal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lTotal.setForeground(COLOR_ACENTO);
            JLabel lRestante = new JLabel("Restante");
            lRestante.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lRestante.setForeground(COLOR_ACENTO);
            JLabel vTotal = new JLabel(total);
            vTotal.setFont(new Font("Segoe UI", Font.BOLD, 15));
            boolean isLiquidado = estado.equalsIgnoreCase("Liquidado");
            JLabel vRestante = new JLabel(restante);
            vRestante.setFont(new Font("Segoe UI", Font.BOLD, 15));
            vRestante.setForeground(isLiquidado ? VERDE_NUEVO : ROJO_VENCIDO); 
            pnlPrecios.add(lTotal); pnlPrecios.add(lRestante);
            pnlPrecios.add(vTotal); pnlPrecios.add(vRestante);

            JPanel pnlContenedorPildora = new JPanel(new GridBagLayout());
            pnlContenedorPildora.setOpaque(false);
            pnlContenedorPildora.add(new PildoraLabel(estado, isLiquidado ? VERDE_NUEVO : ROJO_VENCIDO));

            pnlBottom.add(pnlPrecios, BorderLayout.WEST);
            pnlBottom.add(pnlContenedorPildora, BorderLayout.EAST);

            pnlTop.setAlignmentX(Component.LEFT_ALIGNMENT);
            pnlMiddle.setAlignmentX(Component.LEFT_ALIGNMENT);
            separador.setAlignmentX(Component.LEFT_ALIGNMENT);
            pnlBottom.setAlignmentX(Component.LEFT_ALIGNMENT);

            pnlContenido.add(pnlTop);
            pnlContenido.add(Box.createVerticalStrut(8));
            pnlContenido.add(pnlMiddle);
            pnlContenido.add(Box.createVerticalStrut(10));
            pnlContenido.add(separador);
            pnlContenido.add(Box.createVerticalStrut(10));
            pnlContenido.add(pnlBottom);

            add(pnlContenido, BorderLayout.CENTER);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
    }

    public static class BordeRedondeado extends AbstractBorder {
        private int radio; private Color color;
        public BordeRedondeado(int radio, Color color) { this.radio = radio; this.color = color; }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, width - 1, height - 1, radio, radio);
            g2.dispose();
        }
    }

    public static class BotonRedondeado extends JButton {
        private Color fondo, borde; private int radio;
        public BotonRedondeado(String t, Color f, Color b, Color tc, int radio) {
            super(t); this.fondo = f; this.borde = b; this.radio = radio;
            setFont(FONT_BOTON); setForeground(tc);
            setFocusPainted(false); setContentAreaFilled(false); setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? fondo.darker() : fondo);
            g2.fillRoundRect(1, 1, getWidth()-3, getHeight()-3, radio, radio);
            super.paintComponent(g); g2.dispose();
        }
        @Override
        protected void paintBorder(Graphics g) {
            if (borde != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(borde); g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, radio, radio);
                g2.dispose();
            }
        }
    }

    public static class PanelRedondeado extends JPanel {
        private int arco; private Color colorBorde;
        public PanelRedondeado(int a, Color b) { this.arco = a; this.colorBorde = b; setOpaque(false); }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground()); g2.fillRoundRect(1, 1, getWidth()-3, getHeight()-3, arco, arco);
            if(colorBorde != getBackground()) {
                g2.setColor(colorBorde); g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, arco, arco);
            }
            super.paintComponent(g); g2.dispose();
        }
    }

    private static class PildoraLabel extends JLabel {
        private Color bg;
        public PildoraLabel(String text, Color bg) {
            super(text, SwingConstants.CENTER); this.bg = bg;
            setFont(new Font("Segoe UI", Font.BOLD, 12)); setForeground(FONDO_GENERAL);
            setPreferredSize(new Dimension(95, 30)); setOpaque(false); 
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg); g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 28, 28); 
            super.paintComponent(g); g2.dispose();
        }
    }
}