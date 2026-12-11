package svmichi.controladores;

import svmichi.model.Usuario;
import svmichi.model.Producto;
import svmichi.ui.PanelApartadosUI;
import svmichi.ui.BotonesApartadosUI;
import svmichi.logica.ServicioApartado;
import svmichi.logica.ProductoServicio;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador encargado de coordinar la gestión de apartados.
 * Administra el ciclo de vida de los apartados, desde el registro inicial 
 * con validación de stock hasta la liquidación total de la deuda.
 */
public class ControladorApartados {

    private final PanelApartadosUI vista;
    private final Usuario usuarioLogueado;
    private final ServicioApartado servicioApartado;
    private final ProductoServicio productoServicio;
    private Producto productoSeleccionado = null;
    private Object[] apartadoSeleccionado = null;

    /**
     * Inicializa el controlador vinculando la vista y el usuario actual.
     * Carga automáticamente la lista de apartados al iniciar.
     * 
     * @param vista El panel de la interfaz de usuario.
     * @param usuario El colaborador que ha iniciado sesión.
     */
    public ControladorApartados(PanelApartadosUI vista, Usuario usuario) {
        this.vista = vista;
        this.usuarioLogueado = usuario;
        this.servicioApartado = new ServicioApartado();
        this.productoServicio = new ProductoServicio();

        initEvents();
        refrescarListaApartados();
    }

    /**
     * Configura los escuchadores de eventos para los componentes de la vista.
     */
    private void initEvents() {
        vista.getBtnNuevoApartado().addActionListener(e -> abrirDialogoNuevoApartado(false));
        vista.getBtnLiquidarDeuda().addActionListener(e -> ejecutarLiquidacion());
        vista.getBtnEditarApartado().addActionListener(e -> abrirDialogoNuevoApartado(true));
        vista.getCmbEstado().addActionListener(e -> refrescarListaApartados());
        
        // Búsqueda en tiempo real conforme el usuario escribe
        vista.getTxtBuscador().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refrescarListaApartados();
            }
        });
    }

    /**
     * Actualiza la galería de tarjetas de apartados aplicando filtros de estado y nombre.
     * Sincronizado con la estructura del DAO: [4] Precio, [6] Restante, [7] Estado.
     */
    private void refrescarListaApartados() {
        try {
            vista.getPnlListaApartados().removeAll();
            List<Object[]> apartados = servicioApartado.obtenerListaMaestra();

            String estadoFiltro = vista.getCmbEstado().getSelectedItem().toString();
            String textoBusqueda = vista.getTxtBuscador().getText().toLowerCase().trim();

            List<Object[]> filtrados = apartados.stream()
                    .filter(ap -> {
                        String nombreCliente = ap[1].toString().toLowerCase();
                        String estadoReal = ap[7].toString();
                        boolean coincideEstado = estadoReal.equalsIgnoreCase(estadoFiltro);
                        boolean coincideNombre = nombreCliente.contains(textoBusqueda);
                        return coincideEstado && coincideNombre;
                    })
                    .collect(Collectors.toList());

            for (Object[] ap : filtrados) {
                double precioUnitario = (Double) ap[4]; 
                double pRestante = (Double) ap[6];
                String estadoStr = ap[7].toString();

                PanelApartadosUI.TarjetaApartadoLista tarjeta = new PanelApartadosUI.TarjetaApartadoLista(
                        ap[0].toString(), // Folio
                        ap[2].toString(), // Fecha
                        ap[1].toString(), // Cliente
                        ap[3].toString(), // Producto
                        String.format("$%.2f", precioUnitario),
                        String.format("$%.2f", pRestante),
                        estadoStr
                );

                tarjeta.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        mostrarDetalle(ap);
                    }
                });

                vista.getPnlListaApartados().add(tarjeta);
                vista.getPnlListaApartados().add(Box.createVerticalStrut(15));
            }
            vista.revalidate();
            vista.repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error al actualizar lista: " + e.getMessage());
        }
    }

    /**
     * Muestra la información detallada del apartado seleccionado en el panel lateral.
     * Controla la habilitación de botones según el estado del registro.
     * 
     * @param datos Arreglo de objetos proveniente de la consulta DAO.
     */
    private void mostrarDetalle(Object[] datos) {
        this.apartadoSeleccionado = datos;
        vista.getLblDetalleNombre().setText(datos[1].toString());
        vista.getLblDetalleFolioFecha().setText("Folio: #" + datos[0] + "  •  " + datos[2]);
        vista.getLblDetalleProducto().setText(datos[3].toString());

        double precioUnitario = (Double) datos[4];
        double pInicial = (Double) datos[5];
        double pRestante = (Double) datos[6];
        String estado = datos[7].toString();

        vista.getLblDetallePrecioUnitario().setText(String.format("$%.2f c/u", precioUnitario));
        vista.getLblDetalleSumaProd().setText(String.format("$%.2f", precioUnitario));

        vista.getLblTotal().setText(String.format("$%.2f", precioUnitario));
        vista.getLblPagoInicial().setText(String.format("$%.2f", pInicial));
        vista.getLblMontoRestante().setText(String.format("$%.2f", pRestante));

        // Feedback visual: Verde para saldado, Rojo para pendiente
        vista.getLblMontoRestante().setForeground(pRestante <= 0 ? new Color(40, 167, 69) : Color.RED);

        // Bloqueo de acciones para registros ya liquidados
        boolean esPendiente = estado.equalsIgnoreCase("Pendiente");
        vista.getBtnLiquidarDeuda().setEnabled(esPendiente);
        vista.getBtnEditarApartado().setEnabled(esPendiente);
    }

    /**
     * Gestiona la apertura del diálogo para crear o editar un apartado.
     * Implementa la búsqueda dinámica de productos con autocompletado.
     * 
     * @param esEdicion Define si se está creando un nuevo registro o modificando uno existente.
     */
    private void abrirDialogoNuevoApartado(boolean esEdicion) {
        if (esEdicion) {
            if (apartadoSeleccionado == null) {
                JOptionPane.showMessageDialog(vista, "Por favor, seleccione un apartado de la lista.");
                return;
            }
            if (!apartadoSeleccionado[7].toString().equalsIgnoreCase("Pendiente")) {
                JOptionPane.showMessageDialog(vista, "Solo se pueden editar apartados con estado 'Pendiente'.", "Restricción", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Frame parent = (Frame) SwingUtilities.getWindowAncestor(vista);
        BotonesApartadosUI dialogo = new BotonesApartadosUI(parent);
        dialogo.setModoEdicion(esEdicion);

        if (esEdicion) {
            dialogo.getTxtNombreCliente().setText(apartadoSeleccionado[1].toString());
            dialogo.getTxtProducto().setText(apartadoSeleccionado[3].toString());
            actualizarCalculosDialogo(dialogo, (Double) apartadoSeleccionado[4]);
        }

        // Configuración del buscador dinámico de productos en el diálogo
        JTextField txtBusqueda = dialogo.getTxtProducto();
        JPopupMenu menuResultados = new JPopupMenu();

        txtBusqueda.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN) return;
                String query = txtBusqueda.getText().trim();
                menuResultados.setVisible(false);
                menuResultados.removeAll();

                if (query.length() >= 2) {
                    try {
                        List<Producto> encontrados = productoServicio.buscarProductosPorNombre(query);
                        for (Producto prod : encontrados) {
                            String infoStock = prod.getStock() > 0 ? " (Stock: " + prod.getStock() + ")" : " (SIN STOCK)";
                            JMenuItem item = new JMenuItem(prod.getNombreProducto() + infoStock);
                            item.setEnabled(prod.getStock() > 0);
                            item.addActionListener(al -> {
                                productoSeleccionado = prod;
                                txtBusqueda.setText(prod.getNombreProducto());
                                actualizarCalculosDialogo(dialogo, prod.getPrecioUnitario());
                            });
                            menuResultados.add(item);
                        }
                        if (menuResultados.getComponentCount() > 0) {
                            menuResultados.show(txtBusqueda, 0, txtBusqueda.getHeight());
                        }
                    } catch (Exception ex) {
                        // Error silencioso en búsqueda dinámica
                    }
                }
            }
        });

        // Lógica de guardado
        dialogo.getBtnGuardar().addActionListener(e -> {
            try {
                if (!esEdicion && (productoSeleccionado == null || productoSeleccionado.getStock() <= 0)) {
                    throw new Exception("Debe seleccionar un producto con existencias.");
                }
                String cliente = dialogo.getTxtNombreCliente().getText().trim();
                if (cliente.isEmpty()) {
                    throw new Exception("El nombre del cliente es obligatorio.");
                }

                boolean exito;
                if (esEdicion) {
                    exito = servicioApartado.editarApartado(Integer.parseInt(apartadoSeleccionado[0].toString()), cliente);
                } else {
                    exito = servicioApartado.registrarNuevoApartado(
                            cliente,
                            productoSeleccionado.getPrecioUnitario(),
                            productoSeleccionado.getPrecioUnitario() * 0.25,
                            productoSeleccionado.getIdProducto(),
                            usuarioLogueado.getIdUsuario()
                    );
                }

                if (exito) {
                    dialogo.dispose();
                    refrescarListaApartados();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialogo, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        dialogo.setVisible(true);
    }

    /**
     * Ejecuta el proceso de liquidación de deuda del apartado seleccionado.
     */
    private void ejecutarLiquidacion() {
        if (apartadoSeleccionado == null) return;
        String cliente = apartadoSeleccionado[1].toString();
        String deuda = String.format("$%.2f", (Double) apartadoSeleccionado[6]);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(vista);

        if (BotonesApartadosUI.mostrarConfirmacionLiquidar(parent, cliente, deuda)) {
            try {
                if (servicioApartado.liquidarApartadoCompletamente(Integer.parseInt(apartadoSeleccionado[0].toString()))) {
                    refrescarListaApartados();
                    this.apartadoSeleccionado = null;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(vista, "Error al procesar el pago: " + ex.getMessage());
            }
        }
    }

    /**
     * Actualiza las etiquetas de cálculo (25% inicial y deuda restante) en el diálogo.
     * 
     * @param d El diálogo de UI.
     * @param precioTotal Precio base del producto seleccionado.
     */
    private void actualizarCalculosDialogo(BotonesApartadosUI d, double precioTotal) {
        double inicial = precioTotal * 0.25;
        d.getTxtTotalApartado().setText(String.format("%.2f", precioTotal));
        d.getLblPagoInicial().setText(String.format("$%.2f", inicial));
        d.getLblMontoRestante().setText(String.format("$%.2f", precioTotal - inicial));
    }
}