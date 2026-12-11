package svmichi.dao;

import svmichi.db.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Capa de Acceso a Datos para la gestión de Apartados.
 * Proporciona métodos para registrar, modificar, consultar y liquidar apartados,
 * asegurando la sincronización con el inventario de productos.
 */
public class ApartadosDAO {

    /**
     * Registra un nuevo apartado y descuenta una unidad del stock del producto.
     * Utiliza una transacción atómica: si falla el registro o la actualización de stock,
     * se realiza un rollback para evitar inconsistencias.
     *
     * @param nombreCliente Nombre del cliente que aparta.
     * @param pagoInicial Monto entregado inicialmente.
     * @param montoRestante Deuda pendiente por pagar.
     * @param fkProducto ID del producto a descontar.
     * @param fkUsuario ID del usuario que registra la operación.
     * @return true si la operación fue exitosa.
     * @throws SQLException Si ocurre un error de comunicación con la base de datos.
     */
    public boolean registrarApartado(String nombreCliente, double pagoInicial, double montoRestante, int fkProducto, int fkUsuario) throws SQLException {
        String sqlApartado = "INSERT INTO apartados (nombre_cliente, fecha_inicio, pago_inicial, monto_restante, estado, fk_producto, fk_usuario) "
                + "VALUES (?, CURDATE(), ?, ?, 'Pendiente', ?, ?)";
        String sqlStock = "UPDATE productos SET stock = stock - 1 WHERE id_producto = ?";

        Connection con = null;
        try {
            con = ConexionDB.getConexion();
            // Iniciamos transacción manual
            con.setAutoCommit(false);

            // Inserción del registro de apartado
            try (PreparedStatement psA = con.prepareStatement(sqlApartado)) {
                psA.setString(1, nombreCliente);
                psA.setDouble(2, pagoInicial);
                psA.setDouble(3, montoRestante);
                psA.setInt(4, fkProducto);
                psA.setInt(5, fkUsuario);
                psA.executeUpdate();
            }

            // Actualización del inventario
            try (PreparedStatement psS = con.prepareStatement(sqlStock)) {
                psS.setInt(1, fkProducto);
                psS.executeUpdate();
            }

            // Consolidamos los cambios
            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) {
                con.rollback(); // Deshacemos cambios en caso de error
            }
            throw e;
        } finally {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        }
    }

    /**
     * Permite editar el nombre del cliente asociado a un apartado específico.
     * 
     * @param idApartado ID del registro a modificar.
     * @param nuevoNombreCliente Nuevo nombre a asignar.
     * @return true si se actualizó al menos una fila.
     * @throws SQLException Error en la sentencia SQL.
     */
    public boolean modificarApartado(int idApartado, String nuevoNombreCliente) throws SQLException {
        String sql = "UPDATE apartados SET nombre_cliente = ? WHERE id_apartado = ?";

        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoNombreCliente);
            ps.setInt(2, idApartado);

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Recupera la lista maestra de todos los apartados registrados.
     * Realiza un INNER JOIN con la tabla de productos para obtener nombres y precios.
     * 
     * @return List de arreglos de objetos con la información detallada del apartado.
     * @throws SQLException Error en la consulta.
     */
    public List<Object[]> consultarTodosLosApartados() throws SQLException {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT a.id_apartado, a.nombre_cliente, a.fecha_inicio, p.nombre_producto, "
                + "p.precio_unitario, a.pago_inicial, a.monto_restante, a.estado "
                + "FROM apartados a "
                + "INNER JOIN productos p ON a.fk_producto = p.id_producto "
                + "ORDER BY a.fecha_inicio DESC";

        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql); 
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("id_apartado"),     // [0]
                    rs.getString("nombre_cliente"), // [1]
                    rs.getDate("fecha_inicio"),     // [2]
                    rs.getString("nombre_producto"),// [3]
                    rs.getDouble("precio_unitario"),// [4]
                    rs.getDouble("pago_inicial"),   // [5]
                    rs.getDouble("monto_restante"), // [6]
                    rs.getString("estado")          // [7]
                });
            }
        }
        return lista;
    }

    /**
     * Finaliza financieramente un apartado, marcándolo como 'Liquidado'.
     * Registra la fecha de liquidación y setea la deuda restante a cero.
     * 
     * @param idApartado ID del apartado a liquidar.
     * @return true si la liquidación fue procesada correctamente.
     * @throws SQLException Error en la actualización del registro.
     */
    public boolean liquidarApartado(int idApartado) throws SQLException {
        String sql = "UPDATE apartados SET "
                + "total_pagado = monto_restante, "
                + "fecha_liquidacion = CURDATE(), "
                + "monto_restante = 0, "
                + "estado = 'Liquidado' "
                + "WHERE id_apartado = ?";

        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idApartado);
            return ps.executeUpdate() > 0;
        }
    }
}