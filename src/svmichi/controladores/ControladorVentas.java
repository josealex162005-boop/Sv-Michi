package svmichi.controladores;

import svmichi.logica.ProductoServicio;
import svmichi.logica.ServicioVenta;
import svmichi.model.DetalleVenta;
import svmichi.model.Producto;
import svmichi.model.Usuario;
import svmichi.model.Venta;
import svmichi.ui.PanelVentasUI;
import svmichi.ui.PanelVentasUI.TarjetaProducto;
import svmichi.ui.PanelVentasUI.TarjetaCarrito;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controlador para el Punto de Venta (POS) de SV-Michi.
 * Gestiona la interactividad del catálogo, el carrito de compras dinámico,
 * el cálculo de impuestos/cambio y la persistencia de transacciones comerciales.
 */
public class ControladorVentas {

    private final PanelVentasUI vista;
    private final ProductoServicio prodServicio;
    private final ServicioVenta ventaServicio;
    private final Usuario cajeroLogueado;

    // Carrito de compras indexado por ID de producto para acceso rápido
    private final Map<Integer, DetalleVenta> carrito = new HashMap<>();
    private List<Producto> listaCompletaProductos = new ArrayList<>();

    /**
     * Inicializa el entorno de ventas y carga el catálogo inicial.
     * 
     * @param vista El panel principal de ventas.
     * @param usuario El cajero responsable de la sesión actual.
     */
    public ControladorVentas(PanelVentasUI vista, Usuario usuario) {
        this.vista = vista;
        this.cajeroLogueado = usuario;
        this.prodServicio = new ProductoServicio();
        this.ventaServicio = new ServicioVenta();

        initEvents();
        cargarCatalogo();
        configurarAutoRefresco();
    }

    /**
     * Configura los eventos de búsqueda, entrada de efectivo y confirmación.
     */
    private void initEvents() {
        // Búsqueda incremental por nombre
        vista.getTxtBuscador().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrarPorNombre(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrarPorNombre(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrarPorNombre(); }
        });

        // Cálculo dinámico de cambio mientras el cajero escribe el monto
        vista.getTxtEfectivo().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { calcularCambioUI(); }
            @Override public void removeUpdate(DocumentEvent e) { calcularCambioUI(); }
            @Override public void changedUpdate(DocumentEvent e) { calcularCambioUI(); }
        });

        vista.getBtnConfirmarCompra().addActionListener(e -> finalizarVenta());
    }

    /**
     * Asegura que el catálogo muestre el stock actualizado cada vez que se visualiza el panel.
     */
    private void configurarAutoRefresco() {
        vista.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarCatalogo();
            }
        });
    }

    /**
     * Recupera el inventario de la base de datos y renderiza las tarjetas de productos.
     */
    public void cargarCatalogo() {
        try {
            listaCompletaProductos = prodServicio.obtenerInventario();
            renderizarProductos(listaCompletaProductos);
        } catch (Exception e) {
            // Manejo silencioso en carga inicial
        }
    }

    /**
     * Filtra la lista de productos en memoria basándose en el texto del buscador.
     */
    private void filtrarPorNombre() {
        String query = vista.getTxtBuscador().getText().toLowerCase().trim();
        List<Producto> filtrados = listaCompletaProductos.stream()
                .filter(p -> p.getNombreProducto().toLowerCase().contains(query))
                .collect(Collectors.toList());
        renderizarProductos(filtrados);
    }

    /**
     * Crea dinámicamente las tarjetas visuales para el catálogo.
     */
    private void renderizarProductos(List<Producto> productos) {
        vista.getPnlGridProductos().removeAll();
        for (Producto p : productos) {
            if (p.getStock() <= 0) continue; // No mostrar productos agotados

            TarjetaProducto tarjeta = new TarjetaProducto(
                    p.getNombreProducto(),
                    String.valueOf(p.getStock()),
                    "$" + String.format("%.2f", p.getPrecioUnitario()),
                    cargarImagenProducto(p.getRutaImagen())
            );

            tarjeta.getBtnAgregar().addActionListener(e -> añadirAlCarrito(p));
            vista.getPnlGridProductos().add(tarjeta);
        }
        actualizarUI();
    }

    /**
     * Agrega una unidad de un producto al carrito o notifica si ya existe.
     */
    private void añadirAlCarrito(Producto p) {
        if (carrito.containsKey(p.getIdProducto())) {
            JOptionPane.showMessageDialog(vista, "El producto ya está en el carrito.");
            return;
        }

        DetalleVenta nuevoDetalle = new DetalleVenta();
        nuevoDetalle.setProducto(p);
        nuevoDetalle.setCantidad(1);
        nuevoDetalle.setPrecioVenta(p.getPrecioUnitario());

        carrito.put(p.getIdProducto(), nuevoDetalle);
        actualizarCarritoUI();
    }

    /**
     * Actualiza el panel lateral con los elementos del carrito y recalcula el total.
     */
    private void actualizarCarritoUI() {
        vista.getPnlContenedorCarrito().removeAll();
        List<DetalleVenta> listaCarrito = new ArrayList<>(carrito.values());
        double total = ventaServicio.calcularTotalCarrito(listaCarrito);

        for (DetalleVenta detalle : listaCarrito) {
            Producto p = detalle.getProducto();
            TarjetaCarrito tCarrito = new TarjetaCarrito(
                    p.getNombreProducto(),
                    "$" + String.format("%.2f", p.getPrecioUnitario()),
                    "$" + String.format("%.2f", detalle.getCantidad() * p.getPrecioUnitario()),
                    detalle.getCantidad()
            );

            tCarrito.getBtnMas().addActionListener(e -> modificarCantidad(p.getIdProducto(), 1));
            tCarrito.getBtnMenos().addActionListener(e -> modificarCantidad(p.getIdProducto(), -1));
            tCarrito.getBtnEliminar().addActionListener(e -> {
                carrito.remove(p.getIdProducto());
                actualizarCarritoUI();
            });

            vista.getPnlContenedorCarrito().add(tCarrito);
            vista.getPnlContenedorCarrito().add(Box.createVerticalStrut(10));
        }

        vista.getLblTotalPagar().setText("$" + String.format("%.2f", total));
        calcularCambioUI();
        actualizarUI();
    }

    /**
     * Incrementa o decrementa la cantidad de un artículo validando el stock disponible.
     */
    private void modificarCantidad(int idProducto, int cambio) {
        DetalleVenta detalle = carrito.get(idProducto);
        int nuevaCant = detalle.getCantidad() + cambio;

        if (nuevaCant <= 0) {
            carrito.remove(idProducto);
        } else if (nuevaCant > detalle.getProducto().getStock()) {
            JOptionPane.showMessageDialog(vista, "No hay suficiente stock disponible para este incremento.");
        } else {
            detalle.setCantidad(nuevaCant);
        }
        actualizarCarritoUI();
    }

    /**
     * RF-10: Ejecuta la persistencia de la venta tras la confirmación visual del cajero.
     */
    private void finalizarVenta() {
        try {
            if (carrito.isEmpty()) throw new Exception("El carrito está vacío.");

            double efectivo = Double.parseDouble(vista.getTxtEfectivo().getText().trim());
            String totalStr = vista.getLblTotalPagar().getText();
            double total = Double.parseDouble(totalStr.replace("$", ""));

            if (efectivo < total) throw new Exception("El efectivo es insuficiente.");

            Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(vista);
            if (PanelVentasUI.mostrarConfirmacionVenta(parentFrame, totalStr)) {
                Venta venta = new Venta();
                venta.setUsuario(cajeroLogueado);
                venta.setMontoTotal(total);
                venta.setEfectivoRecibido(efectivo);

                if (ventaServicio.realizarVenta(venta, new ArrayList<>(carrito.values()))) {
                    JOptionPane.showMessageDialog(vista, "<html><b>¡Venta Exitosa!</b><br>Cambio a entregar: $" 
                            + String.format("%.2f", venta.getCambioDado()) + "</html>", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    
                    carrito.clear();
                    vista.getTxtEfectivo().setText("");
                    actualizarCarritoUI();
                    cargarCatalogo(); // Sincroniza el nuevo stock tras la venta
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(vista, "Ingrese un monto de efectivo válido.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, e.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Actualiza las etiquetas de cambio con feedback cromático (Verde/Rojo).
     */
    private void calcularCambioUI() {
        try {
            String txtEfectivo = vista.getTxtEfectivo().getText().trim();
            if (txtEfectivo.isEmpty()) {
                vista.getTxtCambio().setText("$0.00");
                return;
            }

            double total = Double.parseDouble(vista.getLblTotalPagar().getText().replace("$", ""));
            double efectivo = Double.parseDouble(txtEfectivo);

            if (efectivo < total) {
                vista.getTxtCambio().setText("Insuficiente");
                vista.getTxtCambio().setForeground(PanelVentasUI.COLOR_ERROR);
            } else {
                vista.getTxtCambio().setText("$" + String.format("%.2f", efectivo - total));
                vista.getTxtCambio().setForeground(PanelVentasUI.VERDE_EXITO);
            }
        } catch (Exception e) {
            vista.getTxtCambio().setText("Inválido");
        }
    }

    private void actualizarUI() {
        vista.revalidate();
        vista.repaint();
    }

    /**
     * Gestiona la carga de imágenes escaladas con fallback a un placeholder corporativo.
     */
    private ImageIcon cargarImagenProducto(String path) {
        ImageIcon icono = ImagenesUtil.cargar("/Resources/Productos/" + path, 100, 100);
        if (icono == null && path != null) {
            File f = new File(path);
            if (f.exists()) {
                Image img = new ImageIcon(path).getImage().getScaledInstance(130, 130, Image.SCALE_SMOOTH);
                icono = new ImageIcon(img);
            }
        }
        return (icono != null) ? icono : ImagenesUtil.cargar("/Resources/Iconos/CajaPlaceholder.png", 80, 80);
    }
}