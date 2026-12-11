package svmichi.model;

import java.time.LocalDate;

/**
 * Representa la entidad de un Apartado en el sistema SV-Michi. Esta clase
 * funciona como un DTO (Data Transfer Object) para transportar la información
 * de un registro de apartado entre las capas de Datos, Lógica y UI.
 */
public class Apartado {

    private int idApartado;
    private String nombreCliente;
    private LocalDate fechaInicio;
    private double pagoInicial;
    private double montoRestante;
    private String estado; // Pendiente o Liquidado
    private Producto producto; // Asociación con la entidad Producto
    private Usuario usuario;   // Asociación con el Usuario que registró el apartado

    /**
     * Constructor vacío necesario para frameworks de mapeo o inicializaciones
     * manuales.
     */
    public Apartado() {
    }

    /**
     * Constructor completo para facilitar la creación de objetos desde la capa
     * DAO.
     */
    public Apartado(int idApartado, String nombreCliente, LocalDate fechaInicio, double pagoInicial, double montoRestante, String estado, Producto producto, Usuario usuario) {
        this.idApartado = idApartado;
        this.nombreCliente = nombreCliente;
        this.fechaInicio = fechaInicio;
        this.pagoInicial = pagoInicial;
        this.montoRestante = montoRestante;
        this.estado = estado;
        this.producto = producto;
        this.usuario = usuario;
    }

    // --- MÉTODOS DE ACCESO (GETTERS Y SETTERS) ---
    /**
     * @return ID único del registro en la base de datos.
     */
    public int getIdApartado() {
        return idApartado;
    }

    public void setIdApartado(int idApartado) {
        this.idApartado = idApartado;
    }

    /**
     * @return Nombre completo del cliente que realiza el apartado.
     */
    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    /**
     * @return Fecha en la que se registró el apartado inicialmente.
     */
    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    /**
     * @return Monto entregado por el cliente al momento de apartar (mínimo
     * 25%).
     */
    public double getPagoInicial() {
        return pagoInicial;
    }

    public void setPagoInicial(double pagoInicial) {
        this.pagoInicial = pagoInicial;
    }

    /**
     * @return Saldo que el cliente aún debe cubrir para liquidar el producto.
     */
    public double getMontoRestante() {
        return montoRestante;
    }

    public void setMontoRestante(double montoRestante) {
        this.montoRestante = montoRestante;
    }

    /**
     * @return Estado actual del proceso ("Pendiente", "Liquidado").
     */
    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * @return Objeto Producto asociado a este apartado.
     */
    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    /**
     * @return Objeto Usuario (empleado/administrador) que gestionó la transacción.
     */
    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
