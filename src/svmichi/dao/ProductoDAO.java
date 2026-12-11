package svmichi.dao;

import svmichi.db.ConexionDB;
import svmichi.model.Categoria;
import svmichi.model.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión del inventario de productos.
 * Permite realizar operaciones CRUD, búsquedas parciales por nombre y 
 * consultas detalladas mediante joins con categorías.
 * 
 * @author Johan Campos
 * @version 1.2
 */
public class ProductoDAO {

    /**
     * Registra un nuevo producto en el sistema.
     * El identificador id_producto es autogenerado por la base de datos.
     * @param producto Objeto con los datos del nuevo artículo.
     * @return true si la inserción fue exitosa.
     * @throws SQLException Si ocurre un error de integridad o de conexión.
     */
    public boolean registrar(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (nombre_producto, precio_unitario, stock, ruta_imagen, fk_categoria) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getNombreProducto());
            ps.setDouble(2, producto.getPrecioUnitario());
            ps.setInt(3, producto.getStock());
            ps.setString(4, producto.getRutaImagen());
            ps.setInt(5, producto.getCategoria().getIdCategoria());

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Actualiza la información de un producto existente.
     * @param producto Objeto Producto con los datos modificados.
     * @return true si se actualizó el registro correctamente.
     * @throws SQLException Si hay fallos en la sentencia SQL.
     */
    public boolean modificar(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET nombre_producto=?, precio_unitario=?, stock=?, ruta_imagen=?, fk_categoria=? WHERE id_producto=?";
        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getNombreProducto());
            ps.setDouble(2, producto.getPrecioUnitario());
            ps.setInt(3, producto.getStock());
            ps.setString(4, producto.getRutaImagen());
            ps.setInt(5, producto.getCategoria().getIdCategoria());
            ps.setInt(6, producto.getIdProducto());

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina un producto de la base de datos de forma permanente.
     * @param idProducto Identificador del producto a suprimir.
     * @return true si se eliminó el registro.
     * @throws SQLException Si el producto tiene dependencias en ventas o apartados.
     */
    public boolean eliminar(int idProducto) throws SQLException {
        String sql = "DELETE FROM productos WHERE id_producto = ?";
        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Recupera el catálogo completo de productos.
     * Realiza un INNER JOIN con la tabla de categorías para obtener descripciones textuales.
     * @return List de objetos Producto con sus respectivas categorías cargadas.
     * @throws SQLException Si falla la consulta.
     */
    public List<Producto> listar() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre_categoria FROM productos p "
                + "INNER JOIN categorias c ON p.fk_categoria = c.id_categoria";

        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql); 
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Categoria cat = new Categoria(rs.getInt("fk_categoria"), rs.getString("nombre_categoria"));
                Producto p = new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("nombre_producto"),
                        rs.getDouble("precio_unitario"),
                        rs.getInt("stock"),
                        rs.getString("ruta_imagen"),
                        cat
                );
                lista.add(p);
            }
        }
        return lista;
    }

    /**
     * Localiza un producto específico mediante su ID.
     * @param idProducto Clave primaria a buscar.
     * @return Objeto Producto si existe; de lo contrario null.
     * @throws SQLException Error en la comunicación con el servidor.
     */
    public Producto buscarPorId(int idProducto) throws SQLException {
        String sql = "SELECT p.*, c.nombre_categoria FROM productos p "
                + "INNER JOIN categorias c ON p.fk_categoria = c.id_categoria WHERE p.id_producto = ?";
        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Categoria cat = new Categoria(rs.getInt("fk_categoria"), rs.getString("nombre_categoria"));
                    return new Producto(
                            rs.getInt("id_producto"),
                            rs.getString("nombre_producto"),
                            rs.getDouble("precio_unitario"),
                            rs.getInt("stock"),
                            rs.getString("ruta_imagen"),
                            cat
                    );
                }
            }
        }
        return null;
    }

    /**
     * Ejecuta una búsqueda de coincidencia parcial en el nombre del producto.
     * Diseñado para funciones de autocompletado en el módulo de ventas y apartados.
     * @param nombre Cadena de texto a filtrar.
     * @return List de productos que contienen la cadena proporcionada.
     * @throws SQLException Error en la consulta SQL.
     */
    public List<Producto> buscarPorNombre(String nombre) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre_categoria FROM productos p "
                + "INNER JOIN categorias c ON p.fk_categoria = c.id_categoria "
                + "WHERE p.nombre_producto LIKE ?";

        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Categoria cat = new Categoria(rs.getInt("fk_categoria"), rs.getString("nombre_categoria"));
                    lista.add(new Producto(
                            rs.getInt("id_producto"),
                            rs.getString("nombre_producto"),
                            rs.getDouble("precio_unitario"),
                            rs.getInt("stock"),
                            rs.getString("ruta_imagen"),
                            cat
                    ));
                }
            }
        }
        return lista;
    }
}