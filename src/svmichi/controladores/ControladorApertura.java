package svmichi.controladores;

import svmichi.model.Usuario;
import svmichi.ui.PanelAperturaCajaUI;
import svmichi.logica.ServicioCaja;
import javax.swing.*;
import java.awt.Frame;

/**
 * Controlador para la Apertura de Caja.
 * Sincronizado con la tabla 'caja_sesiones' y el ServicioCaja.
 */
public class ControladorApertura {

    private final PanelAperturaCajaUI vista;
    private final Usuario usuarioLogueado;
    private final ServicioCaja servicioCaja;

    public ControladorApertura(PanelAperturaCajaUI vista, Usuario usuario) {
        this.vista = vista;
        this.usuarioLogueado = usuario;
        this.servicioCaja = new ServicioCaja();

        initEvents();
        verificarEstadoInicial();
    }

    private void initEvents() {
        // Acción del botón Guardar
        vista.getBtnGuardarApertura().addActionListener(e -> procesarApertura());
        
        // Permitir guardar al presionar Enter en el campo de monto
        vista.getTxtMontoInicial().addActionListener(e -> procesarApertura());
    }

    /**
     * Verifica al cargar el panel si la caja ya fue abierta para bloquear la UI de inmediato.
     */
    private void verificarEstadoInicial() {
        try {
            if (servicioCaja.existeAperturaHoy()) {
                bloquearPantallaApertura();
            }
        } catch (Exception e) {
            System.err.println("Error al verificar estado inicial de caja: " + e.getMessage());
        }
    }

    /**
     * Lógica principal para validar y registrar la apertura de caja.
     */
    private void procesarApertura() {
        String montoStr = vista.getTxtMontoInicial().getText().trim();

        try {
            // 1. Validaciones de entrada
            if (montoStr.isEmpty()) {
                throw new Exception("Por favor, ingrese un monto inicial.");
            }

            double monto = Double.parseDouble(montoStr);
            if (monto < 0) {
                throw new Exception("El monto inicial no puede ser un valor negativo.");
            }

            // 2. RESTRICCIÓN: Verificar disponibilidad en la tabla caja_sesiones
            if (servicioCaja.existeAperturaHoy()) {
                JOptionPane.showMessageDialog(vista, 
                    "<html><div style='text-align: center;'><b>Acceso Denegado</b><br>" +
                    "Ya se registró una apertura de caja para la fecha actual.</div></html>", 
                    "Sesión ya existente", JOptionPane.WARNING_MESSAGE);
                bloquearPantallaApertura();
                return;
            }

            // 3. Confirmación Estética usando el diálogo de la Vista
            Frame parent = (Frame) SwingUtilities.getWindowAncestor(vista);
            boolean confirmado = PanelAperturaCajaUI.mostrarConfirmacionApertura(parent, String.format("%.2f", monto));

            if (confirmado) {
                // 4. Registro en BD (fk_usuario y monto_apertura)
                boolean exito = servicioCaja.registrarApertura(usuarioLogueado.getIdUsuario(), monto);

                if (exito) {
                    JOptionPane.showMessageDialog(vista, 
                        "¡Turno iniciado con éxito!\nLa caja ha sido registrada.", 
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    
                    bloquearPantallaApertura();
                } else {
                    throw new Exception("Error interno: No se pudo registrar la apertura en la base de datos.");
                }
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "El monto ingresado no es un número válido.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Limpia y deshabilita la entrada para cumplir con la restricción de una apertura por día.
     */
    private void bloquearPantallaApertura() {
        vista.getTxtMontoInicial().setText("");
        vista.getTxtMontoInicial().setEditable(false);
        vista.getBtnGuardarApertura().setEnabled(false);
        vista.getBtnGuardarApertura().setText("CAJA ABIERTA HOY");
    }
}