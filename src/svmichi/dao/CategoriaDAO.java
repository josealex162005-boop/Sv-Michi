package svmichi.dao;

import svmichi.db.ConexionDB;
import svmichi.model.Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de Categorías.
 * Proporciona los métodos necesarios para recuperar la clasificación
 * de productos requerida en los módulos de inventario y punto de venta.
 */
public class CategoriaDAO {

    /**
     * Recupera la lista completa de categorías registradas en la base de datos.
     * Los resultados se ordenan alfabéticamente para facilitar su visualización 
     * en componentes de la interfaz de usuario (como JComboBox).
     * @return List de objetos Categoria.
     * @throws SQLException Si ocurre un error durante la consulta SQL.
     */
    public List<Categoria> listar() throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT id_categoria, nombre_categoria FROM categorias ORDER BY nombre_categoria ASC";

        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql); 
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Categoria cat = new Categoria(
                        rs.getInt("id_categoria"),
                        rs.getString("nombre_categoria")
                );
                lista.add(cat);
            }
        }
        return lista;
    }

    /**
     * Busca y recupera una categoría específica mediante su identificador único.
     * @param id El identificador único (PK) de la categoría a buscar.
     * @return Objeto Categoria si se encuentra; null en caso contrario.
     * @throws SQLException Si ocurre un error en la ejecución de la sentencia SQL.
     */
    public Categoria buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_categoria, nombre_categoria FROM categorias WHERE id_categoria = ?";
        try (Connection con = ConexionDB.getConexion(); 
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Categoria(
                            rs.getInt("id_categoria"),
                            rs.getString("nombre_categoria")
                    );
                }
            }
        }
        return null;
    }
}