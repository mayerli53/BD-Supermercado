package ventanas;

import DAO.EmpleadoDAO;
import entidades.Direccion;
import entidades.Empleado;
import entidades.Persona;
import entidades.Telefono;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;

public class FrmEmpleados extends JPanel {
    JTextField txtNombre;
    JTextField txtApellidoPaterno;
    JTextField txtApellidoMaterno;
    JTextField txtDocumento;

    JTextField txtCargo;
    JComboBox<String> cbTurno;

    JTextField txtZona;
    JTextField txtBarrio;
    JTextField txtAvCalle;
    JTextField txtNumeroCasa;

    JTextField txtArea;
    JTextField txtNumeroTelefono;

    JComboBox<String> cbGenero;

    JTable tabla;
    JLabel lblRegistros;

    private int idEmpleadoSeleccionado = -1;
    private int idPersonaSeleccionada = -1;
    private int idDireccionSeleccionada = -1;
    private int idTelefonoSeleccionado = -1;

    public FrmEmpleados() {
        setLayout(null);
        setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("EMPLEADOS", SwingConstants.CENTER);
        lblTitulo.setBounds(0, 8, 1120, 25);
        add(lblTitulo);

        JPanel panelIngreso = new JPanel(null);
        panelIngreso.setBackground(Color.WHITE);
        panelIngreso.setBorder(BorderFactory.createTitledBorder("Ingreso de Datos"));
        panelIngreso.setBounds(20, 40, 700, 290);

        txtNombre = new JTextField();
        txtApellidoPaterno = new JTextField();
        txtApellidoMaterno = new JTextField();
        txtDocumento = new JTextField();
        txtCargo = new JTextField();

        cbGenero = new JComboBox<>();
        cbGenero.addItem("Masculino");
        cbGenero.addItem("Femenino");

        cbTurno = new JComboBox<>();
        cbTurno.addItem("Mañana");
        cbTurno.addItem("Tarde");
        cbTurno.addItem("Noche");

        txtZona = new JTextField();
        txtBarrio = new JTextField();
        txtAvCalle = new JTextField();
        txtNumeroCasa = new JTextField();

        txtArea = new JTextField();
        txtNumeroTelefono = new JTextField();

        agregarCampo(panelIngreso, "* Documento:", txtDocumento, 20, 25, 210);
        agregarCampo(panelIngreso, "* Nombres:", txtNombre, 250, 25, 210);
        agregarCampo(panelIngreso, "* Apellido Paterno:", txtApellidoPaterno, 480, 25, 210);

        agregarCampo(panelIngreso, "Apellido Materno:", txtApellidoMaterno, 20, 75, 210);
        agregarCampo(panelIngreso, "* Género:", cbGenero, 250, 75, 210);
        agregarCampo(panelIngreso, "* Cargo:", txtCargo, 480, 75, 210);

        agregarCampo(panelIngreso, "* Turno:", cbTurno, 20, 125, 210);
        agregarCampo(panelIngreso, "* Zona:", txtZona, 250, 125, 210);
        agregarCampo(panelIngreso, "Barrio:", txtBarrio, 480, 125, 210);

        agregarCampo(panelIngreso, "* Av/Calle:", txtAvCalle, 20, 175, 210);
        agregarCampo(panelIngreso, "Número casa:", txtNumeroCasa, 250, 175, 210);
        agregarCampo(panelIngreso, "Teléfono (área):", txtArea, 480, 175, 210);

        agregarCampo(panelIngreso, "* Teléfono (número):", txtNumeroTelefono, 20, 225, 210);

        add(panelIngreso);

        JPanel panelMantenimiento = new JPanel(null);
        panelMantenimiento.setBackground(Color.WHITE);
        panelMantenimiento.setBorder(BorderFactory.createTitledBorder("Mantenimiento"));
        panelMantenimiento.setBounds(740, 40, 170, 290);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBounds(25, 35, 120, 35);
        btnGuardar.addActionListener(e -> guardarEmpleado());

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setBounds(25, 100, 120, 35);
        btnActualizar.addActionListener(e -> modificarEmpleado());

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBounds(25, 165, 120, 35);
        btnEliminar.addActionListener(e -> eliminarEmpleado());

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
                cargarEmpleadoSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Listado de Empleados"));
        scroll.setBounds(20, 340, 1080, 180);
        add(scroll);

        lblRegistros = new JLabel("# de registros: 0", SwingConstants.RIGHT);
        lblRegistros.setBounds(20, 525, 1080, 20);
        add(lblRegistros);

        cargarTablaEmpleados();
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
        telefono.setTelefonoTipo("Celular");
        return telefono;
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

    private Empleado leerEmpleado() {
        Empleado empleado = new Empleado();
        empleado.setCargoEmpleado(txtCargo.getText());
        empleado.setTurnoEmpleado(cbTurno.getSelectedItem().toString());
        return empleado;
    }

    private void guardarEmpleado() {
        try {
            EmpleadoDAO dao = new EmpleadoDAO();

            if (dao.registrarEmpleado(leerDireccion(), leerTelefono(), leerPersona(), leerEmpleado())) {
                JOptionPane.showMessageDialog(this, "Empleado registrado correctamente");
                limpiarCampos();
                cargarTablaEmpleados();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar empleado");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void modificarEmpleado() {
        if (idEmpleadoSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un empleado de la tabla.");
            return;
        }
        try {
            EmpleadoDAO dao = new EmpleadoDAO();

            boolean actualizado = dao.modificarEmpleado(
                    idEmpleadoSeleccionado,
                    idPersonaSeleccionada,
                    idDireccionSeleccionada,
                    idTelefonoSeleccionado,
                    leerDireccion(),
                    leerTelefono(),
                    leerPersona(),
                    leerEmpleado()
            );

            if (actualizado) {
                JOptionPane.showMessageDialog(this, "Empleado actualizado correctamente.");
                limpiarCampos();
                cargarTablaEmpleados();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void eliminarEmpleado() {
        if (idEmpleadoSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un empleado.");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar este empleado?", "Confirmar", JOptionPane.YES_NO_OPTION);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        EmpleadoDAO dao = new EmpleadoDAO();
        if (dao.eliminarEmpleado(
                idEmpleadoSeleccionado,
                idPersonaSeleccionada,
                idDireccionSeleccionada,
                idTelefonoSeleccionado
        )) {
            JOptionPane.showMessageDialog(this, "Empleado eliminado.");
            limpiarCampos();
            cargarTablaEmpleados();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo eliminar: el empleado tiene ventas o usuario asociado.");
        }
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtApellidoPaterno.setText("");
        txtApellidoMaterno.setText("");
        txtDocumento.setText("");
        txtCargo.setText("");

        txtZona.setText("");
        txtBarrio.setText("");
        txtAvCalle.setText("");
        txtNumeroCasa.setText("");

        txtArea.setText("");
        txtNumeroTelefono.setText("");

        cbGenero.setSelectedIndex(0);
        cbTurno.setSelectedIndex(0);

        idEmpleadoSeleccionado = -1;
        idPersonaSeleccionada = -1;
        idDireccionSeleccionada = -1;
        idTelefonoSeleccionado = -1;

        tabla.clearSelection();
    }

    private void cargarTablaEmpleados() {
        try {
            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("ID");
            modelo.addColumn("Nombre");
            modelo.addColumn("Apellido P.");
            modelo.addColumn("Apellido M.");
            modelo.addColumn("Documento");
            modelo.addColumn("Cargo");
            modelo.addColumn("Turno");
            modelo.addColumn("Telefono");

            EmpleadoDAO dao = new EmpleadoDAO();
            ResultSet rs = dao.listarEmpleados();

            int registros = 0;
            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id_empleado"),
                        rs.getString("nombre"),
                        rs.getString("apellido_paterno"),
                        rs.getString("apellido_materno"),
                        rs.getString("documento_identidad"),
                        rs.getString("cargo_empleado"),
                        rs.getString("turno_empleado"),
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

    private void cargarEmpleadoSeleccionado() {
        try {
            int fila = tabla.getSelectedRow();
            if (fila == -1)
                return;

            idEmpleadoSeleccionado = Integer.parseInt(tabla.getValueAt(fila, 0).toString());

            EmpleadoDAO dao = new EmpleadoDAO();
            ResultSet rs = dao.obtenerEmpleado(idEmpleadoSeleccionado);
            if (rs.next()) {
                idPersonaSeleccionada = rs.getInt("id_persona");
                idDireccionSeleccionada = rs.getInt("id_direccion");
                idTelefonoSeleccionado = rs.getInt("id_telefono");

                txtNombre.setText(rs.getString("nombre"));
                txtApellidoPaterno.setText(rs.getString("apellido_paterno"));
                txtApellidoMaterno.setText(rs.getString("apellido_materno"));
                txtDocumento.setText(rs.getString("documento_identidad"));

                txtCargo.setText(rs.getString("cargo_empleado"));
                cbTurno.setSelectedItem(rs.getString("turno_empleado"));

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
