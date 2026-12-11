package svmichi.dao;

import svmichi.db.ConexionDB;
import svmichi.model.CategoriaVentasDto;
import svmichi.model.ProductoTopDto;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para el modulo de Reportes.
 * Esta clase realiza cálculos estadísticos complejos directamente en el motor
 * de la base de datos para optimizar el rendimiento y la generación de
 * gráficos.
 */
public class ReportesDAO {
    /**
     * Constructor por defecto. Se mantiene sin estado de conexión para
     * garantizar que cada consulta gestione su propio ciclo de vida de
     * recursos.
     */
    public ReportesDAO() {
    }
    /**
     * Calcula la utilidad neta total en un rango de fechas específico.
     * Consolida ventas directas, anticipos de apartados, liquidaciones y fondos
     * de apertura.
     * @param fechaInicio Fecha de inicio del periodo.
     * @param fechaFin Fecha de finalización del periodo.
     * @return double Sumatoria total de ingresos brutos procesados.
     */
    public double obtenerGananciasTotalesPorPeriodo(LocalDate fechaInicio, LocalDate fechaFin) {
        double gananciasTotales = 0;

        String sql = "SELECT ("
                + "  (SELECT IFNULL(SUM(monto_total), 0) FROM ventas WHERE DATE(fecha_hora) BETWEEN ? AND ?) + "
                + "  (SELECT IFNULL(SUM(pago_inicial), 0) FROM apartados WHERE fecha_inicio BETWEEN ? AND ?) + "
                + "  (SELECT IFNULL(SUM(total_pagado), 0) FROM apartados WHERE fecha_liquidacion BETWEEN ? AND ?) + "
                + "  (SELECT IFNULL(SUM(monto_apertura), 0) FROM caja_sesiones WHERE fecha BETWEEN ? AND ?)"
                + ") AS utilidad_neta";

        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            Date inicio = Date.valueOf(fechaInicio);
            Date fin = Date.valueOf(fechaFin);

            // Asignación de parámetros para las 4 subconsultas independientes
            ps.setDate(1, inicio);
            ps.setDate(2, fin); // Ventas
            ps.setDate(3, inicio);
            ps.setDate(4, fin); // Anticipos Apartados
            ps.setDate(5, inicio);
            ps.setDate(6, fin); // Liquidaciones Apartados
            ps.setDate(7, inicio);
            ps.setDate(8, fin); // Aperturas de Caja

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    gananciasTotales = rs.getDouble("utilidad_neta");
                }
            }
        } catch (SQLException e) {
            // Manejo de excepción a nivel de persistencia
        }
        return gananciasTotales;
    }

    /**
     * Recupera el ranking de los 5 productos con mayor volumen de ventas.
     * Utilizado para alimentar el Gráfico de Barras en la UI.
     * @param fechaInicio Fecha de inicio del filtro.
     * @param fechaFin Fecha final del filtro.
     * @return List de ProductoTopDto con los nombres y cantidades vendidas.
     */
    public List<ProductoTopDto> obtenerTop5ProductosMasVendidos(LocalDate fechaInicio, LocalDate fechaFin) {
        List<ProductoTopDto> lista = new ArrayList<>();
        String sql = "SELECT p.nombre_producto, SUM(dv.cantidad) AS total_cantidad "
                + "FROM detalle_venta dv "
                + "JOIN productos p ON dv.fk_producto = p.id_producto "
                + "JOIN ventas v ON dv.fk_venta = v.id_venta "
                + "WHERE DATE(v.fecha_hora) BETWEEN ? AND ? "
                + "GROUP BY p.id_producto, p.nombre_producto "
                + "ORDER BY total_cantidad DESC LIMIT 5";

        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fechaInicio));
            ps.setDate(2, Date.valueOf(fechaFin));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ProductoTopDto(
                            rs.getString("nombre_producto"),
                            rs.getInt("total_cantidad")
                    ));
                }
            }
        } catch (SQLException e) {
            // Silenciamiento de errores de depuración en versión final
        }
        return lista;
    }

    /**
     * Calcula la recaudación monetaria agrupada por categoría. Esencial para el
     * Gráfico de Pastel (PieChart) del módulo de reportes.
     * @param fechaInicio Fecha de inicio del periodo analizado.
     * @param fechaFin Fecha de fin del periodo analizado.
     * @return List de CategoriaVentasDto con la distribución de ingresos.
     */
    public List<CategoriaVentasDto> obtenerVentasTotalesPorCategoria(LocalDate fechaInicio, LocalDate fechaFin) {
        List<CategoriaVentasDto> lista = new ArrayList<>();
        String sql = "SELECT c.nombre_categoria, SUM(dv.cantidad * dv.precio_venta) AS total_recaudado "
                + "FROM detalle_venta dv "
                + "JOIN productos p ON dv.fk_producto = p.id_producto "
                + "JOIN categorias c ON p.fk_categoria = c.id_categoria "
                + "JOIN ventas v ON dv.fk_venta = v.id_venta "
                + "WHERE DATE(v.fecha_hora) BETWEEN ? AND ? "
                + "GROUP BY c.id_categoria, c.nombre_categoria "
                + "ORDER BY total_recaudado DESC";

        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fechaInicio));
            ps.setDate(2, Date.valueOf(fechaFin));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new CategoriaVentasDto(
                            rs.getString("nombre_categoria"),
                            rs.getDouble("total_recaudado")
                    ));
                }
            }
        } catch (SQLException e) {
            // Manejo de errores encapsulado
        }
        return lista;
    }
}
