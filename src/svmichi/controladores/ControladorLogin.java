package svmichi.controladores;

import svmichi.model.Usuario;
import svmichi.logica.UsuarioServicio;
import svmichi.ui.InicioSesionUI;
import svmichi.ui.MenuPrincipalUI;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controlador para el inicio de sesion
 * Actúa como intermediario entre la interfaz de inicio de sesión y el servicio 
 * de usuarios, gestionando el flujo de acceso al sistema principal.
 */
public class ControladorLogin {
    private final InicioSesionUI vista;
    private final UsuarioServicio service;

    /**
     * Inicializa el controlador de acceso.
     * 
     * @param vista Ventana de inicio de sesión.
     * @param service Servicio que integra la lógica de validación y BCrypt.
     */
    public ControladorLogin(InicioSesionUI vista, UsuarioServicio service) {
        this.vista = vista;
        this.service = service;

        // Suscripción al evento de login definido en la vista
        this.vista.addLoginListener(new LoginListener());
    }

    /**
     * Manejador de eventos para la acción de inicio de sesión.
     * Implementa validaciones visuales y coordina la transición al menú principal.
     */
    class LoginListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String user = vista.getUsuario();
            String pass = vista.getPassword();

            // 1. Reset de indicadores visuales de error
            vista.setErrorVisual(false, false);
            vista.setMensajeError(" ");

            // 2. Validación de presencia de datos (Capa de Control)
            if (user.isEmpty() || pass.isEmpty()) {
                vista.setMensajeError("Por favor, complete todos los campos.");
                vista.setErrorVisual(user.isEmpty(), pass.isEmpty());
                return;
            }

            try {
                // 3. Delegación de la autenticación a la capa de Servicio (BCrypt)
                Usuario usuarioLogueado = service.login(user, pass);

                if (usuarioLogueado != null) {
                    // ÉXITO: Se instancia el entorno de trabajo del usuario
                    MenuPrincipalUI menu = new MenuPrincipalUI(usuarioLogueado);
                    new ControladorMenu(menu, usuarioLogueado);
                    
                    menu.setVisible(true);
                    vista.dispose(); // Cierre de la ventana de acceso
                } else {
                    // ERROR: Credenciales no válidas
                    vista.setMensajeError("Usuario o contraseña incorrectos.");
                    vista.setErrorVisual(true, true);
                }
            } catch (Exception ex) {
                // EXCEPCIÓN: Fallos técnicos o de conexión con la base de datos
                vista.setMensajeError("Error de sistema: " + ex.getMessage());
            }
        }
    }
}