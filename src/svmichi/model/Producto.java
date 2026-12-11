package svmichi.model;

/**
 * Entidad que representa un artículo del catálogo en el sistema SV-Michi.
 * Gestiona la información comercial, el control de existencias (stock) 
 * y la categorización necesaria para la operación del punto de venta.
 */
public class Producto {

    private int idProducto;
    private String nombreProducto;
    private double precioUnitario; // Equivalente al tipo DECIMAL(10,2) en MySQL
    private int stock;
    private String rutaImagen;     // Ruta relativa o absoluta hacia el recurso gráfico
    private Categoria categoria;   // Relación de composición con la entidad Categoria

    /**
     * Constructor vacío para inicialización estándar.
     */
    public Producto() {
    }

    /**
     * Constructor completo para la reconstrucción de objetos desde la capa de persistencia.
     * 
     * @param idProducto Identificador único del producto.
     * @param nombreProducto Nombre comercial del artículo.
     * @param precioUnitario Costo de venta al público.
     * @param stock Cantidad actual disponible en inventario.
     * @param rutaImagen Ubicación del archivo de imagen para la interfaz POS.
     * @param categoria Instancia de la categoría a la que pertenece.
     */
    public Producto(int idProducto, String nombreProducto, double precioUnitario, int stock, String rutaImagen, Categoria categoria) {
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.stock = stock;
        this.rutaImagen = rutaImagen;
        this.categoria = categoria;
    }

    //MÉTODOS DE ACCESO (GETTERS Y SETTERS)

    /** @return Clave primaria del producto. */
    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    /** @return Nombre del producto tal como aparecerá en el catálogo. */
    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    /** @return Precio actual de venta por unidad. */
    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    /** @return Existencias disponibles. Importante para validaciones de ventas y apartados. */
    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    /** @return Cadena con la ruta de acceso al icono o fotografía del producto. */
    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    /** @return Objeto Categoria que contiene los detalles de clasificación. */
    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}