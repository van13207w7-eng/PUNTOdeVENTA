package com.pos;

import com.pos.conexion.ConexionBD;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Probando Conexión ===");

        // Intentar obtener la conexión mediante el patrón Singleton
        Connection con = ConexionBD.getInstancia();

        if (con != null) {
            System.out.println("El patrón Singleton respondió correctamente. Conexión lista.");
        } else {
            System.out.println("La conexión devolvió NULL. Revisa las credenciales en ConexionBD.java.");
        }
    }
}