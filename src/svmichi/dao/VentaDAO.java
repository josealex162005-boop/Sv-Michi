package svmichi.dao;

import svmichi.model.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DAO para las ventas
 * Se encarga de persistir los datos globales de una venta y recuperar 
 * el identificador generado para vincular los detalles correspondientes.
 */
public class VentaDAO {

    /**
     * Registra la cabecera de una venta y recupera su clave primaria autogenerada.
     * Este método participa en una transacción externa para asegurar que el registro
     * de la venta sea atómico junto con sus detalles.
     *
     * @param venta Objeto que contiene los totales, montos recibidos y el usuario responsable.
     * @param con Conexión activa compartida por la transacción de venta global.
     * @return El ID generado para la venta si fue exitoso; -1 en caso de fallo.
     * @throws SQLException Si ocurre un error en la inserción o en la recuperación de llaves.
     */
    public int registrarVenta(Venta venta, Connection con) throws SQLException {
        String sql = "INSERT INTO ventas (monto_total, efectivo_recibido, cambio_dado, fk_usuario) VALUES (?, ?, ?, ?)";
        
        // Se utiliza RETURN_GENERATED_KEYS para obtener el ID asignado por el motor de BD (Auto-increment)
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDouble(1, venta.getMontoTotal());
            ps.setDouble(2, venta.getEfectivoRecibido());
            ps.setDouble(3, venta.getCambioDado());
            ps.setInt(4, venta.getUsuario().getIdUsuario());
            
            ps.executeUpdate();

            // Recuperación del ID generado para su uso posterior en DetalleVenta
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }
}