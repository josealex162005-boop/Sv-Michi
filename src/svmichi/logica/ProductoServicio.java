package svmichi.logica;

import svmichi.dao.ProductoDAO;
import svmichi.model.Producto;
import java.sql.SQLException;
import java.util.List;

/**
 * Capa de Lógica de Negocio para la gestión del inventario.
 * Centraliza las validaciones de integridad y las reglas operativas 
 * antes de interactuar con la persistencia de datos.
 */
public class ProductoServicio {

    private final ProductoDAO productoDAO;

    /**
     * Inicializa el servicio vinculándolo con su respectivo objeto de acceso a datos.
     */
    public ProductoServicio() {
        this.productoDAO = new ProductoDAO();
    }

    /**
     * Procesa el registro de un nuevo producto.
     * Implementa la validación obligatoria de campos según el RNF-13.
     * @param producto Objeto con la información del producto a registrar.
     * @return true si la operación en la base de datos fue exitosa.
     * @throws Exception Si el producto no cumple con las reglas de negocio o falla la inserción.
     */
    public boolean agregarProducto(Producto producto) throws Exception {
        validarProducto(producto);

        boolean exito = productoDAO.registrar(producto);

        if (!exito) {
            throw new Exception("No se pudo registrar el producto en la base de datos.");
        }
        return true;
    }

    /**
     * Procesa la actualización de un producto existente.
     * Verifica la validez del ID antes de proceder con las validaciones de campo.
     * @param producto Objeto con los datos actualizados.
     * @return true si la modificación se realizó correctamente.
     * @throws Exception Si el ID es inválido o no se pudo actualizar el registro.
     */
    public boolean editarProducto(Producto producto) throws Exception {
        if (producto.getIdProducto() <= 0) {
            throw new Exception("ID de producto no válido para edición.");
        }

        validarProducto(producto);

        boolean exito = productoDAO.modificar(producto);
        if (!exito) {
            throw new Exception("No se pudo actualizar el producto. Verifique si el ID existe.");
        }
        return true;
    }

    /**
     * Gestiona la eliminación de un artículo del catálogo.
     * @param idProducto Identificador único del artículo.
     * @return true si la eliminación fue confirmada por el DAO.
     * @throws Exception Si el ID es inválido o el DAO reporta un error.
     */
    public boolean eliminarProducto(int idProducto) throws Exception {
        if (idProducto <= 0) {
            throw new Exception("Debe seleccionar un producto válido para eliminar.");
        }

        boolean exito = productoDAO.eliminar(idProducto);
        if (!exito) {
            throw new Exception("El producto no pudo ser eliminado.");
        }
        return true;
    }

    /**
     * Recupera la lista completa de artículos para su visualización en tablas de inventario.
     * @return List de objetos Producto.
     * @throws SQLException Si ocurre un error en la consulta SQL.
     */
    public List<Producto> obtenerInventario() throws SQLException {
        return productoDAO.listar();
    }

    /**
     * Ejecuta una búsqueda filtrada por nombre para el sistema de apartados.
     * Asegura que el criterio de búsqueda no sea nulo ni esté vacío.
     * @param nombre Cadena de texto para la búsqueda parcial.
     * @return List de productos que coinciden con el nombre proporcionado.
     * @throws Exception Si el criterio está vacío o ocurre un error en la base de datos.
     */
    public List<Producto> buscarProductosPorNombre(String nombre) throws Exception {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("El criterio de búsqueda no puede estar vacío.");
        }
        try {
            return productoDAO.buscarPorNombre(nombre);
        } catch (SQLException e) {
            throw new Exception("Error al buscar productos en el inventario: " + e.getMessage());
        }
    }

    /**
     * Motor de validaciones internas.
     * Verifica que los tipos de datos, obligatoriedad y lógica financiera sean correctos.
     * @param p El producto a validar.
     * @throws Exception Si alguna regla de negocio es violada.
     */
    private void validarProducto(Producto p) throws Exception {
        // Validación de nombres (No nulo o vacío)
        if (p.getNombreProducto() == null || p.getNombreProducto().trim().isEmpty()) {
            throw new Exception("El nombre del producto es obligatorio.");
        }

        // Validación de precio (Debe ser numérico positivo)
        if (p.getPrecioUnitario() <= 0) {
            throw new Exception("El precio unitario debe ser un valor mayor a cero.");
        }

        // Validación de stock (No puede ser negativo)
        if (p.getStock() < 0) {
            throw new Exception("La cantidad en stock no puede ser un número negativo.");
        }

        // Validación de categoría (Tipo de producto)
        if (p.getCategoria() == null || p.getCategoria().getIdCategoria() <= 0) {
            throw new Exception("Debe asignar una categoría válida al producto.");
        }

        // Gestión de imagen por defecto para evitar punteros nulos en la UI
        if (p.getRutaImagen() == null) {
            p.setRutaImagen("default.png");
        }
    }
}