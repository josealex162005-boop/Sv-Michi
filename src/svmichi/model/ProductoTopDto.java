package svmichi.model;

/**
 * Objeto de Transferencia de Datos (DTO) para el reporte de productos más vendidos.
 * Esta clase se utiliza exclusivamente para transportar la información procesada
 * de la base de datos hacia el generador de gráficos de barras (BarChart) 
 * en el módulo de reportes estadísticos.
 */
public class ProductoTopDto {

    private final String nombreProducto;
    private final int cantidadVendida;

    /**
     * Constructor para inicializar un registro de rendimiento de producto.
     * 
     * @param nombreProducto Nombre comercial del artículo consultado.
     * @param cantidadVendida Sumatoria de las unidades desplazadas en el periodo seleccionado.
     */
    public ProductoTopDto(String nombreProducto, int cantidadVendida) {
        this.nombreProducto = nombreProducto;
        this.cantidadVendida = cantidadVendida;
    }

    //MÉTODOS DE ACCESO (SOLO LECTURA)

    /** @return El nombre del producto para etiquetar el eje correspondiente en el gráfico. */
    public String getNombreProducto() { 
        return nombreProducto; 
    }

    /** @return El volumen total de ventas para determinar la magnitud de la barra en el gráfico. */
    public int getCantidadVendida() { 
        return cantidadVendida; 
    }
}