package com.pos.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase encargada de gestionar la conexión con la base de datos MySQL.
 * Aplica el patrón de diseño Singleton para reutilizar una única instancia de conexión.
 */
public class ConexionBD {

    // Configuración de parámetros de conexión
    private static final String URL = "jdbc:mysql://localhost:3306/db_punto_venta?serverTimezone=UTC&useSSL=false";
    private static final String USER = "root";
    private static final String PASSWORD = ""; //contraseña de MySQL Workbench

    // Instancia única de la conexión
    private static Connection conexion = null;

    // Constructor privado para evitar que la clase sea instanciada directamente
    private ConexionBD() {}

    /**
     * Obtiene la instancia activa de la conexión a la base de datos.
     * Si no existe o se encuentra cerrada, la inicializa de forma segura.
     *
     * @return Connection objeto de conexión activo a MySQL.
     */
    public static Connection getInstancia() {
        try {
            if (conexion == null || conexion.isClosed()) {
                // Carga explícita del Driver JDBC de MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Conexión establecida con éxito a db_punto_venta.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("ERROR: No se encontró el driver JDBC de MySQL.");
            System.err.println("Detalle: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("ERROR DE SQL: Fallo al intentar conectar con la base de datos.");
            System.err.println("Verifica usuario, contraseña y que MySQL Server esté activo.");
            System.err.println("Código de Error SQL: " + e.getErrorCode() + " - Mensaje: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("ERROR INESPERADO en la capa de conexión: " + e.getMessage());
        }
        return conexion;
    }

    /**
     * Método de utilidad para cerrar la conexión de forma segura si es necesario.
     */
    public static void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("Conexión a la base de datos cerrada de forma segura.");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }
}