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

        panelCabecera.add(lblTitulo, BorderLayout.WEST);
        panelCabecera.add(lblSubtitulo, BorderLayout.CENTER);
        panelCabecera.add(btnActualizar, BorderLayout.EAST);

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

    public void refrescarDatos() {
        cargarTabla();
    }
}
