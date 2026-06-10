package datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * CAPA DE DATOS — Singleton de conexión JDBC para Oracle 10g.
 *
 *  Requisito: agregar ojdbc14.jar a las Libraries del proyecto en NetBeans.
 *  Ruta habitual: C:\oracle\product\10.2.0\db_1\jdbc\lib\ojdbc14.jar
 *
 *  Ajusta USUARIO y CLAVE según tu instancia.
 */
public class ConexionDB {

    // ──────────────────────────────────────────────────────────────────────────
    //  Parámetros de conexión  —  MODIFICA SEGÚN TU ENTORNO
    // ──────────────────────────────────────────────────────────────────────────
    private static final String DRIVER  = "oracle.jdbc.driver.OracleDriver";
private static final String URL     = "jdbc:oracle:thin:@192.168.254.215:1521:orcl";
private static final String USUARIO = "joseparcial3";   // el que te dio la uni
private static final String CLAVE   = "joseparcial3";     // tu contraseña Oracle

    private static Connection conexion = null;

    // ─── Obtener conexión (lazy + reutilizable) ───────────────────────────────
    public static Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                Class.forName(DRIVER);
                conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
                conexion.setAutoCommit(true);
            }
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(null,
                "Driver JDBC no encontrado.\n" +
                "Agrega ojdbc14.jar a las Libraries del proyecto NetBeans.",
                "Error de Driver", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                "No se pudo conectar a Oracle:\n" + ex.getMessage() +
                "\n\nVerifica: servidor encendido, puerto 1521, usuario/clave.",
                "Error de Conexión", JOptionPane.ERROR_MESSAGE);
        }
        return conexion;
    }

    // ─── Cerrar conexión ──────────────────────────────────────────────────────
    public static void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                conexion = null;
            }
        } catch (SQLException ex) {
            System.err.println("Error al cerrar conexión: " + ex.getMessage());
        }
    }

    /** Retorna true si la conexión se establece correctamente. */
    public static boolean probarConexion() {
        return getConexion() != null;
    }
}