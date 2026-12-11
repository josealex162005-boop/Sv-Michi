package svmichi.logica;

import svmichi.dao.CajaDAO;
import java.sql.SQLException;

/**
 * Servicio de Lógica de Negocio para el control de apaertura y cierre de la caja.
 * Implementa las reglas de validación para el flujo diario de efectivo,
 * asegurando que los cortes y aperturas sigan las normativas del sistema.
 * 
 * @author Johan Campos
 * @version 1.0
 */
public class ServicioCaja {
    
    private final CajaDAO cajaDAO;

    /**
     * Inicializa el servicio estableciendo la comunicación con el DAO de caja.
     */
    public ServicioCaja() {
        this.cajaDAO = new CajaDAO();
    }

    /**
     * Verifica si la caja ya fue abierta en la fecha actual.
     * Esta validación es crítica para evitar registros duplicados de fondo inicial.
     * 
     * @return true si ya existe una sesión de caja para hoy.
     * @throws Exception Si ocurre un error de comunicación con la base de datos.
     */
    public boolean existeAperturaHoy() throws Exception {
        try {
            return cajaDAO.existeAperturaHoy();
        } catch (SQLException e) {
            throw new Exception("Error al consultar la base de datos: " + e.getMessage());
        }
    }

    /**
     * Valida el estado del cierre para asegurar que no se procesen ventas 
     * después de haber realizado el corte definitivo.
     * 
     * @return true si ya se registró un monto_corte_real hoy.
     * @throws Exception Error en la capa de persistencia.
     */
    public boolean existeCierreHoy() throws Exception {
        try {
            return cajaDAO.existeCierreHoy();
        } catch (SQLException e) {
            throw new Exception("Error al verificar el estado de cierre: " + e.getMessage());
        }
    }

    /**
     * Procesa la apertura inicial de caja.
     * Aplica la validación de monto positivo según el RNF-08.
     * 
     * @param idUsuario Identificador del colaborador que inicia sesión.
     * @param monto Cantidad de efectivo para cambio (fondo inicial).
     * @return true si la apertura se registró correctamente.
     * @throws Exception Si el monto es negativo o falla la inserción en BD.
     */
    public boolean registrarApertura(int idUsuario, double monto) throws Exception {
        validarMonto(monto); 
        try {
            return cajaDAO.registrarApertura(idUsuario, monto);
        } catch (SQLException e) {
            throw new Exception("Error al registrar apertura en BD: " + e.getMessage());
        }
    }

    /**
     * Calcula el monto teórico que debería existir en caja.
     * Suma apertura + ventas + apartados (anticipos y liquidaciones).
     * 
     * @return double El total esperado por el sistema.
     * @throws Exception Error en el cálculo de agregación SQL.
     */
    public double calcularMontoEsperado() throws Exception {
        try {
            return cajaDAO.obtenerMontoEsperado();
        } catch (SQLException e) {
            throw new Exception("Error al calcular el flujo de efectivo: " + e.getMessage());
        }
    }

    /**
     * Finaliza la sesión de caja del día.
     * Compara el dinero físico contra el esperado para determinar la diferencia (RF-15).
     * 
     * @param montoContado Dinero real en caja reportado por el usuario.
     * @param montoEsperado Valor calculado automáticamente por el sistema.
     * @return true si el corte se guardó con éxito.
     * @throws Exception Si el monto es inválido o falla la base de datos.
     */
    public boolean realizarCorteCaja(double montoContado, double montoEsperado) throws Exception {
        if (montoContado < 0) {
            throw new Exception("El monto contado no puede ser negativo.");
        }

        try {
            return cajaDAO.registrarCierre(montoContado, montoEsperado);
        } catch (SQLException e) {
            throw new Exception("Error en BD: " + e.getMessage());
        }
    }

    /**
     * Motor de validación para valores monetarios.
     * Garantiza que no se procesen cifras negativas en las operaciones de caja.
     * 
     * @param monto Valor a evaluar.
     * @throws Exception Si el monto es menor a cero.
     */
    private void validarMonto(double monto) throws Exception {
        if (monto < 0) {
            throw new Exception("El monto no puede ser un valor negativo.");
        }
    }
}