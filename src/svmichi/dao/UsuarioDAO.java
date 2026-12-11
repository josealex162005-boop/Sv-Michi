package svmichi.dao;

import svmichi.db.ConexionDB;
import svmichi.model.Rol;
import svmichi.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de usuarios y seguridad.
 * Proporciona los mecanismos para el registro, actualización, búsqueda y
 * validación de credenciales de los colaboradores del sistema.
 */
public class UsuarioDAO {

    /**
     * Registra un nuevo colaborador en la base de datos. Incluye el nombre de
     * usuario (username) y la contraseña cifrada.
     * @param usuario Objeto con la información del nuevo usuario.
     * @return true si el registro fue exitoso.
     * @throws SQLException Si el nombre de usuario ya existe o hay error de
     * conexión.
     */
    public boolean registrar(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, apellido, username, password, fk_rol) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getUsername());
            ps.setString(4, usuario.getPassword());
            ps.setInt(5, usuario.getRol().getIdRol());

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Actualiza los datos de un usuario existente. Nota: La contraseña se
     * gestiona en un módulo aparte para mayor seguridad.
     * @param usuario Objeto Usuario con los datos modificados.
     * @return true si la actualización se realizó con éxito.
     * @throws SQLException Error en la sentencia SQL.
     */
    /**
     * Actualiza los datos de un usuario existente. Si el objeto contiene una
     * contraseña, se actualiza el hash en la BD de forma segura.
     *
     * @param usuario Objeto Usuario con los datos modificados.
     * @return true si la actualización se realizó con éxito.
     * @throws SQLException Error en la sentencia SQL.
     */
    public boolean modificar(Usuario usuario) throws SQLException {
        // Evaluamos dinámicamente si se requiere actualizar la contraseña
        boolean incluyePassword = usuario.getPassword() != null && !usuario.getPassword().trim().isEmpty();

        String sql = incluyePassword
                ? "UPDATE usuarios SET nombre=?, apellido=?, username=?, fk_rol=?, password=? WHERE id_usuario=?"
                : "UPDATE usuarios SET nombre=?, apellido=?, username=?, fk_rol=? WHERE id_usuario=?";

        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getUsername());
            ps.setInt(4, usuario.getRol().getIdRol());

            if (incluyePassword) {
                ps.setString(5, usuario.getPassword());
                ps.setInt(6, usuario.getIdUsuario());
            } else {
                ps.setInt(5, usuario.getIdUsuario());
            }

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina de forma definitiva a un usuario del sistema mediante su ID.
     * @param idUsuario Identificador único del usuario.
     * @return true si el registro fue eliminado.
     * @throws SQLException Si el usuario tiene registros asociados en ventas o
     * caja.
     */
    public boolean eliminar(int idUsuario) throws SQLException {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Recupera la nómina completa de usuarios registrados, incluyendo su rol.
     * @return List de objetos Usuario cargados con sus respectivas instancias
     * de Rol.
     * @throws SQLException Error en la consulta o en el JOIN de tablas.
     */
    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.*, r.nombre_rol FROM usuarios u "
                + "INNER JOIN roles r ON u.fk_rol = r.id_rol";

        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Rol rol = new Rol(rs.getInt("fk_rol"), rs.getString("nombre_rol"));
                Usuario u = new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rol
                );
                lista.add(u);
            }
        }
        return lista;
    }

    /**
     * Localiza un usuario basándose en su nombre de acceso. Método crítico para
     * el proceso de Login y autenticación.
     * @param username Nombre de usuario a buscar.
     * @return Objeto Usuario si existe; null si no se encuentra.
     * @throws SQLException Error en la comunicación con el servidor.
     */
    public Usuario buscarPorUsername(String username) throws SQLException {
        String sql = "SELECT u.*, r.nombre_rol FROM usuarios u "
                + "INNER JOIN roles r ON u.fk_rol = r.id_rol WHERE u.username = ?";

        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Rol rol = new Rol(rs.getInt("fk_rol"), rs.getString("nombre_rol"));
                    return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rol
                    );
                }
            }
        }
        return null;
    }

    /**
     * Valida la existencia de un usuario mediante su nombre y apellido.
     * Utilizado para evitar registros duplicados de personal.
     * @param nombre Nombre del colaborador.
     * @param apellido Apellido del colaborador.
     * @return true si ya existe un registro con esos datos.
     * @throws SQLException Error en la consulta de conteo.
     */
    public boolean existeNombreCompleto(String nombre, String apellido) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE nombre = ? AND apellido = ?";
        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, apellido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Realiza una búsqueda dinámica de usuarios basándose en un filtro de
     * texto. Busca coincidencias en nombre, apellido o nombre de usuario de
     * forma insensible a mayúsculas.
     * @param filtro Cadena de texto para la búsqueda.
     * @return List de usuarios que coinciden con el criterio.
     * @throws SQLException Error en la ejecución de la consulta LIKE.
     */
    public List<Usuario> buscar(String filtro) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.*, r.nombre_rol FROM usuarios u "
                + "INNER JOIN roles r ON u.fk_rol = r.id_rol "
                + "WHERE LOWER(u.nombre) LIKE LOWER(?) "
                + "OR LOWER(u.apellido) LIKE LOWER(?) "
                + "OR LOWER(u.username) LIKE LOWER(?)";

        try (Connection con = ConexionDB.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            String comodin = "%" + filtro + "%";
            ps.setString(1, comodin);
            ps.setString(2, comodin);
            ps.setString(3, comodin);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Rol rol = new Rol(rs.getInt("fk_rol"), rs.getString("nombre_rol"));
                    lista.add(new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rol
                    ));
                }
            }
        }
        return lista;
    }
}
