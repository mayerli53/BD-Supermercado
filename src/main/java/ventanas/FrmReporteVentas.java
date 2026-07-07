package ventanas;

import DAO.VentaDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.Locale;

public class FrmReporteVentas extends JPanel {

    JTextField txtDesde;
    JTextField txtHasta;
    JLabel lblFechaActual;

    JTable tablaVentas;
    JTable tablaDetalle;

    JLabel lblSubtotal;
    JLabel lblIgv;
    JLabel lblTotal;

    public FrmReporteVentas() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelOpciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        panelOpciones.setBackground(Color.WHITE);
        panelOpciones.setBorder(BorderFactory.createTitledBorder("Opciones de consulta"));

        txtDesde = new JTextField(LocalDate.now().toString(), 10);
        txtHasta = new JTextField(LocalDate.now().toString(), 10);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> cargarVentas());

        lblFechaActual = new JLabel("Hoy: " + LocalDate.now());

        panelOpciones.add(new JLabel("DESDE (aaaa-mm-dd):"));
        panelOpciones.add(txtDesde);
        panelOpciones.add(new JLabel("HASTA (aaaa-mm-dd):"));
        panelOpciones.add(txtHasta);
        panelOpciones.add(btnBuscar);
        panelOpciones.add(lblFechaActual);

        add(panelOpciones, BorderLayout.NORTH);

        tablaVentas = new JTable();
        tablaVentas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaVentas.getSelectedRow() != -1) {
                cargarDetalle();
            }
        });

        JScrollPane scrollVentas = new JScrollPane(tablaVentas);
        scrollVentas.setBorder(BorderFactory.createTitledBorder("Ventas del periodo"));

        tablaDetalle = new JTable();
        JScrollPane scrollDetalle = new JScrollPane(tablaDetalle);
        scrollDetalle.setBorder(BorderFactory.createTitledBorder("Detalle de venta"));

        JPanel panelTablas = new JPanel(new GridLayout(2, 1, 10, 10));
        panelTablas.setBackground(Color.WHITE);
        panelTablas.add(scrollVentas);
        panelTablas.add(scrollDetalle);

        add(panelTablas, BorderLayout.CENTER);

        JPanel panelTotales = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 5));
        panelTotales.setBackground(Color.WHITE);

        lblSubtotal = new JLabel("SUBTOTAL: 0.00");
        lblIgv = new JLabel("IGV: 0.00");
        lblTotal = new JLabel("TOTAL: 0.00");

        panelTotales.add(lblSubtotal);
        panelTotales.add(lblIgv);
        panelTotales.add(lblTotal);

        add(panelTotales, BorderLayout.SOUTH);

        cargarVentas();
    }

    private void cargarVentas() {
        try {
            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("ID");
            modelo.addColumn("Ticket");
            modelo.addColumn("Cliente");
            modelo.addColumn("Fecha");
            modelo.addColumn("Hora");
            modelo.addColumn("Tipo Comprob.");
            modelo.addColumn("Serie-Núm.");
            modelo.addColumn("IGV %");
            modelo.addColumn("Empleado");

            VentaDAO dao = new VentaDAO();
            ResultSet rs = dao.listarVentasPorFecha(
                    txtDesde.getText().trim(),
                    txtHasta.getText().trim());

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id_venta"),
                        rs.getString("numero_ticket"),
                        rs.getString("cliente"),
                        rs.getString("fecha_venta"),
                        rs.getString("hora_venta"),
                        rs.getString("tipo_comprobante"),
                        rs.getString("numero_comprobante"),
                        rs.getDouble("igv"),
                        rs.getString("empleado")
                });
            }

            tablaVentas.setModel(modelo);
            tablaDetalle.setModel(new DefaultTableModel());

            lblSubtotal.setText("SUBTOTAL: 0.00");
            lblIgv.setText("IGV: 0.00");
            lblTotal.setText("TOTAL: 0.00");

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
            double porcentajeIgv = Double.parseDouble(tablaVentas.getValueAt(fila, 7).toString());

            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("CÓDIGO");
            modelo.addColumn("DESCRIPCIÓN");
            modelo.addColumn("CANTIDAD");
            modelo.addColumn("PRECIO VENTA");
            modelo.addColumn("DESCT.");
            modelo.addColumn("PRECIO FINAL");
            modelo.addColumn("TOTAL");

            double subtotal = 0;

            VentaDAO dao = new VentaDAO();
            ResultSet rs = dao.obtenerDetalleVenta(idVenta);
            while (rs.next()) {
                double totalFila = rs.getDouble("subtotal");
                subtotal += totalFila;

                modelo.addRow(new Object[]{
                        rs.getString("codigo_producto"),
                        rs.getString("nombre_producto"),
                        rs.getInt("cantidad_producto"),
                        rs.getDouble("precio_aplicado"),
                        rs.getDouble("descuento"),
                        rs.getDouble("precio_final"),
                        totalFila
                });
            }

            tablaDetalle.setModel(modelo);

            double montoIgv = subtotal * porcentajeIgv / 100;
            double total = subtotal + montoIgv;

            lblSubtotal.setText(String.format(Locale.US, "SUBTOTAL: %.2f", subtotal));
            lblIgv.setText(String.format(Locale.US, "IGV: %.2f", montoIgv));
            lblTotal.setText(String.format(Locale.US, "TOTAL: Bs. %.2f", total));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void refrescarDatos() {
        cargarVentas();
    }
}
