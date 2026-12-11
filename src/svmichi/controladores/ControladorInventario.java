package svmichi.controladores;

import svmichi.logica.ProductoServicio;
import svmichi.model.Producto;
import svmichi.model.Categoria;
import svmichi.model.Usuario;
import svmichi.ui.PanelInventarioUI;
import svmichi.ui.BotonesInventarioUI;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador final para la Gestión de Inventario de SV-Michi.
 * Implementa el mantenimiento completo de productos (CRUD), filtrado dinámico 
 * y sincronización automática de stock mediante eventos de componente.
 * 
 * @author Johan Campos
 * @version 1.3
 */
public class ControladorInventario {

    private final PanelInventarioUI vista;
    private final ProductoServicio servicio;
    private final Usuario adminLogueado;
    private String rutaImagenSeleccionada = "default.png";
    private List<Producto> listaCompleta;

    /**
     * Inicializa el controlador, configura los eventos de la tabla y 
     * activa el sistema de auto-refresco de datos.
     * 
     * @param vista El panel de la interfaz de inventario.
     * @param adminLogueado El administrador que realiza las operaciones.
     */
    public ControladorInventario(PanelInventarioUI vista, Usuario adminLogueado) {
        this.vista = vista;
        this.adminLogueado = adminLogueado;
        this.servicio = new ProductoServicio();

        initEvents();
        cargarTabla();
        configurarAutoRefresco();
    }

    /**
     * Configura los escuchadores para el buscador, filtros y botones de acción.
     */
    private void initEvents() {
        // 1. Buscador en tiempo real mediante DocumentListener
        vista.getTxtBuscador().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });

        // 2. Filtrado por selección de categoría
        vista.getCmbFiltroCategoria().addActionListener(e -> aplicarFiltros());

        // 3. Acciones de mantenimiento
        vista.getBtnAgregar().addActionListener(e -> prepararRegistro());
        vista.getBtnEditar().addActionListener(e -> prepararEdicion());
        vista.getBtnEliminar().addActionListener(e -> prepararEliminacion());
    }

    /**
     * SOLUCIÓN DE SINCRONIZACIÓN:
     * Detecta cuando el panel gana foco visual para recargar el stock desde la BD.
     * Vital tras realizar ventas o apartados que afectan el inventario.
     */
    private void configurarAutoRefresco() {
        vista.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarTabla();
            }
        });
    }

    /**
     * Aplica los filtros combinados de texto y categoría sobre la lista maestra.
     */
    private void aplicarFiltros() {
        if (listaCompleta == null) return;
        
        String texto = vista.getTxtBuscador().getText().toLowerCase().trim();
        String categoria = vista.getCmbFiltroCategoria().getSelectedItem().toString();

        List<Producto> filtrados = listaCompleta.stream()
            .filter(p -> p.getNombreProducto().toLowerCase().contains(texto))
            .filter(p -> categoria.equalsIgnoreCase("Todas") || p.getCategoria().getNombreCategoria().equalsIgnoreCase(categoria))
            .collect(Collectors.toList());

        actualizarTablaUI(filtrados);
    }

    /**
     * Prepara y muestra el diálogo para registrar un nuevo producto.
     */
    private void prepararRegistro() {
        BotonesInventarioUI popup = new BotonesInventarioUI((Frame) SwingUtilities.getWindowAncestor(vista));
        popup.setModoEdicion(false);
        rutaImagenSeleccionada = "default.png";

        popup.getBtnSeleccionarArchivo().addActionListener(e -> seleccionarImagen(popup));
        popup.getBtnGuardar().addActionListener(e -> {
            try {
                String nombre = popup.getTxtNombre().getText().trim();
                validarCamposUI(popup);
                validarNombreDuplicado(nombre, -1);

                Producto nuevo = new Producto();
                nuevo.setNombreProducto(nombre);
                String nombreCat = popup.getCmbCategoria().getSelectedItem().toString();
                nuevo.setCategoria(new Categoria(obtenerIdCategoriaMaestra(nombreCat), nombreCat));
                nuevo.setPrecioUnitario(Double.parseDouble(popup.getTxtPrecio().getText().trim()));
                nuevo.setStock(Integer.parseInt(popup.getTxtStock().getText().trim()));
                nuevo.setRutaImagen(rutaImagenSeleccionada);

                if (servicio.agregarProducto(nuevo)) {
                    JOptionPane.showMessageDialog(popup, "¡Producto agregado con éxito!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    popup.dispose();
                    cargarTabla();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(popup, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
            }
        });
        popup.setVisible(true);
    }

    /**
     * Prepara la edición del producto seleccionado en la tabla.
     */
    private void prepararEdicion() {
        int fila = vista.getTablaInventario().getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Seleccione un producto para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idProducto = (int) vista.getTablaInventario().getValueAt(fila, 0);
        Producto pEditar = listaCompleta.stream().filter(p -> p.getIdProducto() == idProducto).findFirst().orElse(null);

        if (pEditar == null) return;

        BotonesInventarioUI popup = new BotonesInventarioUI((Frame) SwingUtilities.getWindowAncestor(vista));
        popup.setModoEdicion(true);
        popup.getTxtNombre().setText(pEditar.getNombreProducto());
        popup.getCmbCategoria().setSelectedItem(pEditar.getCategoria().getNombreCategoria());
        popup.getTxtPrecio().setText(String.valueOf(pEditar.getPrecioUnitario()));
        popup.getTxtStock().setText(String.valueOf(pEditar.getStock()));
        rutaImagenSeleccionada = pEditar.getRutaImagen();
        actualizarPreviewImagen(popup, rutaImagenSeleccionada);

        popup.getBtnSeleccionarArchivo().addActionListener(e -> seleccionarImagen(popup));
        popup.getBtnGuardar().addActionListener(e -> {
            try {
                String nombre = popup.getTxtNombre().getText().trim();
                validarCamposUI(popup);
                validarNombreDuplicado(nombre, pEditar.getIdProducto());

                pEditar.setNombreProducto(nombre);
                String nombreCat = popup.getCmbCategoria().getSelectedItem().toString();
                pEditar.setCategoria(new Categoria(obtenerIdCategoriaMaestra(nombreCat), nombreCat));
                pEditar.setPrecioUnitario(Double.parseDouble(popup.getTxtPrecio().getText().trim()));
                pEditar.setStock(Integer.parseInt(popup.getTxtStock().getText().trim()));
                pEditar.setRutaImagen(rutaImagenSeleccionada);

                if (servicio.editarProducto(pEditar)) {
                    JOptionPane.showMessageDialog(popup, "Producto actualizado correctamente.");
                    popup.dispose();
                    cargarTabla();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(popup, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        popup.setVisible(true);
    }

    /**
     * Ejecuta la eliminación tras la confirmación del usuario.
     */
    private void prepararEliminacion() {
        int fila = vista.getTablaInventario().getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Seleccione un producto para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) vista.getTablaInventario().getValueAt(fila, 0);
        String nombre = vista.getTablaInventario().getValueAt(fila, 2).toString();

        if (BotonesInventarioUI.mostrarConfirmacionEliminar((Frame) SwingUtilities.getWindowAncestor(vista), nombre)) {
            try {
                if (servicio.eliminarProducto(id)) {
                    cargarTabla();
                    JOptionPane.showMessageDialog(vista, "Producto eliminado correctamente.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(vista, "Error al eliminar: " + ex.getMessage());
            }
        }
    }

    /**
     * Verifica la unicidad del nombre del producto en el catálogo.
     */
    private void validarNombreDuplicado(String nombre, int idActual) throws Exception {
        boolean duplicado = listaCompleta.stream()
                .anyMatch(p -> p.getNombreProducto().equalsIgnoreCase(nombre) && p.getIdProducto() != idActual);
        if (duplicado) throw new Exception("Ya existe un producto con el nombre '" + nombre + "'.");
    }

    /**
     * Abre el selector de archivos para asignar una imagen al producto.
     */
    private void seleccionarImagen(BotonesInventarioUI popup) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png"));
        if (fileChooser.showOpenDialog(popup) == JFileChooser.APPROVE_OPTION) {
            rutaImagenSeleccionada = fileChooser.getSelectedFile().getAbsolutePath();
            actualizarPreviewImagen(popup, rutaImagenSeleccionada);
        }
    }

    /**
     * Actualiza la miniatura de previsualización en el diálogo de registro/edición.
     */
    private void actualizarPreviewImagen(BotonesInventarioUI popup, String path) {
        ImageIcon icono = ImagenesUtil.cargar("/Resources/Productos/" + path, 100, 100);
        if (icono == null && path != null) {
            File f = new File(path);
            if (f.exists()) {
                Image img = new ImageIcon(path).getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                icono = new ImageIcon(img);
            }
        }
        if (icono != null) {
            popup.getLblImagenPreview().setIcon(icono);
            popup.getLblImagenPreview().setText("");
        }
    }

    /**
     * Valida caracteres permitidos y lógica de negocio (precios y stock > 0).
     */
    private void validarCamposUI(BotonesInventarioUI popup) throws Exception {
        String nombre = popup.getTxtNombre().getText().trim();
        if (nombre.isEmpty()) throw new Exception("El nombre no puede estar vacío.");
        if (!nombre.matches("^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s'\\-\\.]+$")) throw new Exception("Nombre con caracteres no permitidos.");
        
        try {
            if (Double.parseDouble(popup.getTxtPrecio().getText()) <= 0) throw new Exception("El precio debe ser mayor a 0.");
            if (Integer.parseInt(popup.getTxtStock().getText()) <= 0) throw new Exception("El stock debe ser mayor a 0.");
        } catch (NumberFormatException e) {
            throw new Exception("Precio y Stock deben ser números válidos.");
        }
    }

    /**
     * Mapeo estático de categorías para asegurar integridad con la BD.
     */
    private int obtenerIdCategoriaMaestra(String n) {
        if (n == null) return 1;
        String nombreNormalizado = n.trim();
        return switch (nombreNormalizado) {
            case "Papelería" -> 1;
            case "Fiesta" -> 2;
            case "Ropa" -> 3;
            default -> 1; 
        };
    }

    /**
     * Carga la lista completa desde la capa de servicio.
     */
    public void cargarTabla() {
        try {
            listaCompleta = servicio.obtenerInventario();
            actualizarTablaUI(listaCompleta);
        } catch (Exception e) {
            // Manejo de errores silencioso en carga inicial
        }
    }

    /**
     * Renderiza la información en la JTable de la vista, incluyendo miniaturas.
     */
    private void actualizarTablaUI(List<Producto> lista) {
        DefaultTableModel modelo = vista.getModeloTabla();
        modelo.setRowCount(0);
        for (Producto p : lista) {
            ImageIcon icono = ImagenesUtil.cargar("/Resources/Productos/" + p.getRutaImagen(), 40, 40);
            if (icono == null && p.getRutaImagen() != null) {
                File f = new File(p.getRutaImagen());
                if (f.exists()) icono = new ImageIcon(new ImageIcon(p.getRutaImagen()).getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH));
            }
            if (icono == null) icono = ImagenesUtil.cargar("/Resources/Iconos/CajaPlaceholder.png", 40, 40);

            modelo.addRow(new Object[]{
                p.getIdProducto(), 
                icono, 
                p.getNombreProducto(), 
                p.getCategoria().getNombreCategoria(), 
                "$" + String.format("%.2f", p.getPrecioUnitario()), 
                p.getStock()
            });
        }
    }
}