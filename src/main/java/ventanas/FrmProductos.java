package ventanas;

import DAO.CatalogoAlmacenDAO;
import DAO.CategoriaDAO;
import DAO.ProductoDAO;
import DAO.ProveedorDAO;
import entidades.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;

public class FrmProductos extends JPanel {

    JTextField txtCodigo;
    JTextField txtNombre;
    JTextField txtDescripcion;
    JTextField txtPrecioVenta;
    JSpinner spStock;
    JSpinner spStockMinimo;
    JComboBox<String> cbCategoria;
    JComboBox<String> cbProveedor;
    JComboBox<String> cbCatalogo;

    JTextField txtBuscarCodigo;
    JTextField txtBuscarNombre;
    JTextField txtBuscarDescripcion;
    JComboBox<String> cbBuscarCategoria;

    JTable tabla;
    JLabel lblRegistros;

    private int idProductoSeleccionado = 0;

    public FrmProductos() {
        setLayout(null);
        setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("PRODUCTOS", SwingConstants.CENTER);
        lblTitulo.setBounds(0, 8, 1120, 25);
        add(lblTitulo);

        JPanel panelIngreso = new JPanel(null);
        panelIngreso.setBackground(Color.WHITE);
        panelIngreso.setBorder(BorderFactory.createTitledBorder("Ingreso de Datos"));
        panelIngreso.setBounds(20, 40, 700, 190);

        txtCodigo = new JTextField();
        txtNombre = new JTextField();
        txtDescripcion = new JTextField();
        txtPrecioVenta = new JTextField();
        spStock = new JSpinner(new SpinnerNumberModel(0, 0, 99999, 1));
        spStockMinimo = new JSpinner(new SpinnerNumberModel(0, 0, 99999, 1));
        cbCategoria = new JComboBox<>();
        cbProveedor = new JComboBox<>();
        cbCatalogo = new JComboBox<>();

        agregarCampo(panelIngreso, "* Código:", txtCodigo, 20, 25, 210);
        agregarCampo(panelIngreso, "* Nombre:", txtNombre, 250, 25, 210);
        agregarCampo(panelIngreso, "Descripción:", txtDescripcion, 480, 25, 210);

        agregarCampo(panelIngreso, "* Categoría:", cbCategoria, 20, 75, 210);
        agregarCampo(panelIngreso, "* Proveedor:", cbProveedor, 250, 75, 210);
        agregarCampo(panelIngreso, "* Catálogo almacén:", cbCatalogo, 480, 75, 210);

        agregarCampo(panelIngreso, "* Precio venta:", txtPrecioVenta, 20, 125, 210);
        agregarCampo(panelIngreso, "* Stock:", spStock, 250, 125, 210);
        agregarCampo(panelIngreso, "* Stock mínimo:", spStockMinimo, 480, 125, 210);

        add(panelIngreso);

        JPanel panelMantenimiento = new JPanel(null);
        panelMantenimiento.setBackground(Color.WHITE);
        panelMantenimiento.setBorder(BorderFactory.createTitledBorder("Mantenimiento"));
        panelMantenimiento.setBounds(740, 40, 170, 190);

        JButton btnGrabar = new JButton("Grabar");
        btnGrabar.setBounds(25, 25, 120, 30);
        btnGrabar.addActionListener(e -> grabarProducto());

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setBounds(25, 65, 120, 30);
        btnActualizar.addActionListener(e -> actualizarProducto());

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBounds(25, 105, 120, 30);
        btnEliminar.addActionListener(e -> eliminarProducto());

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBounds(25, 145, 120, 30);
        btnLimpiar.addActionListener(e -> limpiarCampos());

        panelMantenimiento.add(btnGrabar);
        panelMantenimiento.add(btnActualizar);
        panelMantenimiento.add(btnEliminar);
        panelMantenimiento.add(btnLimpiar);

        add(panelMantenimiento);

        JPanel panelBusqueda = new JPanel(null);
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Buscar"));
        panelBusqueda.setBounds(20, 235, 1080, 75);

        txtBuscarCodigo = new JTextField();
        txtBuscarNombre = new JTextField();
        txtBuscarDescripcion = new JTextField();
        cbBuscarCategoria = new JComboBox<>();

        agregarCampo(panelBusqueda, "CÓDIGO", txtBuscarCodigo, 20, 20, 140);
        agregarCampo(panelBusqueda, "NOMBRE", txtBuscarNombre, 180, 20, 220);
        agregarCampo(panelBusqueda, "DESCRIPCIÓN", txtBuscarDescripcion, 420, 20, 220);
        agregarCampo(panelBusqueda, "CATEGORÍA", cbBuscarCategoria, 660, 20, 220);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBounds(910, 38, 120, 25);
        btnBuscar.addActionListener(e -> cargarTabla());
        panelBusqueda.add(btnBuscar);

        add(panelBusqueda);

        tabla = new JTable();
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1) {
                cargarProductoSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Listado de Productos"));
        scroll.setBounds(20, 315, 1080, 195);
        add(scroll);

        lblRegistros = new JLabel("# de registros: 0", SwingConstants.RIGHT);
        lblRegistros.setBounds(20, 515, 1080, 20);
        add(lblRegistros);

        cargarCombos();
        cargarTabla();
    }

    private void agregarCampo(JPanel panel, String titulo, JComponent campo, int x, int y, int ancho) {
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setBounds(x, y, ancho, 18);
        campo.setBounds(x, y + 18, ancho, 25);
        panel.add(etiqueta);
        panel.add(campo);
    }

    private void cargarCombos() {
        try {
            cbCategoria.removeAllItems();
            cbBuscarCategoria.removeAllItems();
            cbBuscarCategoria.addItem("0 - TODAS");

            CategoriaDAO categoriaDAO = new CategoriaDAO();
            ResultSet rsCategoria = categoriaDAO.listarCategorias();
            while (rsCategoria.next()) {
                String item = rsCategoria.getInt("id_categoria")
                        + " - "
                        + rsCategoria.getString("nombre_categoria");
                cbCategoria.addItem(item);
                cbBuscarCategoria.addItem(item);
            }

            cbProveedor.removeAllItems();
            ProveedorDAO proveedorDAO = new ProveedorDAO();
            ResultSet rsProveedor = proveedorDAO.listarProveedores();
            while (rsProveedor.next()) {
                cbProveedor.addItem(
                        rsProveedor.getInt("id_proveedor")
                        + " - "
                        + rsProveedor.getString("nombre_proveedor")
                );
            }

            cbCatalogo.removeAllItems();
            CatalogoAlmacenDAO catalogoDAO = new CatalogoAlmacenDAO();
            ResultSet rsCatalogo = catalogoDAO.listarCatalogo();
            while (rsCatalogo.next()) {
                cbCatalogo.addItem(
                        rsCatalogo.getInt("id_catalogo")
                        + " - "
                        + rsCatalogo.getString("codigo_material")
                        + " (" + rsCatalogo.getString("unidad_medida") + ")"
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int idDeCombo(JComboBox<String> combo) {
        String item = combo.getSelectedItem().toString();
        return Integer.parseInt(item.split(" - ")[0]);
    }

    private void seleccionarEnCombo(JComboBox<String> combo, String id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).startsWith(id + " - ")) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarTabla() {
        try {
            ProductoDAO dao = new ProductoDAO();
            ResultSet rs = dao.buscarProductos(
                    txtBuscarCodigo.getText().trim(),
                    txtBuscarNombre.getText().trim(),
                    txtBuscarDescripcion.getText().trim(),
                    cbBuscarCategoria.getSelectedIndex() <= 0 ? 0 : idDeCombo(cbBuscarCategoria)
            );

            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("ID");
            modelo.addColumn("Código");
            modelo.addColumn("Nombre");
            modelo.addColumn("Descripción");
            modelo.addColumn("Categoría");
            modelo.addColumn("Proveedor");
            modelo.addColumn("Precio Venta");
            modelo.addColumn("Precio Compra");
            modelo.addColumn("Stock");
            modelo.addColumn("Stock Mín.");
            modelo.addColumn("id_categoria");
            modelo.addColumn("id_proveedor");
            modelo.addColumn("id_catalogo");

            int registros = 0;
            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id_producto"),
                        rs.getString("codigo_producto"),
                        rs.getString("nombre_producto"),
                        rs.getString("descripcion_producto"),
                        rs.getString("nombre_categoria"),
                        rs.getString("proveedor") == null ? "-" : rs.getString("proveedor"),
                        rs.getDouble("precio_producto"),
                        rs.getObject("precio_compra") == null ? "-" : rs.getDouble("precio_compra"),
                        rs.getObject("stock_actual") == null ? 0 : rs.getInt("stock_actual"),
                        rs.getObject("stock_minimo") == null ? 0 : rs.getInt("stock_minimo"),
                        rs.getInt("id_categoria"),
                        rs.getObject("id_proveedor") == null ? 0 : rs.getInt("id_proveedor"),
                        rs.getInt("id_catalogo")
                });
                registros++;
            }

            tabla.setModel(modelo);
            lblRegistros.setText("# de registros: " + registros);

            // columnas internas ocultas (ids para los combos)
            for (int i = 0; i < 3; i++) {
                int columna = tabla.getColumnCount() - 1;
                tabla.getColumnModel().removeColumn(
                        tabla.getColumnModel().getColumn(columna));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarProductoSeleccionado() {
        int fila = tabla.getSelectedRow();

        idProductoSeleccionado = Integer.parseInt(tabla.getModel().getValueAt(fila, 0).toString());

        txtCodigo.setText(tabla.getModel().getValueAt(fila, 1).toString());
        txtNombre.setText(tabla.getModel().getValueAt(fila, 2).toString());
        txtDescripcion.setText(tabla.getModel().getValueAt(fila, 3).toString());
        txtPrecioVenta.setText(tabla.getModel().getValueAt(fila, 6).toString());
        spStock.setValue(Integer.parseInt(tabla.getModel().getValueAt(fila, 8).toString()));
        spStockMinimo.setValue(Integer.parseInt(tabla.getModel().getValueAt(fila, 9).toString()));

        seleccionarEnCombo(cbCategoria, tabla.getModel().getValueAt(fila, 10).toString());
        seleccionarEnCombo(cbProveedor, tabla.getModel().getValueAt(fila, 11).toString());
        seleccionarEnCombo(cbCatalogo, tabla.getModel().getValueAt(fila, 12).toString());
    }

    private Producto leerFormulario() {
        Producto producto = new Producto();
        producto.setCodigoProducto(txtCodigo.getText().trim());
        producto.setNombreProducto(txtNombre.getText().trim());
        producto.setDescripcionProducto(txtDescripcion.getText().trim());
        producto.setPrecioProducto(Double.parseDouble(txtPrecioVenta.getText().trim()));
        producto.setIdCategoria(idDeCombo(cbCategoria));
        producto.setIdCatalogo(idDeCombo(cbCatalogo));
        return producto;
    }

    private void grabarProducto() {
        try {
            if (txtCodigo.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete código y nombre");
                return;
            }

            Producto producto = leerFormulario();

            ProductoDAO dao = new ProductoDAO();
            boolean guardado = dao.registrarProductoCompleto(
                    producto,
                    idDeCombo(cbProveedor),
                    (int) spStock.getValue(),
                    (int) spStockMinimo.getValue()
            );

            if (guardado) {
                JOptionPane.showMessageDialog(this, "Producto grabado correctamente");
                limpiarCampos();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo grabar (verifique que el código no esté repetido)");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void actualizarProducto() {
        try {
            if (idProductoSeleccionado == 0) {
                JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla");
                return;
            }

            Producto producto = leerFormulario();
            producto.setIdProducto(idProductoSeleccionado);

            ProductoDAO dao = new ProductoDAO();
            boolean actualizado = dao.actualizarProductoCompleto(
                    producto,
                    idDeCombo(cbProveedor),
                    (int) spStock.getValue(),
                    (int) spStockMinimo.getValue()
            );

            if (actualizado) {
                JOptionPane.showMessageDialog(this, "Producto actualizado");
                limpiarCampos();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void eliminarProducto() {
        try {
            if (idProductoSeleccionado == 0) {
                JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla");
                return;
            }

            int opcion = JOptionPane.showConfirmDialog(this,
                    "¿Desea eliminar este producto?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION
            );

            if (opcion == JOptionPane.YES_OPTION) {
                ProductoDAO dao = new ProductoDAO();

                if (dao.eliminarProductoCompleto(idProductoSeleccionado)) {
                    JOptionPane.showMessageDialog(this, "Producto eliminado");
                    cargarTabla();
                    limpiarCampos();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "No se pudo eliminar: el producto tiene ventas o ingresos asociados");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void limpiarCampos() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecioVenta.setText("");
        spStock.setValue(0);
        spStockMinimo.setValue(0);

        if (cbCategoria.getItemCount() > 0) cbCategoria.setSelectedIndex(0);
        if (cbProveedor.getItemCount() > 0) cbProveedor.setSelectedIndex(0);
        if (cbCatalogo.getItemCount() > 0) cbCatalogo.setSelectedIndex(0);

        idProductoSeleccionado = 0;
        tabla.clearSelection();
    }
}
