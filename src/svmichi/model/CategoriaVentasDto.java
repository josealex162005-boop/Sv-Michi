package svmichi.model;

/**
 * Objeto de Transferencia de Datos (DTO) para el reporte de ventas por
 * categoría. Esta clase se utiliza exclusivamente para transportar los
 * resultados agrupados de la base de datos hacia el generador de gráficos de
 * pastel (PieChart) en el módulo de reportes.
 */
public class CategoriaVentasDto {

    private final String nombreCategoria;
    private final double totalVendido;

    /**
     * Constructor para inicializar el registro de ventas por categoría.
     *
     * @param nombreCategoria Nombre descriptivo de la categoría consultada.
     * @param totalVendido Sumatoria del monto total de ventas realizadas en
     * dicha categoría.
     */
    public CategoriaVentasDto(String nombreCategoria, double totalVendido) {
        this.nombreCategoria = nombreCategoria;
        this.totalVendido = totalVendido;
    }

    //MÉTODOS DE ACCESO (SOLO LECTURA)
    /**
     * @return El nombre de la categoría para mostrar en la leyenda del gráfico.
     */
    public String getNombreCategoria() {
        return nombreCategoria;
    }

    /**
     * @return El monto acumulado de ventas para calcular la proporción en el
     * gráfico.
     */
    public double getTotalVendido() {
        return totalVendido;
    }
}
