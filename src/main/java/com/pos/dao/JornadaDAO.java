package com.pos.dao;

import com.pos.conexion.ConexionBD;
import com.pos.model.DetalleVenta;
import com.pos.model.Jornada;

import java.sql.*;
import java.util.List;

public class JornadaDAO {
    public Jornada buscarActiva() {
        String sql = "SELECT * FROM jornada WHERE estado != 'CERRADO' LIMIT 1";
        try {
            Connection con = ConexionBD.getInstancia();
            if (con == null) return null;
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Jornada j = new Jornada();
                j.setIdJornada(rs.getInt("id_jornada"));
                j.setEstado(rs.getString("estado"));
                j.setSubtotalSabado(rs.getDouble("subtotal_sabado"));
                j.setSubtotalDomingo(rs.getDouble("subtotal_domingo"));
                return j;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar jornada: " + e.getMessage());
        }
        return null;
    }

    public int iniciar(String dia) {
        String estado = dia.equals("Sábado") ? "ABIERTO_SABADO" : "ABIERTO_DOMINGO";
        String sql = "INSERT INTO jornada (estado) VALUES (?)";
        try {
            Connection con = ConexionBD.getInstancia();
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, estado);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("❌ Error al iniciar jornada: " + e.getMessage());
        }
        return -1;
    }

    public boolean guardarVenta(int idJornada, String dia, double total, List<DetalleVenta> detalles) {
        Connection con = ConexionBD.getInstancia();
        try {
            con.setAutoCommit(false); // Inicio de Transacción ACID

            String sqlVenta = "INSERT INTO venta (id_jornada, dia_semana, total) VALUES (?, ?, ?)";
            PreparedStatement psV = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            psV.setInt(1, idJornada);
            psV.setString(2, dia);
            psV.setDouble(3, total);
            psV.executeUpdate();

            ResultSet rs = psV.getGeneratedKeys();
            if (!rs.next()) { con.rollback(); return false; }
            int idVenta = rs.getInt(1);

            String sqlD = "INSERT INTO detalle_venta (id_venta, id_producto, precio_unitario, cantidad, subtotal) VALUES (?, ?, ?, ?, ?)";
            String sqlStock = "UPDATE producto SET stock = stock - ? WHERE id_producto = ?";
            PreparedStatement psD = con.prepareStatement(sqlD);
            PreparedStatement psS = con.prepareStatement(sqlStock);

            for (DetalleVenta d : detalles) {
                psD.setInt(1, idVenta);
                psD.setInt(2, d.getProducto().getIdProducto());
                psD.setDouble(3, d.getProducto().getPrecio());
                psD.setInt(4, d.getCantidad());
                psD.setDouble(5, d.getSubtotal());
                psD.addBatch();

                psS.setInt(1, d.getCantidad());
                psS.setInt(2, d.getProducto().getIdProducto());
                psS.addBatch();
            }
            psD.executeBatch();
            psS.executeBatch();

            String col = dia.equals("Sábado") ? "subtotal_sabado" : "subtotal_domingo";
            String sqlJ = "UPDATE jornada SET " + col + " = " + col + " + ? WHERE id_jornada = ?";
            PreparedStatement psJ = con.prepareStatement(sqlJ);
            psJ.setDouble(1, total);
            psJ.setInt(2, idJornada);
            psJ.executeUpdate();

            con.commit(); // Confirmar cambios
            con.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            try { con.rollback(); con.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            System.err.println("❌ Rollback ejecutado por error: " + e.getMessage());
            return false;
        }
    }

    public void pasarADomingo(int idJornada) {
        String sql = "UPDATE jornada SET estado = 'ABIERTO_DOMINGO', cierre_sabado = NOW() WHERE id_jornada = ?";
        try {
            PreparedStatement ps = ConexionBD.getInstancia().prepareStatement(sql);
            ps.setInt(1, idJornada);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public double[] cerrarDefinitivo(int idJornada, int dias, double sueldoDiario) {
        double[] res = new double[4];
        double sueldos = dias * sueldoDiario;
        try {
            Connection con = ConexionBD.getInstancia();
            PreparedStatement ps1 = con.prepareStatement("SELECT subtotal_sabado, subtotal_domingo FROM jornada WHERE id_jornada = ?");
            ps1.setInt(1, idJornada);
            ResultSet rs = ps1.executeQuery();
            if (rs.next()) {
                res[0] = rs.getDouble("subtotal_sabado");
                res[1] = rs.getDouble("subtotal_domingo");
            }
            res[2] = sueldos;
            res[3] = (res[0] + res[1]) - sueldos;

            PreparedStatement ps2 = con.prepareStatement("UPDATE jornada SET estado = 'CERRADO', cierre_domingo = NOW(), sueldos_pagados = ?, total_neto = ? WHERE id_jornada = ?");
            ps2.setDouble(1, sueldos);
            ps2.setDouble(2, res[3]);
            ps2.setInt(3, idJornada);
            ps2.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        return res;
    }
}