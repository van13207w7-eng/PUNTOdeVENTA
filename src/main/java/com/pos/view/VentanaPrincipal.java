package com.pos.view;

import com.pos.controller.VentasController;
import com.pos.model.DetalleVenta;
import com.pos.model.Jornada;
import com.pos.model.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VentanaPrincipal extends JFrame {
    private VentasController controller = new VentasController();
    private Jornada jornadaActual;
    private String diaActual = "Sábado";
    private int diasTrabajados = 1;

    private JButton btnIniciar, btnVenta, btnCerrar;
    private JLabel lblEstado, lblSabado, lblDomingo, lblNeto;

    public VentanaPrincipal() {
        setTitle("Sistema Punto de Venta (POS) - Arquitectura MVC");
        setSize(520, 420);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel Superior
        JPanel pSup = new JPanel(new GridLayout(2, 1, 5, 5));
        pSup.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        btnIniciar = new JButton("🚀 Iniciar Nueva Jornada");
        lblEstado = new JLabel("Estado: Consultando BDD...", SwingConstants.CENTER);
        lblEstado.setFont(new Font("Arial", Font.BOLD, 12));
        pSup.add(btnIniciar); pSup.add(lblEstado);
        add(pSup, BorderLayout.NORTH);

        // Panel Central
        JPanel pCen = new JPanel(new GridLayout(2, 1, 10, 10));
        pCen.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));
        btnVenta = new JButton("🛒 Punto de Venta (Registrar Cobro)");
        btnCerrar = new JButton("🔒 Realizar Corte / Cierre de Día");
        pCen.add(btnVenta); pCen.add(btnCerrar);
        add(pCen, BorderLayout.CENTER);

        // Panel Inferior
        JPanel pInf = new JPanel(new GridLayout(3, 1, 5, 5));
        pInf.setBorder(BorderFactory.createTitledBorder(" Resumen Fin de Semana "));
        lblSabado = new JLabel(" Ventas Sábado: $0.00");
        lblDomingo = new JLabel(" Ventas Domingo: $0.00");
        lblNeto = new JLabel(" TOTAL NETO: $0.00");
        lblNeto.setFont(new Font("Arial", Font.BOLD, 13));
        lblNeto.setForeground(new Color(0, 128, 0));
        pInf.add(lblSabado); pInf.add(lblDomingo); pInf.add(lblNeto);
        add(pInf, BorderLayout.SOUTH);

        // Listeners
        btnIniciar.addActionListener(e -> abrirJornada());
        btnVenta.addActionListener(e -> abrirModuloVenta());
        btnCerrar.addActionListener(e -> procesarCierre());

        actualizarEstado();
    }

    private void abrirJornada() {
        String[] opciones = {"Sábado", "Domingo"};
        int sel = JOptionPane.showOptionDialog(this, "¿En qué día de fin de semana inicias?", "Apertura",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (sel != -1) {
            diaActual = opciones[sel];
            controller.iniciarJornada(diaActual);
            actualizarEstado();
        }
    }

    private void abrirModuloVenta() {
        if (jornadaActual != null) {
            new DialogoPOS(this, controller, jornadaActual.getIdJornada(), diaActual).setVisible(true);
        }
    }

    private void procesarCierre() {
        if (jornadaActual == null) return;
        if (jornadaActual.getEstado().equals("ABIERTO_SABADO")) {
            int res = JOptionPane.showConfirmDialog(this, "¿Deseas cerrar Sábado y continuar mañana Domingo?", "Cierre Parcial", JOptionPane.YES_NO_OPTION);
            if (res == JOptionPane.YES_OPTION) {
                controller.cambiarADomingo(jornadaActual.getIdJornada());
                diasTrabajados = 2;
                actualizarEstado();
            } else {
                cerrarDefinitivo();
            }
        } else {
            cerrarDefinitivo();
        }
    }

    private void cerrarDefinitivo() {
        double[] r = controller.finalizarJornada(jornadaActual.getIdJornada(), diasTrabajados, 230.0);
        lblNeto.setText(" TOTAL NETO FINAL (Caja Congelada): $" + r[3]);
        JOptionPane.showMessageDialog(this, "Jornada Cerrada.\nTotal Bruto: $" + (r[0]+r[1]) + "\nSueldos Retenidos: $" + r[2] + "\nTotal Neto: $" + r[3], "Cierre Exitoso", JOptionPane.INFORMATION_MESSAGE);
        actualizarEstado();
    }

    public void actualizarEstado() {
        jornadaActual = controller.obtenerJornadaActiva();
        if (jornadaActual != null) {
            lblEstado.setText("ESTADO ACTIVO: " + jornadaActual.getEstado());
            lblSabado.setText(" Ventas Sábado: $" + jornadaActual.getSubtotalSabado());
            lblDomingo.setText(" Ventas Domingo: $" + jornadaActual.getSubtotalDomingo());
            btnIniciar.setEnabled(false); btnVenta.setEnabled(true); btnCerrar.setEnabled(true);
        } else {
            lblEstado.setText("SISTEMA BLOQUEADO: SIN JORNADA ACTIVA");
            btnIniciar.setEnabled(true); btnVenta.setEnabled(false); btnCerrar.setEnabled(false);
        }
    }
}

class DialogoPOS extends JDialog {
    private JComboBox<Producto> cbProductos;
    private JTextField txtCantidad;
    private DefaultTableModel modelTabla;
    private List<DetalleVenta> carrito = new ArrayList<>();
    private double totalVenta = 0;

    public DialogoPOS(VentanaPrincipal parent, VentasController controller, int idJornada, String dia) {
        super(parent, "Punto de Venta - " + dia, true);
        setSize(500, 360);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(5, 5));

        JPanel pTop = new JPanel(new FlowLayout());
        cbProductos = new JComboBox<>(controller.listarProductos().toArray(new Producto[0]));
        txtCantidad = new JTextField("1", 3);
        JButton btnAdd = new JButton("➕ Agregar");
        pTop.add(new JLabel("Producto:")); pTop.add(cbProductos);
        pTop.add(new JLabel("Cant:")); pTop.add(txtCantidad); pTop.add(btnAdd);
        add(pTop, BorderLayout.NORTH);

        modelTabla = new DefaultTableModel(new String[]{"Producto", "Cant", "Precio U.", "Subtotal"}, 0);
        add(new JScrollPane(new JTable(modelTabla)), BorderLayout.CENTER);

        JPanel pBot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnConfirmar = new JButton("💳 Confirmar Cobro");
        pBot.add(btnConfirmar);
        add(pBot, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> {
            try {
                Producto p = (Producto) cbProductos.getSelectedItem();
                int c = Integer.parseInt(txtCantidad.getText());
                if (p != null && c > 0) {
                    if (c > p.getStock()) {
                        JOptionPane.showMessageDialog(this, "Stock insuficiente. Máximo disponible: " + p.getStock(), "Error", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    DetalleVenta d = new DetalleVenta(p, c);
                    carrito.add(d);
                    totalVenta += d.getSubtotal();
                    modelTabla.addRow(new Object[]{p.getNombre(), c, "$" + p.getPrecio(), "$" + d.getSubtotal()});
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingresa una cantidad numérica válida.", "Error de entrada", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnConfirmar.addActionListener(e -> {
            if (carrito.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El carrito está vacío.", "Atención", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (controller.procesarVenta(idJornada, dia, totalVenta, carrito)) {
                JOptionPane.showMessageDialog(this, "✅ Venta registrada correctamente!");
                parent.actualizarEstado();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error al procesar la transacción.", "Error BDD", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}