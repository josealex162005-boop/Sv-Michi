package svmichi.model;

import java.time.LocalDateTime;

/**
 * Entidad que representa la cabecera de una transacción comercial en el sistema SV-Michi.
 * Almacena los datos generales de la venta, incluyendo la auditoría de tiempo, 
 * los totales financieros y la identificación del cajero responsable.
 */
public class Venta {

    private int idVenta;
    private LocalDateTime fechaHora;
    private double montoTotal;
    private double efectivoRecibido;
    private double cambioDado;
    private Usuario usuario; // El cajero que realizó la operación

    /**
     * Constructor vacío para inicializaciones genéricas.
     */
    public Venta() {
    }

    /**
     * Constructor completo para facilitar la creación de registros desde la capa DAO.
     * 
     * @param idVenta Identificador único de la venta.
     * @param fechaHora Marca de tiempo exacta de la transacción.
     * @param montoTotal Sumatoria final de los artículos vendidos.
     * @param efectivoRecibido Cantidad de dinero entregada por el cliente.
     * @param cambioDado Monto devuelto al cliente (Efectivo - Total).
     * @param usuario Instancia del Usuario que operó la caja.
     */
    public Venta(int idVenta, LocalDateTime fechaHora, double montoTotal, double efectivoRecibido, double cambioDado, Usuario usuario) {
        this.idVenta = idVenta;
        this.fechaHora = fechaHora;
        this.montoTotal = montoTotal;
        this.efectivoRecibido = efectivoRecibido;
        this.cambioDado = cambioDado;
        this.usuario = usuario;
    }

    //MÉTODOS DE ACCESO (GETTERS Y SETTERS)

    /** @return Clave primaria del registro de venta. */
    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    /** @return Fecha y hora de captura del registro. */
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    /** @return Valor total de la venta después de impuestos y descuentos. */
    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }

    /** @return El monto físico recibido en efectivo. */
    public double getEfectivoRecibido() {
        return efectivoRecibido;
    }

    public void setEfectivoRecibido(double efectivoRecibido) {
        this.efectivoRecibido = efectivoRecibido;
    }

    /** @return El remanente entregado al cliente. */
    public double getCambioDado() {
        return cambioDado;
    }

    public void setCambioDado(double cambioDado) {
        this.cambioDado = cambioDado;
    }

    /** @return Objeto Usuario que permite identificar al responsable de la transacción. */
    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}