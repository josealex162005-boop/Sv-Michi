
package svmichi.db;
 
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
 
/**
 * Capa de Persistencia - Gestión de Base de Datos (MySQL).
 * Lee las credenciales desde config.properties; si no existe lo crea con
 * root / josealex14 por defecto.
 */
public class ConexionDB {
 
    private static final String URL =
        "jdbc:mysql://localhost:3306/sv_michi"
        + "?serverTimezone=America/Mexico_City"
        + "&useSSL=false&allowPublicKeyRetrieval=true"
        + "&useUnicode=true&characterEncoding=UTF-8";
    private static final String ARCHIVO_CONFIG = "config.properties";
    private static final String USUARIO_DEFECTO = "root";
    private static final String PASSWORD_DEFECTO = "josealex14";
 
    private static Connection conexion = null;
 
    public static synchronized Connection getConexion() throws SQLException {
        try {
            if (conexion == null || conexion.isClosed()) {
                Properties propiedades = cargarPropiedades();
                String user = propiedades.getProperty("db.user", USUARIO_DEFECTO);
                String password = propiedades.getProperty("db.password", PASSWORD_DEFECTO);
 
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL, user, password);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se localizó el Driver de MySQL (agrega mysql-connector-j a Libraries).", e);
        }
        return conexion;
    }
 
    private static Properties cargarPropiedades() {
        Properties prop = new Properties();
        File archivo = new File(ARCHIVO_CONFIG);
 
        if (!archivo.exists()) {
            guardarCredenciales(USUARIO_DEFECTO, PASSWORD_DEFECTO);
        }
        try (FileInputStream fis = new FileInputStream(archivo)) {
            prop.load(fis);
        } catch (IOException e) {
            System.err.println("Error al leer el archivo de configuración: " + e.getMessage());
        }
        return prop;
    }
 
    public static void guardarCredenciales(String usuario, String password) {
        Properties prop = new Properties();
        prop.setProperty("db.user", usuario);
        prop.setProperty("db.password", password);
 
        try (FileOutputStream fos = new FileOutputStream(ARCHIVO_CONFIG)) {
            prop.store(fos, "Configuracion de Base de Datos SV-Michi");
        } catch (IOException e) {
            System.err.println("Error al guardar credenciales: " + e.getMessage());
        }
    }
 
    public static synchronized void cerrarConexion() {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                // se ignora al cerrar
            } finally {
                conexion = null;
            }
        }
    }
 
    public static boolean probarConexion(String usuario, String password) {
        try (Connection testConn = DriverManager.getConnection(URL, usuario, password)) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}