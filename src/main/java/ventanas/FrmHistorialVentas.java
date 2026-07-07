package ventanas;

import DAO.VentaDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;

public class FrmHistorialVentas extends JPanel {

    JTable tablaVentas;
    JTable tablaDetalle;
    JLabel lblTotal;

    public FrmHistorialVentas() {
        setLayout(new BorderLayout(10, 10));

        tablaVentas = new JTable();
        tablaVentas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaVentas.getSelectedRow() != -1) {
                cargarDetalle();
            }
        });

        JScrollPane scrollVentas = new JScrollPane(tablaVentas);
        scrollVentas.setBorder(
                BorderFactory.createTitledBorder("Ventas registradas")
        );

        tablaDetalle = new JTable();
        JScrollPane scrollDetalle = new JScrollPane(tablaDetalle);
        scrollDetalle.setBorder(
                BorderFactory.createTitledBorder("Detalle de la venta seleccionada")
        );

        JPanel panelTablas = new JPanel(new GridLayout(2, 1, 10, 10));
        panelTablas.add(scrollVentas);
        panelTablas.add(scrollDetalle);

        JPanel panelBotones = new JPanel();

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(e -> cargarVentas());

        JButton btnEliminar = new JButton("Eliminar venta");
        btnEliminar.addActionListener(e -> eliminarVenta());

        lblTotal = new JLabel("Total: 0.00");

        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(new JLabel("      "));
        panelBotones.add(lblTotal);

        add(panelTablas, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarVentas();
    }

    private void cargarVentas() {
        try {
            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("ID");
            modelo.addColumn("Ticket");
            modelo.addColumn("Fecha");
            modelo.addColumn("Hora");
            modelo.addColumn("Cliente");
            modelo.addColumn("Empleado");

            VentaDAO dao = new VentaDAO();
            ResultSet rs = dao.listarVentas();
            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id_venta"),
                        rs.getString("numero_ticket"),
                        rs.getString("fecha_venta"),
                        rs.getString("hora_venta"),
                        rs.getString("cliente"),
                        rs.getString("empleado")
                });
            }

            tablaVentas.setModel(modelo);
            tablaDetalle.setModel(new DefaultTableModel());
            lblTotal.setText("Total: 0.00");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarDetalle() {
        try {
            int fila = tablaVentas.getSelectedRow();
            if (fila == -1)
                return;

            int idVenta = Integer.parseInt(tablaVentas.getValueAt(fila, 0).toString());

            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("Producto");
            modelo.addColumn("Cantidad");
            modelo.addColumn("Precio");
            modelo.addColumn("Subtotal");

            double total = 0;

            VentaDAO dao = new VentaDAO();
            ResultSet rs = dao.obtenerDetalleVenta(idVenta);
            while (rs.next()) {
                double subtotal = rs.getDouble("subtotal");
                total += subtotal;

                modelo.addRow(new Object[]{
                        rs.getString("nombre_producto"),
                        rs.getInt("cantidad_producto"),
                        rs.getDouble("precio_aplicado"),
                        subtotal
                });
            }

            tablaDetalle.setModel(modelo);
            lblTotal.setText(String.format("Total: %.2f", total));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void eliminarVenta() {
        int fila = tablaVentas.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una venta");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar esta venta con su detalle y pago?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION
        );

        if (opcion != JOptionPane.YES_OPTION)
            return;

        int idVenta = Integer.parseInt(tablaVentas.getValueAt(fila, 0).toString());

        VentaDAO dao = new VentaDAO();
        if (dao.eliminarVenta(idVenta)) {
            JOptionPane.showMessageDialog(this, "Venta eliminada");
            cargarVentas();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo eliminar la venta");
        }
    }

    public void refrescarDatos() {
        cargarVentas();
    }
}
