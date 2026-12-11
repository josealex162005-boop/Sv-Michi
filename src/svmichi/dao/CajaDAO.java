package svmichi.dao;

import svmichi.db.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *DAO para la gestión financiera de la caja.
 * Implementa las validaciones de apertura, cierre y el cálculo del monto 
 * esperado basado en la actividad comercial del día.
 */
public class CajaDAO {

    /**
     * Valida si existe un registro de apertura para la fecha actual (CURDATE).
     * @return true si ya se realizó la apertura de caja hoy.
     * @throws SQLException Si ocurre un error en la consulta.
     */
    public boolean existeAperturaHoy() throws SQLException {
        String sql = "SELECT COUNT(*) FROM caja_sesiones WHERE fecha = CURDATE()";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1) > 0;
        }
        return false;
    }

    /**
     * Verifica si el corte de caja ya ha sido procesado para el día en curso.
     * Busca la existencia de un valor en monto_corte_real para la fecha actual.
     * @return true si el sistema ya registra un cierre hoy.
     * @throws SQLException Si ocurre un error en la base de datos.
     */
    public boolean existeCierreHoy() throws SQLException {
        String sql = "SELECT monto_corte_real FROM caja_sesiones WHERE fecha = CURDATE() AND monto_corte_real IS NOT NULL";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    /**
     * Consolida el balance financiero del día.
     * Calcula el monto esperado realizando una sumatoria de:
     * - Monto de apertura (fondo inicial).
     * - Ventas directas del día.
     * - Anticipos recibidos por nuevos apartados.
     * - Liquidaciones recibidas de apartados previos.
     * @return double Sumatoria total del efectivo que debería estar físicamente en caja.
     * @throws SQLException Si falla alguna de las subconsultas.
     */
    public double obtenerMontoEsperado() throws SQLException {
        double total = 0;
        
        String sql = "SELECT " +
            "(SELECT IFNULL(monto_apertura, 0) FROM caja_sesiones WHERE fecha = CURDATE()) AS apertura, " +
            "(SELECT IFNULL(SUM(monto_total), 0) FROM ventas WHERE DATE(fecha_hora) = CURDATE()) AS ventas, " +
            "(SELECT IFNULL(SUM(pago_inicial), 0) FROM apartados WHERE fecha_inicio = CURDATE()) AS anticipos, " +
            "(SELECT IFNULL(SUM(total_pagado), 0) FROM apartados WHERE fecha_liquidacion = CURDATE()) AS liquidaciones";

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                total = rs.getDouble("apertura") + 
                        rs.getDouble("ventas") + 
                        rs.getDouble("anticipos") + 
                        rs.getDouble("liquidaciones");
            }
        }
        return total;
    }
   
    /**
     * Registra la apertura de caja para iniciar las operaciones comerciales.
     * @param idUsuario Identificador del colaborador que inicia el turno.
     * @param monto Cantidad de efectivo inicial (fondo).
     * @return true si el registro se insertó correctamente.
     * @throws SQLException Si el usuario ya realizó una apertura o hay error de red.
     */
    public boolean registrarApertura(int idUsuario, double monto) throws SQLException {
        String sql = "INSERT INTO caja_sesiones (fecha, monto_apertura, fk_usuario) VALUES (CURDATE(), ?, ?)";
        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, monto);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }
    
    /**
     * Procesa el cierre definitivo de la caja del día.
     * Calcula la diferencia (faltante o sobrante) y guarda el balance final.
     * @param montoContado Efectivo físico contado por el cajero.
     * @param montoEsperado Cálculo del sistema basado en transacciones registradas.
     * @return true si el cierre se actualizó con éxito.
     * @throws SQLException Si ocurre un error en la actualización.
     */
    public boolean registrarCierre(double montoContado, double montoEsperado) throws SQLException {
        double diferencia = montoContado - montoEsperado;
        
        String sql = "UPDATE caja_sesiones SET " +
                     "monto_corte_real = ?, " +
                     "monto_esperado = ?, " + 
                     "diferencia = ? " +
                     "WHERE fecha = CURDATE()";
                     
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setDouble(1, montoContado);
            ps.setDouble(2, montoEsperado);
            ps.setDouble(3, diferencia);
            
            return ps.executeUpdate() > 0;
        }
    }
}