package svmichi.controladores;

import svmichi.logica.UsuarioServicio;
import svmichi.model.Usuario;
import svmichi.model.Rol;
import svmichi.ui.PanelUsuariosUI;
import svmichi.ui.BotonesUsuarioUI;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.Frame;
import java.util.List;

/**
 * Controlador para el módulo de Administración de Usuarios (MO-08).
 * Gestiona el ciclo de vida de los colaboradores, aplicando reglas de 
 * integridad y seguridad en el manejo de credenciales.
 */
public class ControladorUsuarios {
    private final PanelUsuariosUI vista;
    private final UsuarioServicio servicio;
    private final Usuario adminLogueado; // Contexto de sesión para restricciones de seguridad

    /**
     * Inicializa el controlador y carga la nómina completa de usuarios.
     * * @param vista El panel de interfaz para la gestión de usuarios.
     * @param adminLogueado El administrador en sesión para validar restricciones.
     */
    public ControladorUsuarios(PanelUsuariosUI vista, Usuario adminLogueado) {
        this.vista = vista;
        this.adminLogueado = adminLogueado;
        this.servicio = new UsuarioServicio();
        
        initEvents();
        cargarTabla(""); 
    }

    /**
     * Configura los escuchadores para la búsqueda en tiempo real y acciones CRUD.
     */
    private void initEvents() {
        // Buscador dinámico por nombre, apellido o nombre de usuario
        vista.getTxtBuscador().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });

        vista.getBtnAgregar().addActionListener(e -> prepararRegistro());
        vista.getBtnEditar().addActionListener(e -> prepararEdicion());
        vista.getBtnEliminar().addActionListener(e -> prepararEliminacion());
    }

    /**
     * Despliega el diálogo para el registro de un nuevo colaborador.
     */
    private void prepararRegistro() {
        BotonesUsuarioUI popup = new BotonesUsuarioUI((Frame) javax.swing.SwingUtilities.getWindowAncestor(vista));
        popup.setModoEdicion(false);
        
        popup.getBtnGuardar().addActionListener(e -> {
            try {
                Usuario nuevo = validarYCapturar(popup, null);
                if (servicio.registrarUsuario(nuevo)) {
                    JOptionPane.showMessageDialog(popup, "¡Usuario registrado con éxito!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    popup.dispose(); 
                    cargarTabla(""); 
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(popup, ex.getMessage(), "Atención", JOptionPane.WARNING_MESSAGE);
            }
        });
        popup.setVisible(true);
    }

    /**
     * Recupera y carga los datos del usuario seleccionado para su modificación.
     */
    private void prepararEdicion() {
        int fila = vista.getTablaUsuarios().getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Seleccione un usuario para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idUsuario = (int) vista.getTablaUsuarios().getValueAt(fila, 0);
        
        try {
            List<Usuario> listaActual = servicio.listarUsuarios();
            Usuario usuarioAEditar = listaActual.stream()
                    .filter(u -> u.getIdUsuario() == idUsuario)
                    .findFirst()
                    .orElse(null);

            if (usuarioAEditar == null) return;

            BotonesUsuarioUI popup = new BotonesUsuarioUI((Frame) javax.swing.SwingUtilities.getWindowAncestor(vista));
            popup.setModoEdicion(true);

            popup.getTxtNombre().setText(usuarioAEditar.getNombre());
            popup.getTxtApellido().setText(usuarioAEditar.getApellido());
            popup.getTxtUsuario().setText(usuarioAEditar.getUsername());
            popup.getCmbRol().setSelectedItem(usuarioAEditar.getRol().getNombreRol());

            popup.getBtnGuardar().addActionListener(e -> {
                try {
                    Usuario editado = validarYCapturar(popup, usuarioAEditar);
                    if (servicio.actualizarUsuario(editado)) {
                        JOptionPane.showMessageDialog(popup, "Usuario actualizado correctamente.");
                        popup.dispose();
                        cargarTabla("");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(popup, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            popup.setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error al recuperar datos: " + ex.getMessage());
        }
    }

    /**
     * Ejecuta la eliminación de un usuario aplicando restricciones de seguridad (RNF).
     */
    private void prepararEliminacion() {
        int fila = vista.getTablaUsuarios().getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Por favor, seleccione un usuario de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idSeleccionado = (int) vista.getTablaUsuarios().getValueAt(fila, 0);
        String nombreCompleto = vista.getTablaUsuarios().getValueAt(fila, 1).toString() + " " + 
                               vista.getTablaUsuarios().getValueAt(fila, 2).toString();

        // RESTRICCIÓN CRÍTICA: Prevenir el bloqueo accidental del sistema al eliminar al admin en sesión
        if (idSeleccionado == adminLogueado.getIdUsuario()) {
            JOptionPane.showMessageDialog(vista, "No puedes eliminar tu propia cuenta mientras estás en sesión.", "Restricción de seguridad", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Frame parent = (Frame) javax.swing.SwingUtilities.getWindowAncestor(vista);
        if (BotonesUsuarioUI.mostrarConfirmacionEliminar(parent, nombreCompleto)) {
            try {
                if (servicio.eliminarUsuario(idSeleccionado)) {
                    JOptionPane.showMessageDialog(vista, "El usuario ha sido eliminado permanentemente.");
                    cargarTabla(""); 
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(vista, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Valida la integridad de los datos del formulario y mapea los resultados al modelo.
     * Envía la contraseña en texto plano para que la capa de Servicio aplique el hashing.
     */
    private Usuario validarYCapturar(BotonesUsuarioUI popup, Usuario base) throws Exception {
        String nombre = popup.getTxtNombre().getText().trim();
        String apellido = popup.getTxtApellido().getText().trim();
        String usuarioTxt = popup.getTxtUsuario().getText().trim();
        
        // CORRECCIÓN CRÍTICA 1: Usamos la función de extracción segura que agregamos a la vista
        String pass = popup.getPasswordIngresada(); 
        Object selectedRol = popup.getCmbRol().getSelectedItem();

        if (nombre.isEmpty() || apellido.isEmpty()) throw new Exception("Nombre y Apellido son obligatorios.");
        if (selectedRol == null) throw new Exception("Debe seleccionar un rol.");

        // Validación de caracteres permitidos para nombres
        if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$") || !apellido.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")) {
            throw new Exception("El nombre o apellido contiene caracteres no permitidos.");
        }

        Usuario u = (base == null) ? new Usuario() : base;
        u.setNombre(nombre);
        u.setApellido(apellido);
        u.setUsername(usuarioTxt);
        
        String rolTxt = selectedRol.toString();
        u.setRol(new Rol(rolTxt.equalsIgnoreCase("Admin") ? 1 : 2, rolTxt));
        
        // CORRECCIÓN CRÍTICA 2: Quitamos el hashing redundante de este controlador. 
        // Pasamos el texto plano y permitimos que UsuarioServicio gestione BCrypt limpiamente.
        if (!pass.isEmpty()) {
            u.setPassword(pass); 
        } else if (base == null) {
            throw new Exception("La contraseña es obligatoria para nuevos registros.");
        } else {
            u.setPassword(""); // En edición, una clave vacía le indica al servicio conservar el hash actual
        }

        return u;
    }

    private void filtrar() {
        cargarTabla(vista.getTxtBuscador().getText());
    }

    /**
     * Renderiza los datos en la tabla de la interfaz aplicando el filtro de búsqueda.
     */
    public void cargarTabla(String filtro) {
        try {
            List<Usuario> lista = servicio.filtrarUsuarios(filtro);
            DefaultTableModel modelo = vista.getModeloTabla();
            modelo.setRowCount(0);
            for (Usuario u : lista) {
                modelo.addRow(new Object[]{
                    u.getIdUsuario(), 
                    u.getNombre(), 
                    u.getApellido(), 
                    u.getUsername(), 
                    u.getRol().getNombreRol()
                });
            }
        } catch (Exception e) {
            // Manejo silencioso en carga inicial de tabla
        }
    }
}