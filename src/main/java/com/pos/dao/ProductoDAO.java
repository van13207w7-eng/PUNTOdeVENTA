package com.pos.dao;

import com.pos.conexion.ConexionBD;
import com.pos.model.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    public List<Producto> obtenerTodos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM producto WHERE stock > 0";
        try {
            Connection con = ConexionBD.getInstancia();
            if (con == null) return lista;
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getString("categoria"),
                        rs.getDouble("precio"),
                        rs.getInt("stock")
                ));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error en ProductoDAO.obtenerTodos: " + e.getMessage());
        }
        return lista;
    }
}