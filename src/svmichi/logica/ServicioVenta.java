package svmichi.logica;

import svmichi.dao.DetalleVentaDAO;
import svmichi.dao.VentaDAO;
import svmichi.db.ConexionDB;
import svmichi.model.DetalleVenta;
import svmichi.model.Venta;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Capa de Lógica de Negocio para las ventas.
 * Gestiona el ciclo de vida de una transacción comercial, asegurando la integridad 
 * de los datos financieros, el cálculo preciso del cambio y la sincronización 
 * del inventario mediante transacciones SQL.
 */
public class ServicioVenta {
    private final VentaDAO ventaDAO;
    private final DetalleVentaDAO detalleDAO;

    /**
     * Inicializa el servicio vinculando los DAOs necesarios para la cabecera 
     * y el desglose de la venta.
     */
    public ServicioVenta() {
        this.ventaDAO = new VentaDAO();
        this.detalleDAO = new DetalleVentaDAO();
    }

    /**
     * Procesa una venta completa.
     * Asegura que el registro de la cabecera, los detalles y la actualización 
     * de stock se realicen correctamente antes de confirmar los cambios.
     *
     * @param venta Objeto con los datos globales de la venta.
     * @param carrito Lista de productos y cantidades a procesar.
     * @return true si la transacción se consolidó exitosamente.
     * @throws Exception Si el carrito está vacío, el efectivo es insuficiente 
     *                   o ocurre un error en la base de datos.
     */
    public boolean realizarVenta(Venta venta, List<DetalleVenta> carrito) throws Exception {
        // Validación de existencia de artículos en la transacción
        if (carrito == null || carrito.isEmpty()) {
            throw new Exception("Error: No se han seleccionado productos para la venta.");
        }

        // Validación de lógica financiera y cálculo de cambio
        validarYCalcularMontos(venta);

        Connection con = null;
        try {
            con = ConexionDB.getConexion();
            // Iniciamos transacción manual para asegurar la integridad de los datos
            con.setAutoCommit(false); 

            // 1. Registrar cabecera y recuperar el ID generado para vincular detalles
            int idVenta = ventaDAO.registrarVenta(venta, con);
            if (idVenta == -1) {
                throw new SQLException("Error al registrar la cabecera de venta.");
            }
            
            venta.setIdVenta(idVenta);

            // 2. Procesar el desglose de la venta y descontar inventario en cascada
            for (DetalleVenta detalle : carrito) {
                detalle.setVenta(venta);
                boolean detalleOk = detalleDAO.registrarDetalle(detalle, con);
                if (!detalleOk) {
                    throw new SQLException("Error al registrar detalle o actualizar stock.");
                }
            }

            // Consolidación final de la transacción
            con.commit(); 
            return true; 

        } catch (SQLException e) {
            // Reversión total ante cualquier fallo para evitar inconsistencias
            if (con != null) {
                con.rollback(); 
            }
            throw new Exception("Error en la transacción de venta: " + e.getMessage());
        } finally {
            // Cierre seguro de la conexión
            if (con != null && !con.isClosed()) {
                con.close();
            }
        }
    }

    /**
     * Motor de validación.
     * Verifica que el pago cubra el total y asigna el cambio correspondiente.
     * 
     * @param v Instancia de la venta a validar.
     * @throws Exception Si el efectivo recibido es menor al monto total.
     */
    private void validarYCalcularMontos(Venta v) throws Exception {
        if (v.getEfectivoRecibido() < v.getMontoTotal()) {
            throw new Exception("El efectivo recibido es insuficiente para cubrir el total.");
        }
        
        // Cálculo automático del cambio para evitar errores humanos en caja
        double cambio = v.getEfectivoRecibido() - v.getMontoTotal();
        v.setCambioDado(cambio);
    }

    /**
     * Realiza la sumatoria aritmética de los subtotales presentes en el carrito.
     * 
     * @param carrito Lista de artículos agregados.
     * @return double Sumatoria total de la venta actual.
     */
    public double calcularTotalCarrito(List<DetalleVenta> carrito) {
        return carrito.stream()
                      .mapToDouble(d -> d.getCantidad() * d.getPrecioVenta())
                      .sum();
    }
}