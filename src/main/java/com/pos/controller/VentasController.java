package com.pos.controller;

import com.pos.dao.JornadaDAO;
import com.pos.dao.ProductoDAO;
import com.pos.model.DetalleVenta;
import com.pos.model.Jornada;
import com.pos.model.Producto;

import java.util.List;

public class VentasController {

    private ProductoDAO productoDAO = new ProductoDAO();
    private JornadaDAO jornadaDAO = new JornadaDAO();

    public List<Producto> listarProductos() {
        return productoDAO.obtenerTodos();
    }

    public Jornada obtenerJornadaActiva() {
        return jornadaDAO.buscarActiva();
    }

    public int iniciarJornada(String dia) {
        return jornadaDAO.iniciar(dia);
    }

    public boolean procesarVenta(int idJornada, String dia, double total, List<DetalleVenta> carrito) {
        return jornadaDAO.guardarVenta(idJornada, dia, total, carrito);
    }

    public void cambiarADomingo(int idJornada) {
        jornadaDAO.pasarADomingo(idJornada);
    }

    public double[] finalizarJornada(int idJornada, int diasTrabajados, double sueldoDiario) {
        return jornadaDAO.cerrarDefinitivo(idJornada, diasTrabajados, sueldoDiario);
    }

    // --- MÉTODOS QUE LE FALTABAN PARA LA VISTA ---

    public double getSubtotalSabado() {
        // Retorna el subtotal de sábado desde la jornada activa o DAO
        Jornada activa = obtenerJornadaActiva();
        return (activa != null) ? activa.getSubtotalSabado() : 0.0;
    }

    public double getSubtotalDomingo() {
        // Retorna el subtotal de domingo desde la jornada activa o DAO
        Jornada activa = obtenerJornadaActiva();
        return (activa != null) ? activa.getSubtotalDomingo() : 0.0;
    }
}