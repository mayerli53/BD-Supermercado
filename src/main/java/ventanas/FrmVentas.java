package ventanas;

import DAO.ClienteDAO;
import DAO.EmpleadoDAO;
import DAO.ProductoDAO;
import DAO.VentaDAO;
import entidades.DetalleVenta;
import entidades.Pago;
import entidades.Venta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FrmVentas extends JPanel {

    JTextField txtTicket;
    JComboBox<String> cbEmpleado;
    JLabel lblFecha;
    JSpinner spIgv;
    JComboBox<String> cbTipoComprobante;
    JLabel lblNumeroComprobante;

    JComboBox<String> cbCliente;
    JLabel lblDniCliente;
    JLabel lblDireccionCliente;

    JComboBox<String> cbProducto;
    JTextField txtPrecioVenta;
    JTextField txtDescuento;
    JSpinner spCantidad;

    JComboBox<String> cbTipoPago;
    JLabel lblSubtotal;
    JLabel lblIgvMonto;
    JLabel lblTotalPagar;

    JTable tablaDetalle;
    DefaultTableModel modeloDetalle;

    private final List<Integer> idsProducto = new ArrayList<>();
    private final List<Double> preciosProducto = new ArrayList<>();
    private final List<Integer> idsCliente = new ArrayList<>();
    private final List<Integer> idsEmpleado = new ArrayList<>();

    public FrmVentas() {
        setLayout(null);
        setBackground(Color.WHITE);

        JPanel panelCabecera = new JPanel(null);
        panelCabecera.setBackground(Color.WHITE);
        panelCabecera.setBorder(BorderFactory.createTitledBorder("Datos de la venta"));
        panelCabecera.setBounds(20, 10, 720, 130);

        txtTicket = new JTextField();
        txtTicket.setEditable(false);

        cbEmpleado = new JComboBox<>();
        lblFecha = new JLabel(LocalDate.now().toString());

        spIgv = new JSpinner(new SpinnerNumberModel(13.0, 0.0, 100.0, 0.5));
        spIgv.addChangeListener(e -> calcularTotales());

        cbTipoComprobante = new JComboBox<>();
        cbTipoComprobante.addItem("Ticket");
        cbTipoComprobante.addItem("Factura");
        cbTipoComprobante.addItem("Recibo");

        lblNumeroComprobante = new JLabel();

        agregarCampo(panelCabecera, "Venta (ticket):", txtTicket, 20, 25, 210);
        agregarCampo(panelCabecera, "Empleado:", cbEmpleado, 250, 25, 240);
        agregarCampo(panelCabecera, "Fecha:", lblFecha, 510, 25, 190);
        agregarCampo(panelCabecera, "IGV %:", spIgv, 20, 75, 210);
        agregarCampo(panelCabecera, "Tipo de comprobante:", cbTipoComprobante, 250, 75, 240);
        agregarCampo(panelCabecera, "N° comprobante:", lblNumeroComprobante, 510, 75, 190);

        add(panelCabecera);

        JPanel panelTotales = new JPanel(null);
        panelTotales.setBackground(Color.WHITE);
        panelTotales.setBorder(BorderFactory.createTitledBorder("Pago y totales"));
        panelTotales.setBounds(760, 10, 340, 290);

        cbTipoPago = new JComboBox<>();
        cbTipoPago.addItem("Efectivo");
        cbTipoPago.addItem("Tarjeta");
        cbTipoPago.addItem("QR");

        agregarCampo(panelTotales, "Método de pago:", cbTipoPago, 20, 25, 300);

        lblSubtotal = new JLabel("0.00", SwingConstants.RIGHT);
        lblIgvMonto = new JLabel("0.00", SwingConstants.RIGHT);
        lblTotalPagar = new JLabel("0.00", SwingConstants.RIGHT);

        JLabel lblTituloSubtotal = new JLabel("SUBTOTAL:");
        lblTituloSubtotal.setBounds(20, 90, 130, 20);
        lblSubtotal.setBounds(160, 90, 150, 20);

        JLabel lblTituloIgv = new JLabel("IGV:");
        lblTituloIgv.setBounds(20, 120, 130, 20);
        lblIgvMonto.setBounds(160, 120, 150, 20);

        JLabel lblTituloTotal = new JLabel("TOTAL A PAGAR:");
        lblTituloTotal.setBounds(20, 150, 130, 20);
        lblTotalPagar.setBounds(160, 150, 150, 20);

        panelTotales.add(lblTituloSubtotal);
        panelTotales.add(lblSubtotal);
        panelTotales.add(lblTituloIgv);
        panelTotales.add(lblIgvMonto);
        panelTotales.add(lblTituloTotal);
        panelTotales.add(lblTotalPagar);

        JButton btnRegistrar = new JButton("Registrar Venta");
        btnRegistrar.setBounds(20, 190, 300, 35);
        btnRegistrar.addActionListener(e -> registrarVenta());

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBounds(20, 235, 145, 30);
        btnLimpiar.addActionListener(e -> limpiarVenta());

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBounds(175, 235, 145, 30);
        btnCancelar.addActionListener(e -> limpiarVenta());

        panelTotales.add(btnRegistrar);
        panelTotales.add(btnLimpiar);
        panelTotales.add(btnCancelar);

        add(panelTotales);

        JPanel panelCliente = new JPanel(null);
        panelCliente.setBackground(Color.WHITE);
        panelCliente.setBorder(BorderFactory.createTitledBorder("Cliente"));
        panelCliente.setBounds(20, 150, 720, 70);

        cbCliente = new JComboBox<>();
        cbCliente.addActionListener(e -> mostrarDatosCliente());

        lblDniCliente = new JLabel("-");
        lblDireccionCliente = new JLabel("-");

        agregarCampo(panelCliente, "Nombre:", cbCliente, 20, 20, 260);
        agregarCampo(panelCliente, "DNI:", lblDniCliente, 300, 20, 160);
        agregarCampo(panelCliente, "Dirección:", lblDireccionCliente, 480, 20, 220);

        add(panelCliente);

        JPanel panelProducto = new JPanel(null);
        panelProducto.setBackground(Color.WHITE);
        panelProducto.setBorder(BorderFactory.createTitledBorder("Agregar producto"));
        panelProducto.setBounds(20, 230, 720, 70);

        cbProducto = new JComboBox<>();
        cbProducto.addActionListener(e -> mostrarPrecio());

        txtPrecioVenta = new JTextField();
        txtPrecioVenta.setEditable(false);

        txtDescuento = new JTextField("0.00");
        spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));

        agregarCampo(panelProducto, "Producto:", cbProducto, 20, 20, 270);
        agregarCampo(panelProducto, "Precio de venta:", txtPrecioVenta, 305, 20, 90);
        agregarCampo(panelProducto, "Descto.:", txtDescuento, 410, 20, 80);
        agregarCampo(panelProducto, "Cantidad:", spCantidad, 505, 20, 70);

        JButton btnAgregar = new JButton("+");
        btnAgregar.setBounds(590, 38, 50, 25);
        btnAgregar.addActionListener(e -> agregarDetalle());

        JButton btnQuitar = new JButton("-");
        btnQuitar.setBounds(650, 38, 50, 25);
        btnQuitar.addActionListener(e -> quitarDetalle());

        panelProducto.add(btnAgregar);
        panelProducto.add(btnQuitar);

        add(panelProducto);

        modeloDetalle = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        modeloDetalle.addColumn("ID");
        modeloDetalle.addColumn("CÓDIGO");
        modeloDetalle.addColumn("DESCRIPCIÓN");
        modeloDetalle.addColumn("CANTIDAD");
        modeloDetalle.addColumn("PRECIO VENTA");
        modeloDetalle.addColumn("DESCT.");
        modeloDetalle.addColumn("PRECIO FINAL");
        modeloDetalle.addColumn("TOTAL");

        tablaDetalle = new JTable(modeloDetalle);

        JScrollPane scrollDetalle = new JScrollPane(tablaDetalle);
        scrollDetalle.setBorder(BorderFactory.createTitledBorder("Detalle de la venta"));
        scrollDetalle.setBounds(20, 310, 1080, 210);
        add(scrollDetalle);

        generarNumeros();
        cargarCombos();
    }
    private void agregarCampo(JPanel panel, String titulo, JComponent campo, int x, int y, int ancho) {
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setBounds(x, y, ancho, 18);
        campo.setBounds(x, y + 18, ancho, 25);
        panel.add(etiqueta);
        panel.add(campo);
    }

    private void generarNumeros() {
        long numero = System.currentTimeMillis() % 1000000;
        txtTicket.setText("T" + numero);
        lblNumeroComprobante.setText(String.format("001 - %09d", numero));
    }

    private void cargarCombos() {
        try {

            cbProducto.removeAllItems();
            idsProducto.clear();
            preciosProducto.clear();

            ProductoDAO productoDAO = new ProductoDAO();
            ResultSet rsProducto = productoDAO.listarProductos();
            while (rsProducto.next()) {
                idsProducto.add(rsProducto.getInt("id_producto"));
                preciosProducto.add(rsProducto.getDouble("precio_producto"));
                cbProducto.addItem(
                        rsProducto.getString("codigo_producto")
                        + " - "
                        + rsProducto.getString("nombre_producto")
                );
            }

            cbCliente.removeAllItems();
            idsCliente.clear();

            ClienteDAO clienteDAO = new ClienteDAO();
            ResultSet rsCliente = clienteDAO.listarClientes();
            while (rsCliente.next()) {
                idsCliente.add(rsCliente.getInt("id_cliente"));
                cbCliente.addItem(
                        rsCliente.getString("nombre")
                        + " "
                        + rsCliente.getString("apellido_paterno")
                );
            }

            cbEmpleado.removeAllItems();
            idsEmpleado.clear();

            EmpleadoDAO empleadoDAO = new EmpleadoDAO();
            ResultSet rsEmpleado = empleadoDAO.listarEmpleados();
            while (rsEmpleado.next()) {
                idsEmpleado.add(rsEmpleado.getInt("id_empleado"));
                cbEmpleado.addItem(
                        rsEmpleado.getString("nombre")
                        + " "
                        + rsEmpleado.getString("apellido_paterno")
                        + " (" + rsEmpleado.getString("cargo_empleado") + ")"
                );
            }

            mostrarPrecio();
            mostrarDatosCliente();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void mostrarPrecio() {
        int indice = cbProducto.getSelectedIndex();
        if (indice >= 0 && indice < preciosProducto.size()) {
            txtPrecioVenta.setText(String.format(Locale.US, "%.2f", preciosProducto.get(indice)));
        }
    }

    private void mostrarDatosCliente() {
        try {
            int indice = cbCliente.getSelectedIndex();
            if (indice < 0 || indice >= idsCliente.size()) {
                return;
            }

            ClienteDAO dao = new ClienteDAO();
            ResultSet rs = dao.obtenerCliente(idsCliente.get(indice));
            if (rs.next()) {
                lblDniCliente.setText(rs.getString("documento_identidad"));
                lblDireccionCliente.setText(
                        rs.getString("av_calle") + " No. " + rs.getString("numero_casa"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void agregarDetalle() {
        int indice = cbProducto.getSelectedIndex();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }

        int idProducto = idsProducto.get(indice);

        for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
            if (Integer.parseInt(modeloDetalle.getValueAt(i, 0).toString()) == idProducto) {
                JOptionPane.showMessageDialog(this,
                        "El producto ya está en el detalle. Quítelo y agréguelo de nuevo.");
                return;
            }
        }

        double precio = preciosProducto.get(indice);
        double descuento;
        try {
            descuento = Double.parseDouble(txtDescuento.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Descuento no válido");
            return;
        }

        if (descuento < 0 || descuento > precio) {
            JOptionPane.showMessageDialog(this,
                    "El descuento debe estar entre 0 y el precio de venta");
            return;
        }

        int cantidad = (int) spCantidad.getValue();
        double precioFinal = precio - descuento;
        double totalFila = cantidad * precioFinal;

        String item = cbProducto.getSelectedItem().toString();
        String codigo = item.split(" - ")[0];
        String descripcion = item.substring(item.indexOf(" - ") + 3);

        modeloDetalle.addRow(new Object[]{
                idProducto,
                codigo,
                descripcion,
                cantidad,
                String.format(Locale.US, "%.2f", precio),
                String.format(Locale.US, "%.2f", descuento),
                String.format(Locale.US, "%.2f", precioFinal),
                String.format(Locale.US, "%.2f", totalFila)
        });

        spCantidad.setValue(1);
        txtDescuento.setText("0.00");
        calcularTotales();
    }

    private void quitarDetalle() {
        int fila = tablaDetalle.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila del detalle");
            return;
        }
        modeloDetalle.removeRow(fila);
        calcularTotales();
    }

    private double calcularTotales() {
        double subtotal = 0;
        for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
            subtotal += Double.parseDouble(modeloDetalle.getValueAt(i, 7).toString());
        }

        double porcentajeIgv = ((Number) spIgv.getValue()).doubleValue();
        double montoIgv = subtotal * porcentajeIgv / 100;
        double total = subtotal + montoIgv;

        lblSubtotal.setText(String.format(Locale.US, "%.2f", subtotal));
        lblIgvMonto.setText(String.format(Locale.US, "%.2f", montoIgv));
        lblTotalPagar.setText(String.format(Locale.US, "%.2f", total));

        return total;
    }

    private void registrarVenta() {
        if (modeloDetalle.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un producto al detalle");
            return;
        }
        if (cbCliente.getSelectedIndex() == -1 || cbEmpleado.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione cliente y empleado");
            return;
        }

        try {
            String fecha = LocalDate.now().toString();
            String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

            Venta venta = new Venta();
            venta.setNumeroTicket(txtTicket.getText());
            venta.setFechaVenta(fecha);
            venta.setHoraVenta(hora);
            venta.setIdCliente(idsCliente.get(cbCliente.getSelectedIndex()));
            venta.setIdEmpleado(idsEmpleado.get(cbEmpleado.getSelectedIndex()));
            venta.setTipoComprobante(cbTipoComprobante.getSelectedItem().toString());
            venta.setNumeroComprobante(lblNumeroComprobante.getText());
            venta.setIgv(((Number) spIgv.getValue()).doubleValue());

            List<DetalleVenta> detalles = new ArrayList<>();
            for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
                DetalleVenta detalle = new DetalleVenta();
                detalle.setIdProducto(Integer.parseInt(modeloDetalle.getValueAt(i, 0).toString()));
                detalle.setCantidadProducto(Integer.parseInt(modeloDetalle.getValueAt(i, 3).toString()));
                detalle.setPrecioAplicado(Double.parseDouble(modeloDetalle.getValueAt(i, 4).toString()));
                detalle.setDescuento(Double.parseDouble(modeloDetalle.getValueAt(i, 5).toString()));
                detalles.add(detalle);
            }

            Pago pago = new Pago();
            pago.setTipoPago(cbTipoPago.getSelectedItem().toString());
            pago.setMontoPago(calcularTotales());
            pago.setFechaPago(fecha);

            VentaDAO dao = new VentaDAO();

            if (dao.registrarVentaConPago(venta, detalles, pago)) {
                JOptionPane.showMessageDialog(this, "Venta exitosa");
                limpiarVenta();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar la venta");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void limpiarVenta() {
        modeloDetalle.setRowCount(0);
        spCantidad.setValue(1);
        txtDescuento.setText("0.00");
        lblSubtotal.setText("0.00");
        lblIgvMonto.setText("0.00");
        lblTotalPagar.setText("0.00");

        if (cbProducto.getItemCount() > 0) cbProducto.setSelectedIndex(0);
        if (cbTipoPago.getItemCount() > 0) cbTipoPago.setSelectedIndex(0);
        if (cbTipoComprobante.getItemCount() > 0) cbTipoComprobante.setSelectedIndex(0);

        generarNumeros();
    }

    public void refrescarDatos() {
        cargarCombos();
    }
}
