package svmichi.controladores;

import svmichi.model.Usuario;
import svmichi.ui.PanelCorteCajaUI;
import svmichi.logica.ServicioCaja;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Controlador para la gestión del Corte de Caja.
 * Conecta la lógica de negocio con la interfaz visual y se actualiza dinámicamente.
 * Incluye validaciones de seguridad para evitar montos negativos.
 */
public class ControladorCorteCaja {
    private final PanelCorteCajaUI vista;
    private final ServicioCaja servicioCaja;
    private double montoEsperado = 0;

    public ControladorCorteCaja(PanelCorteCajaUI vista, Usuario usuario) {
        this.vista = vista;
        this.servicioCaja = new ServicioCaja();
        
        initEvents();
        refrescarDatos(); // Carga inicial
    }

    /**
     * Método público para recalcular todo. 
     * Valida apertura, calcula ingresos en tiempo real y verifica si ya hay corte.
     */
    public void refrescarDatos() {
        try {
            // 1. VALIDACIÓN: ¿Ya se abrió la caja hoy?
            if (!servicioCaja.existeAperturaHoy()) {
                vista.getLblMontoEsperado().setText("$0.00");
                vista.getBtnCerrarCaja().setEnabled(false);
                vista.getTxtEfectivoContado().setEditable(false);
                vista.getTxtEfectivoContado().setText("");
                vista.actualizarDiferencia(0, 0); // Resetea visualmente a 0
                
                JOptionPane.showMessageDialog(vista, "Aún no se ha realizado la apertura de caja el día de hoy.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return; // Detenemos la ejecución aquí
            }

            // 2. Obtenemos el cálculo automático y actualizado del sistema
            montoEsperado = servicioCaja.calcularMontoEsperado();
            vista.getLblMontoEsperado().setText(String.format("$%.2f", montoEsperado));
            
            // 3. Verificamos si ya existe un cierre para bloquear la interfaz
            if (servicioCaja.existeCierreHoy()) {
                vista.getBtnCerrarCaja().setEnabled(false);
                vista.getBtnCerrarCaja().setText("CIERRE YA REALIZADO");
                vista.getTxtEfectivoContado().setEditable(false);
                vista.getTxtEfectivoContado().setText("---");
                vista.actualizarDiferencia(0, 0);
            } else {
                // Si la caja está abierta y no cerrada, reactivamos los controles
                vista.getBtnCerrarCaja().setEnabled(true);
                vista.getBtnCerrarCaja().setText("REALIZAR CIERRE DE CAJA");
                vista.getTxtEfectivoContado().setEditable(true);
                
                // Forzamos actualización visual si el usuario ya había escrito algo
                String texto = vista.getTxtEfectivoContado().getText().trim();
                if (!texto.isEmpty() && !texto.equals("---")) {
                    try {
                        double contado = Double.parseDouble(texto);
                        vista.actualizarDiferencia(montoEsperado, contado);
                    } catch (NumberFormatException e) {
                        // Ignorar si el formato es inválido durante el refresco
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error al cargar datos de caja: " + e.getMessage());
        }
    }

    private void initEvents() {
        // ACTUALIZACIÓN DINÁMICA AL ENTRAR AL PANEL
        vista.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refrescarDatos();
            }
        });

        // ACTUALIZACIÓN EN TIEMPO REAL DE GANANCIA/PÉRDIDA
        vista.getTxtEfectivoContado().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                try {
                    String texto = vista.getTxtEfectivoContado().getText().trim();
                    if (texto.isEmpty()) {
                        vista.actualizarDiferencia(montoEsperado, 0);
                        return;
                    }
                    double contado = Double.parseDouble(texto);
                    // Lógica visual personalizada (Rojo para pérdida, Verde para ganancia)
                    vista.actualizarDiferencia(montoEsperado, contado);
                } catch (NumberFormatException ex) {
                    // Evitar que el programa falle si ingresan caracteres no numéricos
                }
            }
        });

        // EJECUCIÓN DEL CIERRE CON EL NUEVO DIÁLOGO
        vista.getBtnCerrarCaja().addActionListener(e -> {
            try {
                String texto = vista.getTxtEfectivoContado().getText().trim();
                if (texto.isEmpty()) throw new Exception("Debe ingresar el monto contado físicamente en caja.");
                
                double contado = Double.parseDouble(texto);
                
                // RESTRICCIÓN: Evitar números negativos
                if (contado < 0) {
                    throw new Exception("El monto contado no puede ser un número negativo.");
                }
                
                // Formateamos los textos para el diálogo estético
                String strEsperado = String.format("$%.2f", montoEsperado);
                String strContado = String.format("$%.2f", contado);
                
                Frame parent = (Frame) SwingUtilities.getWindowAncestor(vista);
                
                // Llamamos a tu nuevo cuadro de diálogo personalizado
                if (PanelCorteCajaUI.mostrarConfirmacionCierre(parent, strEsperado, strContado)) {
                    
                    // Enviamos ambos montos al servicio para persistencia
                    if (servicioCaja.realizarCorteCaja(contado, montoEsperado)) {
                        JOptionPane.showMessageDialog(vista, "¡Corte de caja registrado exitosamente!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        refrescarDatos(); // Bloquea los campos instantáneamente
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(vista, "Por favor, ingrese un valor numérico válido.", "Error de formato", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(vista, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}