package svmichi;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.SQLException;
import svmichi.ui.InicioSesionUI;
import svmichi.ui.ConfiguracionDBUI; // Importamos tu nueva interfaz modal
import svmichi.logica.UsuarioServicio;
import svmichi.controladores.ControladorLogin;
import svmichi.db.ConexionDB; // Importamos la persistencia dinámica

/**
 * Clase principal de arranque del sistema SV-Michi.
 * Gestiona el Look and Feel, la validación de conectividad local a MySQL
 * y el ciclo de vida inicial de la aplicación.
 * * @author locia
 */
public class SvMichi {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // 1. Estética del Sistema Operativo (Look and Feel)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Aviso: No se pudo cargar el Look and Feel nativo.");
        }

        // 2. Lanzar la aplicación en el hilo de eventos de Swing con validación de BD
        SwingUtilities.invokeLater(() -> {
            try {
                // Intentar conectar de forma silenciosa usando el config.properties
                try {
                    ConexionDB.getConexion();
                } catch (SQLException ex) {
                    System.out.println("Conexión automática fallida. Solicitando configuración de MySQL local...");
                    
                    // Si falla, abrimos el diálogo modal de configuración
                    ConfiguracionDBUI configVentana = new ConfiguracionDBUI(null);
                    configVentana.setVisible(true); // Bloquea el flujo aquí hasta que conecte o cierre
                    
                    // Doble verificación: si el usuario cerró el diálogo sin conectar exitosamente, cerramos el sistema
                    if (ConexionDB.getConexion() == null) {
                        System.exit(0);
                    }
                }

                // --- FLUJO NORMAL DE TU APLICACIÓN ---
                // Si la conexión fue exitosa (ya sea directa o por medio de la UI), cargamos el login
                InicioSesionUI vistaLogin = new InicioSesionUI();
                UsuarioServicio servicio = new UsuarioServicio();
                
                // Inicializar el controlador que gestiona la lógica de autenticación
                new ControladorLogin(vistaLogin, servicio);

                // Hacer visible la pantalla inicial
                vistaLogin.setVisible(true);

            } catch (Exception e) {
                System.err.println("Error crítico al iniciar la aplicación: " + e.getMessage());
                e.printStackTrace();
                System.exit(1);
            }
        });
    }
}