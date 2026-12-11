package svmichi.logica;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio encargado de gestionar los permisos de navegación en el sistema.
 * Define qué módulos de la interfaz son visibles y accesibles para cada usuario
 * basándose en su rol asignado.
 */
public class ServicioAutorizacion {
    
    /**
     * Estructura de datos interna para representar un elemento del menú lateral.
     */
    public static class OpcionMenu {
        public String icono, titulo, idPanel;

        /**
         * @param icono Ruta del recurso gráfico (.png).
         * @param titulo Texto descriptivo que verá el usuario.
         * @param idPanel Identificador único para el CardLayout de la vista principal.
         */
        public OpcionMenu(String icono, String titulo, String idPanel) {
            this.icono = icono; 
            this.titulo = titulo; 
            this.idPanel = idPanel;
        }
    }

    /**
     * Filtra y retorna las opciones de menú permitidas según el rol proporcionado.
     * Implementa la lógica de segregación de funciones: los cajeros solo acceden a 
     * módulos operativos, mientras que los administradores gestionan el sistema.
     * 
     * @param nombreRol Etiqueta del rol del usuario (ej. "Administrador", "Cajero").
     * @return List de objetos OpcionMenu autorizados.
     */
    public List<OpcionMenu> obtenerOpcionesPorRol(String nombreRol) {
        List<OpcionMenu> opciones = new ArrayList<>();
        
        //OPCIONES GLOBALES (Acceso para todos los roles)
        opciones.add(new OpcionMenu("/Resources/Iconos/Ventas.png", "Ventas", "Ventas"));
        opciones.add(new OpcionMenu("/Resources/Iconos/Apartados.png", "Sistema de apartados", "Apartados"));

        // OPCIONES EXCLUSIVAS (Solo nivel Administrador)
        if (nombreRol.equalsIgnoreCase("Administrador") || nombreRol.equalsIgnoreCase("Admin")) {
            opciones.add(new OpcionMenu("/Resources/Iconos/Inventario.png", "Inventario", "Inventario"));
            opciones.add(new OpcionMenu("/Resources/Iconos/Reporte.png", "Reporte de ventas", "Reportes"));
            opciones.add(new OpcionMenu("/Resources/Iconos/Usuarios.png", "Usuarios", "Usuarios"));
            opciones.add(new OpcionMenu("/Resources/Iconos/Apertura.png", "Apertura de caja", "AperturaCaja"));
            opciones.add(new OpcionMenu("/Resources/Iconos/Corte.png", "Corte de caja", "CorteCaja"));
        }
        
        return opciones;
    }
}