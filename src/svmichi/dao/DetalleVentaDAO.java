package svmichi.dao;

import svmichi.model.DetalleVenta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * DAO para el desglose de artículos en las ventas.
 * Se encarga de registrar cada producto individual dentro de una transacción
 * y de actualizar proporcionalmente el stock en el inventario.
 */
public class DetalleVentaDAO {

    /**
     * Registra una línea de detalle de venta y descuenta la cantidad vendida del stock.
     * Este método recibe un objeto Connection externo para asegurar que la operación
     * forme parte de una transacción global (Transaccionalidad en Cascada).
     *
     * @param detalle Objeto que contiene el producto, cantidad y precio histórico.
     * @param con Conexión activa compartida por la cabecera de la venta.
     * @return true si tanto el registro del detalle como la actualización de stock fueron exitosos.
     * @throws SQLException Si ocurre un error en la base de datos o la conexión es inválida.
     */
    public boolean registrarDetalle(DetalleVenta detalle, Connection con) throws SQLException {
        String sqlDetalle = "INSERT INTO detalle_venta (fk_venta, fk_producto, cantidad, precio_venta) VALUES (?, ?, ?, ?)";
        String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id_producto = ?";

        // 1. Inserción del registro en el desglose de la venta
        try (PreparedStatement psDetalle = con.prepareStatement(sqlDetalle)) {
            psDetalle.setInt(1, detalle.getVenta().getIdVenta());
            psDetalle.setInt(2, detalle.getProducto().getIdProducto());
            psDetalle.setInt(3, detalle.getCantidad());
            psDetalle.setDouble(4, detalle.getPrecioVenta());
            
            if (psDetalle.executeUpdate() == 0) {
                return false;
            }
        }

        // 2. Actualización de las existencias en el inventario
        try (PreparedStatement psStock = con.prepareStatement(sqlStock)) {
            psStock.setInt(1, detalle.getCantidad());
            psStock.setInt(2, detalle.getProducto().getIdProducto());
            
            return psStock.executeUpdate() > 0;
        }
    }
}