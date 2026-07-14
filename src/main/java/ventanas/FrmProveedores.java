package ventanas;

import DAO.ProveedorDAO;
import entidades.Correo;
import entidades.Direccion;
import entidades.Persona;
import entidades.Proveedor;
import entidades.Telefono;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;

public class FrmProveedores extends JPanel {
    JTextField txtNombreProveedor;

    JTextField txtNombre;
    JTextField txtApellidoPaterno;
    JTextField txtApellidoMaterno;
    JTextField txtDocumento;
    JTextField txtEmail;

    JTextField txtZona;
    JTextField txtBarrio;
    JTextField txtAvCalle;
    JTextField txtNumeroCasa;

    JTextField txtArea;
    JTextField txtNumeroTelefono;

    JComboBox<String> cbGenero;

    JTable tabla;
    JLabel lblRegistros;

    private int idProveedorSeleccionado = -1;
    private int idPersonaSeleccionada = -1;
    private int idDireccionSeleccionada = -1;
    private int idTelefonoSeleccionado = -1;
    private int idCorreoSeleccionado = -1;

    public FrmProveedores() {
        setLayout(null);
        setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("PROVEEDORES", SwingConstants.CENTER);
        lblTitulo.setBounds(0, 8, 1120, 25);
        add(lblTitulo);

        JPanel panelIngreso = new JPanel(null);
        panelIngreso.setBackground(Color.WHITE);
        panelIngreso.setBorder(BorderFactory.createTitledBorder("Ingreso de Datos"));
        panelIngreso.setBounds(20, 40, 700, 290);

        txtNombreProveedor = new JTextField();
        txtNombre = new JTextField();
        txtApellidoPaterno = new JTextField();
        txtApellidoMaterno = new JTextField();
        txtDocumento = new JTextField();
        txtEmail = new JTextField();

        cbGenero = new JComboBox<>();
        cbGenero.addItem("Masculino");
        cbGenero.addItem("Femenino");

        txtZona = new JTextField();
        txtBarrio = new JTextField();
        txtAvCalle = new JTextField();
        txtNumeroCasa = new JTextField();

        txtArea = new JTextField();
        txtNumeroTelefono = new JTextField();


        agregarCampo(panelIngreso, "* Nombre del proveedor (empresa):", txtNombreProveedor, 20, 25, 440);
        agregarCampo(panelIngreso, "* Documento contacto:", txtDocumento, 480, 25, 210);


        agregarCampo(panelIngreso, "* Nombre contacto:", txtNombre, 20, 75, 210);
        agregarCampo(panelIngreso, "* Apellido Paterno:", txtApellidoPaterno, 250, 75, 210);
        agregarCampo(panelIngreso, "Apellido Materno:", txtApellidoMaterno, 480, 75, 210);

        agregarCampo(panelIngreso, "* Género:", cbGenero, 20, 125, 210);
        agregarCampo(panelIngreso, "Email:", txtEmail, 250, 125, 210);
        agregarCampo(panelIngreso, "* Zona:", txtZona, 480, 125, 210);

        agregarCampo(panelIngreso, "Barrio:", txtBarrio, 20, 175, 210);
        agregarCampo(panelIngreso, "* Av/Calle:", txtAvCalle, 250, 175, 210);
        agregarCampo(panelIngreso, "Número casa:", txtNumeroCasa, 480, 175, 210);

        agregarCampo(panelIngreso, "Teléfono (área):", txtArea, 20, 225, 210);
        agregarCampo(panelIngreso, "* Teléfono (número):", txtNumeroTelefono, 250, 225, 210);

        add(panelIngreso);

        JPanel panelMantenimiento = new JPanel(null);
        panelMantenimiento.setBackground(Color.WHITE);
        panelMantenimiento.setBorder(BorderFactory.createTitledBorder("Mantenimiento"));
        panelMantenimiento.setBounds(740, 40, 170, 290);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBounds(25, 35, 120, 35);
        btnGuardar.addActionListener(e -> guardarProveedor());

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setBounds(25, 100, 120, 35);
        btnActualizar.addActionListener(e -> modificarProveedor());

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBounds(25, 165, 120, 35);
        btnEliminar.addActionListener(e -> eliminarProveedor());

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBounds(25, 230, 120, 35);
        btnLimpiar.addActionListener(e -> limpiarCampos());

        panelMantenimiento.add(btnGuardar);
        panelMantenimiento.add(btnActualizar);
        panelMantenimiento.add(btnEliminar);
        panelMantenimiento.add(btnLimpiar);

        add(panelMantenimiento);

        tabla = new JTable();
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarProveedorSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Listado de Proveedores"));
        scroll.setBounds(20, 340, 1080, 180);
        add(scroll);

        lblRegistros = new JLabel("# de registros: 0", SwingConstants.RIGHT);
        lblRegistros.setBounds(20, 525, 1080, 20);
        add(lblRegistros);

        cargarTablaProveedores();
    }

    private void agregarCampo(JPanel panel, String titulo, JComponent campo, int x, int y, int ancho) {
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setBounds(x, y, ancho, 18);
        campo.setBounds(x, y + 18, ancho, 25);
        panel.add(etiqueta);
        panel.add(campo);
    }

    private Direccion leerDireccion() {
        Direccion direccion = new Direccion();
        direccion.setZona(txtZona.getText());
        direccion.setBarrio(txtBarrio.getText());
        direccion.setAvCalle(txtAvCalle.getText());
        direccion.setNumeroCasa(txtNumeroCasa.getText());
        return direccion;
    }

    private Telefono leerTelefono() {
        Telefono telefono = new Telefono();
        telefono.setArea(txtArea.getText());
        telefono.setNumero(txtNumeroTelefono.getText());
        telefono.setTelefonoTipo("Fijo");
        return telefono;
    }

    private Correo leerCorreo() {
        Correo correo = new Correo();
        correo.setEmail(txtEmail.getText());
        correo.setEmailTipo("Empresa");
        return correo;
    }

    private Persona leerPersona() {
        Persona persona = new Persona();
        persona.setNombre(txtNombre.getText());
        persona.setApellidoPaterno(txtApellidoPaterno.getText());
        persona.setApellidoMaterno(txtApellidoMaterno.getText());
        persona.setDocumentoIdentidad(txtDocumento.getText());

        if (cbGenero.getSelectedItem().toString().equals("Masculino")) {
            persona.setIdGenero(1);
        } else {
            persona.setIdGenero(2);
        }
        return persona;
    }

    private Proveedor leerProveedor() {
        Proveedor proveedor = new Proveedor();
        proveedor.setNombreProveedor(txtNombreProveedor.getText());
        return proveedor;
    }

    private void guardarProveedor() {
        try {
            ProveedorDAO dao = new ProveedorDAO();

            if (dao.registrarProveedor(leerDireccion(), leerTelefono(), leerCorreo(), leerPersona(), leerProveedor())) {
                JOptionPane.showMessageDialog(this, "Proveedor registrado correctamente");
                limpiarCampos();
                cargarTablaProveedores();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar proveedor");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void modificarProveedor() {
        if (idProveedorSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor de la tabla.");
            return;
        }
        try {
            ProveedorDAO dao = new ProveedorDAO();

            boolean actualizado = dao.modificarProveedor(
                    idProveedorSeleccionado,
                    idPersonaSeleccionada,
                    idDireccionSeleccionada,
                    idTelefonoSeleccionado,
                    idCorreoSeleccionado,
                    leerDireccion(),
                    leerTelefono(),
                    leerCorreo(),
                    leerPersona(),
                    leerProveedor()
            );

            if (actualizado) {
                JOptionPane.showMessageDialog(this, "Proveedor actualizado correctamente.");
                limpiarCampos();
                cargarTablaProveedores();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void eliminarProveedor() {
        if (idProveedorSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor.");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar este proveedor?", "Confirmar", JOptionPane.YES_NO_OPTION);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        ProveedorDAO dao = new ProveedorDAO();
        if (dao.eliminarProveedor(
                idProveedorSeleccionado,
                idPersonaSeleccionada,
                idDireccionSeleccionada,
                idTelefonoSeleccionado,
                idCorreoSeleccionado
        )) {
            JOptionPane.showMessageDialog(this, "Proveedor eliminado.");
            limpiarCampos();
            cargarTablaProveedores();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo eliminar: el proveedor tiene productos o ingresos asociados.");
        }
    }

    private void limpiarCampos() {
        txtNombreProveedor.setText("");

        txtNombre.setText("");
        txtApellidoPaterno.setText("");
        txtApellidoMaterno.setText("");
        txtDocumento.setText("");
        txtEmail.setText("");

        txtZona.setText("");
        txtBarrio.setText("");
        txtAvCalle.setText("");
        txtNumeroCasa.setText("");

        txtArea.setText("");
        txtNumeroTelefono.setText("");

        cbGenero.setSelectedIndex(0);

        idProveedorSeleccionado = -1;
        idPersonaSeleccionada = -1;
        idDireccionSeleccionada = -1;
        idTelefonoSeleccionado = -1;
        idCorreoSeleccionado = -1;

        tabla.clearSelection();
    }

    private void cargarTablaProveedores() {
        try {
            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("ID");
            modelo.addColumn("Proveedor");
            modelo.addColumn("Contacto");
            modelo.addColumn("Apellido");
            modelo.addColumn("Correo");
            modelo.addColumn("Telefono");

            ProveedorDAO dao = new ProveedorDAO();
            ResultSet rs = dao.listarProveedores();

            int registros = 0;
            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id_proveedor"),
                        rs.getString("nombre_proveedor"),
                        rs.getString("nombre"),
                        rs.getString("apellido_paterno"),
                        rs.getString("email"),
                        rs.getString("numero")
                });
                registros++;
            }

            tabla.setModel(modelo);
            lblRegistros.setText("# de registros: " + registros);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarProveedorSeleccionado() {
        try {
            int fila = tabla.getSelectedRow();
            if (fila == -1)
                return;

            idProveedorSeleccionado = Integer.parseInt(tabla.getValueAt(fila, 0).toString());

            ProveedorDAO dao = new ProveedorDAO();
            ResultSet rs = dao.obtenerProveedor(idProveedorSeleccionado);
            if (rs.next()) {
                idPersonaSeleccionada = rs.getInt("id_persona");
                idDireccionSeleccionada = rs.getInt("id_direccion");
                idTelefonoSeleccionado = rs.getInt("id_telefono");
                idCorreoSeleccionado = rs.getInt("id_correo");

                txtNombreProveedor.setText(rs.getString("nombre_proveedor"));

                txtNombre.setText(rs.getString("nombre"));
                txtApellidoPaterno.setText(rs.getString("apellido_paterno"));
                txtApellidoMaterno.setText(rs.getString("apellido_materno"));
                txtDocumento.setText(rs.getString("documento_identidad"));
                txtEmail.setText(rs.getString("email"));

                txtZona.setText(rs.getString("zona"));
                txtBarrio.setText(rs.getString("barrio"));
                txtAvCalle.setText(rs.getString("av_calle"));
                txtNumeroCasa.setText(rs.getString("numero_casa"));

                txtArea.setText(rs.getString("area"));
                txtNumeroTelefono.setText(rs.getString("numero"));

                if (rs.getInt("id_genero") == 1) {
                    cbGenero.setSelectedItem("Masculino");
                } else {
                    cbGenero.setSelectedItem("Femenino");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
