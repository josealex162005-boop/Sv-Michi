package svmichi.model;

/**
 * Entidad que representa a los colaboradores que operan el sistema SV-Michi.
 * Almacena los datos de identidad, credenciales de acceso y el perfil de 
 * seguridad (Rol) asociado para determinar los permisos dentro de la aplicación.
 */
public class Usuario {

    private int idUsuario;
    private String nombre;
    private String apellido;
    private String username;
    private String password; // Almacena el Hash de BCrypt para máxima seguridad
    private Rol rol;         // Relación directa con la entidad Rol (Nivel de acceso)

    /**
     * Constructor vacío necesario para la flexibilidad de instanciación manual.
     */
    public Usuario() {
    }

    /**
     * Constructor completo para inicializar el objeto directamente desde la capa DAO.
     * 
     * @param idUsuario Identificador único del usuario.
     * @param nombre Nombre de pila del colaborador.
     * @param apellido Apellidos del colaborador.
     * @param username Nombre de usuario único para el inicio de sesión.
     * @param password Contraseña protegida mediante algoritmo de cifrado.
     * @param rol Instancia del rol que define sus privilegios.
     */
    public Usuario(int idUsuario, String nombre, String apellido, String username, String password, Rol rol) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.username = username;
        this.password = password;
        this.rol = rol;
    }

    // --- MÉTODOS DE ACCESO (GETTERS Y SETTERS) ---

    /** @return Clave primaria del usuario. */
    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    /** @return El nombre del usuario. */
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return El apellido del usuario. */
    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    /** @return La credencial de seguridad cifrada (Hash). */
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /** @return El objeto Rol que contiene los permisos del usuario. */
    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    /** @return El identificador de acceso (Login ID). */
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}