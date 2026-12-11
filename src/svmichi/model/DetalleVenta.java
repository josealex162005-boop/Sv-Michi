package svmichi.model;

/**
 * Entidad que representa una línea de artículo dentro de una transacción de
 * venta. Esta clase desglosa los productos vendidos, permitiendo asociar
 * múltiples artículos a una sola cabecera de venta.
 */
public class DetalleVenta {

    private int idDetalle;
    private Venta venta; // Asociación con la cabecera (maestro-detalle)
    private Producto producto; // Referencia al producto específico
    private int cantidad;
    private double precioVenta; // Precio capturado al momento de la transacción

    /**
     * Constructor vacío para inicializaciones dinámicas.
     */
    public DetalleVenta() {
    }

    /**
     * Constructor completo para facilitar la persistencia y recuperación de
     * datos.
     *
     * @param idDetalle Identificador único de la línea de detalle.
     * @param venta Objeto Venta al que pertenece este artículo.
     * @param producto Objeto Producto que fue adquirido.
     * @param cantidad Unidades vendidas del producto.
     * @param precioVenta El precio unitario acordado en el momento de la venta.
     */
    public DetalleVenta(int idDetalle, Venta venta, Producto producto, int cantidad, double precioVenta) {
        this.idDetalle = idDetalle;
        this.venta = venta;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioVenta = precioVenta;
    }

    // MÉTODOS DE ACCESO (GETTERS Y SETTERS)
    /**
     * @return Clave primaria del detalle de la venta.
     */
    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    /**
     * @return La instancia de la Venta (cabecera) asociada.
     */
    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    /**
     * @return La instancia del Producto vendido.
     */
    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    /**
     * @return Cantidad de unidades de este artículo en la venta.
     */
    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    /**
     * @return El precio unitario registrado durante la compra. Nota: Este valor
     * es histórico y no debe confundirse con el precio actual del catálogo.
     */
    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }
}
