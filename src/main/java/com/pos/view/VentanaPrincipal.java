package com.pos.view;

import com.pos.controller.VentasController;
import com.pos.model.DetalleVenta;
import com.pos.model.Jornada;
import com.pos.model.Producto;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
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

    // Paleta de Colores de Alto Contraste (Slate & Corporate)
    private static final Color COLOR_HEADER = new Color(30, 41, 59);     // Slate 800
    private static final Color COLOR_BG = new Color(248, 250, 252);      // Light Gray
    private static final Color COLOR_PRIMARY = new Color(37, 99, 235);   // Blue 600
    private static final Color COLOR_SUCCESS = new Color(5, 150, 105);   // Emerald 600
    private static final Color COLOR_DANGER = new Color(220, 38, 38);    // Red 600
    private static final Color COLOR_TEXT = new Color(15, 23, 42);       // Dark Slate

    public VentanaPrincipal() {
        setTitle("SISTEMA POS - CONTROL OPERATIVO");
        setSize(720, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout(0, 0));

        // BARRAS SUPERIOR (HEADER)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_HEADER);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("PUNTO DE VENTA | ARQUITECTURA MVC");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(Color.WHITE);

        lblEstado = new JLabel("ESTADO: CONSULTANDO BDD...", SwingConstants.RIGHT);
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEstado.setForeground(new Color(226, 232, 240));

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(lblEstado, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // CONTENEDOR PRINCIPAL (2 COLUMNAS)
        JPanel mainContainer = new JPanel(new GridLayout(1, 2, 20, 0));
        mainContainer.setBackground(COLOR_BG);
        mainContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        // PANEL IZQUIERDO: ACCIONES
        JPanel pnlAcciones = new JPanel(new GridLayout(3, 1, 10, 12));
        pnlAcciones.setBackground(COLOR_BG);
        pnlAcciones.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                " Módulos de Operación ", 0, 0, new Font("Segoe UI", Font.BOLD, 12), COLOR_TEXT));

        btnIniciar = crearBoton("APERTURAR JORNADA", COLOR_PRIMARY);
        btnVenta = crearBoton("REGISTRAR VENTA (POS)", COLOR_PRIMARY);
        btnCerrar = crearBoton("CORTE / CIERRE DE DIA", COLOR_DANGER);

        pnlAcciones.add(btnIniciar);
        pnlAcciones.add(btnVenta);
        pnlAcciones.add(btnCerrar);

        // PANEL DERECHO: METRICAS
        JPanel pnlResumen = new JPanel(new GridLayout(3, 1, 10, 10));
        pnlResumen.setBackground(Color.WHITE);
        pnlResumen.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        lblSabado = new JLabel("Ventas Sábado: $0.00");
        lblDomingo = new JLabel("Ventas Domingo: $0.00");
        lblNeto = new JLabel("TOTAL NETO: $0.00");

        lblSabado.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDomingo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblNeto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNeto.setForeground(COLOR_SUCCESS);

        pnlResumen.add(lblSabado);
        pnlResumen.add(lblDomingo);
        pnlResumen.add(lblNeto);

        mainContainer.add(pnlAcciones);
        mainContainer.add(pnlResumen);
        add(mainContainer, BorderLayout.CENTER);

        // LISTENERS
        btnIniciar.addActionListener(e -> abrirJornada());
        btnVenta.addActionListener(e -> abrirModuloVenta());
        btnCerrar.addActionListener(e -> procesarCierre());

        actualizarEstado();
    }

    private JButton crearBoton(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        return btn;
    }

    private void abrirJornada() {
        String[] opciones = {"Sábado", "Domingo"};
        int sel = JOptionPane.showOptionDialog(this, "Seleccione el día de inicio de operaciones:", "Apertura de Jornada",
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
            int res = JOptionPane.showConfirmDialog(this, "¿Desea cerrar el día Sábado y continuar con el día Domingo?", "Cierre Parcial", JOptionPane.YES_NO_OPTION);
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
        lblNeto.setText(String.format("TOTAL NETO FINAL: $%.2f", r[3]));
        String resumen = String.format("RESUMEN DE CIERRE DEFINITIVO\n\nTotal Bruto: $%.2f\nSueldos Retenidos: $%.2f\nTotal Neto en Caja: $%.2f", (r[0]+r[1]), r[2], r[3]);
        JOptionPane.showMessageDialog(this, resumen, "Cierre Completado", JOptionPane.INFORMATION_MESSAGE);
        actualizarEstado();
    }

    public void actualizarEstado() {
        jornadaActual = controller.obtenerJornadaActiva();
        if (jornadaActual != null) {
            lblEstado.setText("ESTADO: ACTIVO (" + jornadaActual.getEstado() + ")");
            lblEstado.setForeground(new Color(134, 239, 172));
            lblSabado.setText(String.format("Ventas Sábado: $%.2f", jornadaActual.getSubtotalSabado()));
            lblDomingo.setText(String.format("Ventas Domingo: $%.2f", jornadaActual.getSubtotalDomingo()));
            btnIniciar.setEnabled(false);
            btnVenta.setEnabled(true);
            btnCerrar.setEnabled(true);
        } else {
            lblEstado.setText("ESTADO: BLOQUEADO (SIN JORNADA)");
            lblEstado.setForeground(new Color(252, 165, 165));
            btnIniciar.setEnabled(true);
            btnVenta.setEnabled(false);
            btnCerrar.setEnabled(false);
        }
    }
}

class DialogoPOS extends JDialog {
    private JComboBox<Producto> cbProductos;
    private JTextField txtCantidad;
    private DefaultTableModel modelTabla;
    private JLabel lblTotal;
    private List<DetalleVenta> carrito = new ArrayList<>();
    private double totalVenta = 0;

    public DialogoPOS(VentanaPrincipal parent, VentasController controller, int idJornada, String dia) {
        super(parent, "Módulo Punto de Venta - Día " + dia, true);
        setSize(640, 410);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(0, 0));

        List<Producto> productosBD = controller.listarProductos();
        if (productosBD.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No existen productos registrados con stock disponible.", "Sin Inventario", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        // PANEL SUPERIOR FORMULARIO
        JPanel pnlForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(new MatteBorder(0, 0, 1, 0, new Color(203, 213, 225)));

        cbProductos = new JComboBox<>(productosBD.toArray(new Producto[0]));
        cbProductos.setPreferredSize(new Dimension(270, 28));
        txtCantidad = new JTextField("1", 4);
        txtCantidad.setPreferredSize(new Dimension(50, 28));

        JButton btnAdd = new JButton("Agregar al Carrito");
        btnAdd.setBackground(new Color(37, 99, 235));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);

        pnlForm.add(new JLabel("Producto:"));
        pnlForm.add(cbProductos);
        pnlForm.add(new JLabel("Cantidad:"));
        pnlForm.add(txtCantidad);
        pnlForm.add(btnAdd);
        add(pnlForm, BorderLayout.NORTH);

        // TABLA
        modelTabla = new DefaultTableModel(new String[]{"Producto", "Cantidad", "Precio Unitario", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabla = new JTable(modelTabla);
        tabla.setRowHeight(24);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tabla.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // PANEL INFERIOR (FOOTER)
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, new Color(203, 213, 225)),
                new EmptyBorder(12, 15, 12, 15)
        ));

        lblTotal = new JLabel("TOTAL A COBRAR: $0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton btnConfirmar = new JButton("Confirmar Venta");
        btnConfirmar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnConfirmar.setBackground(new Color(5, 150, 105));
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setFocusPainted(false);

        pnlFooter.add(lblTotal, BorderLayout.WEST);
        pnlFooter.add(btnConfirmar, BorderLayout.EAST);
        add(pnlFooter, BorderLayout.SOUTH);

        // LISTENERS
        btnAdd.addActionListener(e -> {
            try {
                Producto p = (Producto) cbProductos.getSelectedItem();
                int c = Integer.parseInt(txtCantidad.getText().trim());

                if (c <= 0) {
                    JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida mayor a cero.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (p != null) {
                    if (c > p.getStock()) {
                        JOptionPane.showMessageDialog(this, "Stock insuficiente. Unidades en inventario: " + p.getStock(), "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    DetalleVenta d = new DetalleVenta(p, c);
                    carrito.add(d);
                    totalVenta += d.getSubtotal();

                    modelTabla.addRow(new Object[]{
                            p.getNombre(),
                            c,
                            String.format("$%.2f", p.getPrecio()),
                            String.format("$%.2f", d.getSubtotal())
                    });

                    lblTotal.setText(String.format("TOTAL A COBRAR: $%.2f", totalVenta));
                    txtCantidad.setText("1");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingrese un número entero válido.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnConfirmar.addActionListener(e -> {
            if (carrito.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No ha agregado productos a la lista.", "Carrito Vacío", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (controller.procesarVenta(idJornada, dia, totalVenta, carrito)) {
                JOptionPane.showMessageDialog(this, "Venta procesada y registrada exitosamente.");
                parent.actualizarEstado();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error de transacción al registrar en la BDD.", "Error de Sistema", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}