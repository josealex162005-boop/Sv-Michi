package svmichi.logica;

import svmichi.dao.ApartadosDAO;
import java.sql.SQLException;
import java.util.List;

/**
 * Servicio de Lógica de Negocio para la gestión de Apartados.
 * Implementa las reglas de cálculo de pagos iniciales, validaciones de montos 
 * y actúa como puente entre la interfaz de usuario y la persistencia.

 */
public class ServicioApartado {

    private final ApartadosDAO apartadosDAO;

    /**
     * Inicializa el servicio instanciando su respectivo DAO.
     */
    public ServicioApartado() {
        this.apartadosDAO = new ApartadosDAO();
    }

    /**
     * Procesa la creación de un nuevo registro de apartado.
     * Valida que el pago inicial cumpla con la normativa interna (mínimo 25%).
     *
     * @param nombreCliente Identificación del cliente.
     * @param precioTotal Valor actual del producto en el catálogo.
     * @param pagoRecibido Monto que el cliente entrega físicamente.
     * @param fkProducto ID del artículo a separar del inventario.
     * @param fkUsuario ID del colaborador que procesa la operación.
     * @return true si el registro y el descuento de stock fueron exitosos.
     * @throws Exception Si el pago es insuficiente o existen fallos en la base de datos.
     */
    public boolean registrarNuevoApartado(String nombreCliente, double precioTotal, double pagoRecibido, int fkProducto, int fkUsuario) throws Exception {
        // Validación de integridad de datos
        if (nombreCliente == null || nombreCliente.trim().isEmpty()) {
            throw new Exception("El nombre del cliente es obligatorio.");
        }

        // Asegura la recepción mínima del 25% del valor total
        double minimoRequerido = calcularPagoInicialRequerido(precioTotal);
        if (pagoRecibido < minimoRequerido) {
            throw new Exception("El pago inicial debe ser al menos del 25% ($" + String.format("%.2f", minimoRequerido) + ").");
        }

        // Cálculo del saldo pendiente basado en el pago real recibido
        double montoRestante = precioTotal - pagoRecibido;

        try {
            return apartadosDAO.registrarApartado(nombreCliente, pagoRecibido, montoRestante, fkProducto, fkUsuario);
        } catch (SQLException e) {
            throw new Exception("Error al registrar el apartado en la base de datos: " + e.getMessage());
        }
    }

    /**
     * Recupera el listado general de apartados para su visualización en tablas.
     * 
     * @return List de Object[] conteniendo los datos combinados de apartados y productos.
     * @throws Exception Si falla la comunicación con la capa de datos.
     */
    public List<Object[]> obtenerListaMaestra() throws Exception {
        try {
            return apartadosDAO.consultarTodosLosApartados();
        } catch (SQLException e) {
            throw new Exception("Error al consultar la base de datos: " + e.getMessage());
        }
    }

    /**
     * Gestiona la liquidación final de un apartado.
     * Cambia el estado a 'Liquidado' y registra el ingreso del monto restante.
     * 
     * @param idApartado Identificador del registro a liquidar.
     * @return true si la operación se completó con éxito.
     * @throws Exception Si el apartado no existe o hay error en la capa DAO.
     */
    public boolean liquidarApartadoCompletamente(int idApartado) throws Exception {
        try {
            boolean exito = apartadosDAO.liquidarApartado(idApartado);
            if (!exito) {
                throw new Exception("No se pudo procesar la liquidación. El apartado podría no existir.");
            }
            return true;
        } catch (SQLException e) {
            throw new Exception("Error en capa de datos: " + e.getMessage());
        }
    }

    /**
     * Permite la edición administrativa del nombre del cliente en un registro.
     * 
     * @param idApartado ID del apartado.
     * @param nuevoNombre Nuevo nombre a asignar.
     * @return true si la modificación fue aplicada.
     * @throws Exception Si el nombre es inválido o falla la persistencia.
     */
    public boolean editarApartado(int idApartado, String nuevoNombre) throws Exception {
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            throw new Exception("El nombre no puede estar vacío.");
        }
        try {
            return apartadosDAO.modificarApartado(idApartado, nuevoNombre);
        } catch (SQLException e) {
            throw new Exception("Error al editar el registro: " + e.getMessage());
        }
    }

    /**
     * Calcula el umbral mínimo del 25% requerido para iniciar un apartado.
     * 
     * @param precioTotal Valor base del producto.
     * @return El monto mínimo que debe abonar el cliente.
     */
    public double calcularPagoInicialRequerido(double precioTotal) {
        return precioTotal * 0.25;
    }
}