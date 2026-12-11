package svmichi.model;
/**
 * Entidad que representa una categoría de productos en el sistema SV-Michi.
 * Permite la clasificación lógica del inventario para facilitar la búsqueda,
 * filtrado y generación de reportes estadísticos.
 */
public class Categoria {

    private int idCategoria;
    private String nombreCategoria;

    /**
     * Constructor vacío para instanciación genérica.
     */
    public Categoria() {
    }

    /**
     * Constructor parametrizado para inicialización rápida.
     * 
     * @param idCategoria Identificador único de la categoría.
     * @param nombreCategoria Nombre descriptivo (ej. "Peluches", "Accesorios").
     */
    public Categoria(int idCategoria, String nombreCategoria) {
        this.idCategoria = idCategoria;
        this.nombreCategoria = nombreCategoria;
    }

    //MÉTODOS DE ACCESO (GETTERS Y SETTERS)

    /** @return Clave primaria de la categoría. */
    public int getIdCategoria() { 
        return idCategoria; 
    }

    public void setIdCategoria(int idCategoria) { 
        this.idCategoria = idCategoria; 
    }

    /** @return Etiqueta textual de la categoría. */
    public String getNombreCategoria() { 
        return nombreCategoria; 
    }

    public void setNombreCategoria(String nombreCategoria) { 
        this.nombreCategoria = nombreCategoria; 
    }

    /**
     * Sobrescritura del método toString para una integración fluida con la UI.
     * Es utilizado por componentes como JComboBox para mostrar el nombre 
     * de la categoría en lugar de la referencia de memoria del objeto.
     * 
     * @return El nombre de la categoría.
     */
    @Override
    public String toString() {
        return nombreCategoria;
    }
}