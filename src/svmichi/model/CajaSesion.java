package svmichi.model;

import java.time.LocalDate;

/**
 * Gestiona el flujo de efectivo diario por usuario.
 * Permite calcular diferencias entre el monto esperado y el real.
 */
public class CajaSesion {

    private int idSesion;
    private LocalDate fecha;
    private double montoApertura;
    private double montoCorteReal;
    private double montoEsperado;
    private double diferencia;
    private Usuario usuario;

    public CajaSesion() {
    }

    // Getters y Setters (Omitidos por brevedad, pero deben incluirse todos)
    public int getIdSesion() {
        return idSesion;
    }

    public void setIdSesion(int idSesion) {
        this.idSesion = idSesion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public double getMontoApertura() {
        return montoApertura;
    }

    public void setMontoApertura(double montoApertura) {
        this.montoApertura = montoApertura;
    }

    public double getMontoCorteReal() {
        return montoCorteReal;
    }

    public void setMontoCorteReal(double montoCorteReal) {
        this.montoCorteReal = montoCorteReal;
    }

    public double getMontoEsperado() {
        return montoEsperado;
    }

    public void setMontoEsperado(double montoEsperado) {
        this.montoEsperado = montoEsperado;
    }

    public double getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(double diferencia) {
        this.diferencia = diferencia;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
