package svmichi.controladores;

import svmichi.ui.*;
import svmichi.logica.ServicioAutorizacion;
import svmichi.model.Usuario;
import java.util.List;

/**
 * Controlador principal de la arquitectura de navegación.
 * Se encarga de la construcción dinámica del entorno de trabajo del usuario,
 * instanciando los paneles y sus respectivos controladores basándose en 
 * los permisos otorgados por el Servicio de Autorización.
 */
public class ControladorMenu {
    private final MenuPrincipalUI vista;
    private final Usuario usuario;
    private final ServicioAutorizacion authService;

    /**
     * Inicializa el orquestador del menú principal.
     * 
     * @param vista El marco principal (JFrame) de la aplicación.
     * @param usuario El objeto de sesión con los datos y rol del colaborador.
     */
    public ControladorMenu(MenuPrincipalUI vista, Usuario usuario) {
        this.vista = vista;
        this.usuario = usuario;
        this.authService = new ServicioAutorizacion();
        
        configurarMenu();
    }

    /**
     * Coordina la creación de componentes y la vinculación con controladores.
     * Implementa un sistema de registro de paneles mediante CardLayout para 
     * permitir una navegación fluida sin recargar ventanas.
     */
    private void configurarMenu() {
        // 1. Registro del módulo de aterrizaje (Home)
        vista.registrarPanel(new PanelBienvenidaUI(), "Bienvenida");

        // 2. Consulta de privilegios según el rol asignado en la BD
        String nombreRol = usuario.getRol().getNombreRol();
        List<ServicioAutorizacion.OpcionMenu> opciones = authService.obtenerOpcionesPorRol(nombreRol);

        // 3. Inyección dinámica de módulos autorizados
        for (ServicioAutorizacion.OpcionMenu op : opciones) {
            vista.agregarBotonMenu(op.icono, op.titulo, op.idPanel);
            
            // Factoría de controladores: Vincula cada panel con su lógica de negocio
            switch (op.idPanel) {
                case "Inventario": 
                    PanelInventarioUI pnlInv = new PanelInventarioUI(usuario);
                    new ControladorInventario(pnlInv, usuario);
                    vista.registrarPanel(pnlInv, "Inventario"); 
                    break;
                    
                case "Usuarios": 
                    PanelUsuariosUI pnlUser = new PanelUsuariosUI(usuario);
                    new ControladorUsuarios(pnlUser, usuario); 
                    vista.registrarPanel(pnlUser, "Usuarios"); 
                    break;
                    
                case "Ventas":
                    PanelVentasUI pnlVentas = new PanelVentasUI(usuario);
                    new ControladorVentas(pnlVentas, usuario); 
                    vista.registrarPanel(pnlVentas, "Ventas");
                    break;

                case "AperturaCaja":
                    PanelAperturaCajaUI pnlApertura = new PanelAperturaCajaUI(usuario);
                    new ControladorApertura(pnlApertura, usuario);
                    vista.registrarPanel(pnlApertura, "AperturaCaja");
                    break;
                    
                case "Apartados":
                    PanelApartadosUI pnlApartados = new PanelApartadosUI(usuario);
                    new ControladorApartados(pnlApartados, usuario);
                    vista.registrarPanel(pnlApartados, "Apartados");
                    break;

                case "CorteCaja":
                    PanelCorteCajaUI pnlCorte = new PanelCorteCajaUI(usuario);
                    new ControladorCorteCaja(pnlCorte, usuario);
                    vista.registrarPanel(pnlCorte, "CorteCaja");
                    break;

                case "Reportes":
                    PanelReportesUI pnlReportes = new PanelReportesUI(usuario);
                    new ControladorReportes(pnlReportes, usuario);
                    vista.registrarPanel(pnlReportes, "Reportes");
                    break;
            }
        }

        // 4. Establecer la vista inicial del sistema
        vista.mostrarPanel("Bienvenida");
    }
}