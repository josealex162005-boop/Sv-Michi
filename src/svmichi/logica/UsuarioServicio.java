package svmichi.logica;

import svmichi.dao.UsuarioDAO;
import svmichi.model.Usuario;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.SQLException;
import java.util.List;

/**
 * Capa de Servicio para la Gestión de Usuarios y Control de Acceso.
 * Implementa la lógica de negocio para los módulos de seguridad (MO-01) 
 * y administración de personal (MO-08), integrando hashing de alta seguridad.
 */
public class UsuarioServicio {

    private final UsuarioDAO usuarioDAO;

    /**
     * Inicializa el servicio vinculándolo con su respectivo objeto de acceso a datos.
     */
    public UsuarioServicio() {
        this.usuarioDAO = new UsuarioDAO();
    }

    /**
     * Procesa la autenticación de usuarios en el sistema.
     * Compara la contraseña proporcionada contra el hash almacenado mediante BCrypt.
     * 
     * @param username Identificador único (nombre.apellido).
     * @param passwordPlana Contraseña ingresada en el formulario de login.
     * @return Objeto Usuario si las credenciales son válidas.
     * @throws Exception RNF-17: Lanza un mensaje genérico si falla la autenticación 
     *                   para prevenir ataques de enumeración.
     */
    public Usuario login(String username, String passwordPlana) throws Exception {
        Usuario usuario = usuarioDAO.buscarPorUsername(username);

        // Validación de existencia y verificación de integridad del hash
        if (usuario != null && BCrypt.checkpw(passwordPlana, usuario.getPassword())) {
            return usuario; 
        } else {
            throw new Exception("Usuario o contraseña incorrectos.");
        }
    }

    /**
     * Gestiona el registro de nuevos colaboradores.
     * Genera automáticamente el nombre de usuario y aplica un hash con salt aleatorio.
     * 
     * @param usuario Objeto con la información básica del colaborador.
     * @return true si el registro se completó con éxito en el DAO.
     * @throws Exception Si faltan datos, el usuario ya existe o falla la persistencia.
     */
    public boolean registrarUsuario(Usuario usuario) throws Exception {
        validarDatosUsuario(usuario);

        // Generación de identificador: nombre.apellido (normalizado a minúsculas y sin espacios)
        String usernameGenerado = (usuario.getNombre() + "." + usuario.getApellido())
                .toLowerCase().trim().replace(" ", "");
        usuario.setUsername(usernameGenerado);

        // Verificación de unicidad del identificador generado
        if (usuarioDAO.buscarPorUsername(usuario.getUsername()) != null) {
            throw new Exception("El usuario '" + usernameGenerado + "' ya existe en el sistema.");
        }

        // Seguridad: Hashing de la contraseña con factor de costo 12 (RNF-17)
        String salt = BCrypt.gensalt(12);
        String hashed = BCrypt.hashpw(usuario.getPassword(), salt);
        usuario.setPassword(hashed);

        return usuarioDAO.registrar(usuario);
    }

    /**
     * Actualiza la información administrativa y credenciales de un usuario.
     * Regenera el identificador único y aplica hashing si se detecta cambio de
     * clave.
     *
     * * @param usuario Instancia con los datos modificados.
     * @return true si el DAO confirma la actualización.
     * @throws Exception Si los campos obligatorios están vacíos.
     */
    public boolean actualizarUsuario(Usuario usuario) throws Exception {
        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()
                || usuario.getApellido() == null || usuario.getApellido().trim().isEmpty()) {
            throw new Exception("El nombre y apellido son obligatorios.");
        }

        // 1. Sincronizar la generación del username de la misma forma que en el registro
        String usernameGenerado = (usuario.getNombre() + "." + usuario.getApellido())
                .toLowerCase().trim().replace(" ", "");
        usuario.setUsername(usernameGenerado);

        // 2. Procesar la contraseña opcional si se ingresó en la interfaz de edición
        if (usuario.getPassword() != null && !usuario.getPassword().trim().isEmpty()) {
            String salt = BCrypt.gensalt(12);
            String hashed = BCrypt.hashpw(usuario.getPassword(), salt);
            usuario.setPassword(hashed);
        } else {
            // Aseguramos que viaje como null para que el DAO sepa que no debe tocar la clave actual
            usuario.setPassword(null);
        }

        return usuarioDAO.modificar(usuario);
    }

    /**
     * Elimina un usuario del sistema mediante su identificador único.
     * 
     * @param idUsuario ID del usuario a suprimir.
     * @return true si la operación fue exitosa.
     * @throws SQLException Si el usuario tiene registros vinculados en otras tablas.
     */
    public boolean eliminarUsuario(int idUsuario) throws SQLException {
        return usuarioDAO.eliminar(idUsuario);
    }

    /**
     * Recupera la lista completa de colaboradores para la gestión administrativa.
     * 
     * @return List de objetos Usuario.
     * @throws SQLException Si ocurre un error en la capa de datos.
     */
    public List<Usuario> listarUsuarios() throws SQLException {
        return usuarioDAO.listar();
    }

    /**
     * Motor de búsqueda dinámica para el filtrado en tiempo real de la UI.
     * 
     * @param texto Cadena de búsqueda (nombre, apellido o username).
     * @return List de usuarios que coinciden con el filtro.
     * @throws SQLException Si falla la consulta SQL.
     */
    public List<Usuario> filtrarUsuarios(String texto) throws SQLException {
        if (texto == null || texto.trim().isEmpty()) {
            return usuarioDAO.listar();
        }
        return usuarioDAO.buscar(texto.trim());
    }

    /**
     * Valida la obligatoriedad de los campos del formulario de usuario.
     * 
     * @param u Usuario a evaluar.
     * @throws Exception Si algún campo crítico es nulo o está vacío.
     */
    private void validarDatosUsuario(Usuario u) throws Exception {
        if (u.getNombre() == null || u.getNombre().trim().isEmpty()
                || u.getApellido() == null || u.getApellido().trim().isEmpty()
                || u.getPassword() == null || u.getPassword().trim().isEmpty()
                || u.getRol() == null) {
            throw new Exception("Todos los campos del formulario son obligatorios.");
        }
    }
}