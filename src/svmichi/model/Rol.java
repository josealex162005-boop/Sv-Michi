package svmichi.model;

/**
 * Entidad que representa los perfiles de usuario en el sistema SV-Michi.
 * Define el nivel de autoridad y acceso a los diferentes módulos del sistema,
 * permitiendo diferenciar entre roles operativos (Cajero) y de gestión (Administrador).
 */
public class Rol {

    private int idRol;
    private String nombreRol;

    /**
     * Constructor vacío para flexibilidad en la instanciación de objetos.
     */
    public Rol() {
    }

    /**
     * Constructor parametrizado para inicialización rápida desde la capa de persistencia.
     * 
     * @param idRol Identificador único del rol en la base de datos.
     * @param nombreRol Etiqueta del nivel de acceso (ej. "Administrador", "Cajero").
     */
    public Rol(int idRol, String nombreRol) {
        this.idRol = idRol;
        this.nombreRol = nombreRol;
    }

    // --- MÉTODOS DE ACCESO (GETTERS Y SETTERS) ---

    /** @return Clave primaria del rol. */
    public int getIdRol() { 
        return idRol; 
    }

    public void setIdRol(int idRol) { 
        this.idRol = idRol; 
    }

    /** @return El nombre descriptivo del perfil de usuario. */
    public String getNombreRol() { 
        return nombreRol; 
    }

    public void setNombreRol(String nombreRol) { 
        this.nombreRol = nombreRol; 
    }

    /**
     * Proporciona una representación textual del objeto.
     * Crucial para el renderizado de componentes visuales de Swing, como JComboBox,
     * permitiendo que el usuario vea el nombre del rol en lugar de la dirección de memoria.
     * 
     * @return El nombre del rol.
     */
    @Override
    public String toString() {
        return nombreRol;
    }
}