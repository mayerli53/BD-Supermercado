package ventanas;

import DAO.ProductoDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;

public class FrmReporteProductos extends JPanel {

    JTable tabla;
    JLabel lblRegistros;

    public FrmReporteProductos() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelCabecera = new JPanel(new BorderLayout());
        panelCabecera.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Supermercado");
        JLabel lblSubtitulo = new JLabel("Listado de productos");

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(e -> cargarTabla());

        JButton btnTop10 = new JButton("Top 10 vendidos");
        btnTop10.addActionListener(e -> cargarTop10());

        JButton btnAlertas = new JButton("Alertas");
        btnAlertas.addActionListener(e -> cargarAlertas());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.setBackground(Color.WHITE);

        panelBotones.add(btnTop10);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnAlertas);

        panelCabecera.add(lblTitulo, BorderLayout.WEST);
        panelCabecera.add(lblSubtitulo, BorderLayout.CENTER);
        panelCabecera.add(panelBotones, BorderLayout.EAST);

        add(panelCabecera, BorderLayout.NORTH);

        tabla = new JTable();
        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);

        lblRegistros = new JLabel("# de productos: 0", SwingConstants.RIGHT);
        add(lblRegistros, BorderLayout.SOUTH);

        cargarTabla();
    }

    private void cargarTabla() {
        try {
            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("Código");
            modelo.addColumn("Producto");
            modelo.addColumn("Categoría");
            modelo.addColumn("Proveedor");
            modelo.addColumn("Precio Venta");
            modelo.addColumn("Precio Compra");
            modelo.addColumn("Stock actual");
            modelo.addColumn("Stock mínimo");

            ProductoDAO dao = new ProductoDAO();
            ResultSet rs = dao.listarProductosDetallado();

            int registros = 0;
            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getString("codigo_producto"),
                        rs.getString("nombre_producto"),
                        rs.getString("nombre_categoria"),
                        rs.getString("proveedor") == null ? "-" : rs.getString("proveedor"),
                        rs.getDouble("precio_producto"),
                        rs.getObject("precio_compra") == null ? "-" : rs.getDouble("precio_compra"),
                        rs.getObject("stock_actual") == null ? 0 : rs.getInt("stock_actual"),
                        rs.getObject("stock_minimo") == null ? 0 : rs.getInt("stock_minimo")
                });
                registros++;
            }

            tabla.setModel(modelo);
            lblRegistros.setText("# de productos: " + registros);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void cargarTop10() {
        try {

            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("Puesto");
            modelo.addColumn("Código");
            modelo.addColumn("Producto");
            modelo.addColumn("Cantidad Vendida");

            ProductoDAO dao = new ProductoDAO();
            ResultSet rs = dao.top10ProductosMasVendidos();

            int puesto = 1;

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        puesto++,
                        rs.getString("codigo_producto"),
                        rs.getString("nombre_producto"),
                        rs.getInt("cantidad_vendida")
                });
            }

            tabla.setModel(modelo);
            lblRegistros.setText("Top " + (puesto - 1) + " productos más vendidos");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void cargarAlertas() {
        try {

            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("Código");
            modelo.addColumn("Producto");
            modelo.addColumn("Stock Actual");
            modelo.addColumn("Stock Mínimo");

            ProductoDAO dao = new ProductoDAO();
            ResultSet rs = dao.productosStockBajo();

            int registros = 0;

            while (rs.next()) {

                modelo.addRow(new Object[]{
                        rs.getString("codigo_producto"),
                        rs.getString("nombre_producto"),
                        rs.getInt("stock_actual"),
                        rs.getInt("stock_minimo")
                });

                registros++;
            }

            tabla.setModel(modelo);
            lblRegistros.setText("Productos con stock bajo: " + registros);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void refrescarDatos() {
        cargarTabla();
    }
}
