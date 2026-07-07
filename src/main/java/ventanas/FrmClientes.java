package ventanas;

import DAO.ClienteDAO;
import entidades.Correo;
import entidades.Direccion;
import entidades.Persona;
import entidades.Telefono;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;

public class FrmClientes extends JPanel {

    JTextField CodigoText;
    JTextField DniTx;
    JTextField NombreText;
    JTextField ApellidoPaternoTxt;
    JTextField ApellidoMaternoText;
    JComboBox<String> combGenero;

    JTextField txtZona;
    JTextField txtBarrio;
    JTextField txtAvCalle;
    JTextField txtNumeroCasa;

    JTextField txtArea;
    JTextField txtNumeroTelefono;
    JTextField txtEmail;

    JTable tabla;
    JLabel lblRegistros;

    private int idClienteSeleccionado = -1;
    private int idPersonaSeleccionada = -1;
    private int idDireccionSeleccionada = -1;
    private int idTelefonoSeleccionado = -1;
    private int idCorreoSeleccionado = -1;

    public FrmClientes() {
        setLayout(null);
        setBackground(Color.WHITE);

        // ===== TITULO =====
        JLabel lblTitulo = new JLabel("CLIENTES", SwingConstants.CENTER);
        lblTitulo.setBounds(0, 8, 1120, 25);
        add(lblTitulo);

        // ===== PANEL INGRESO DE DATOS =====
        JPanel panelIngreso = new JPanel(null);
        panelIngreso.setBackground(Color.WHITE);
        panelIngreso.setBorder(BorderFactory.createTitledBorder("Ingreso de Datos"));
        panelIngreso.setBounds(20, 40, 700, 290);

        CodigoText = new JTextField();
        CodigoText.setEditable(false);
        DniTx = new JTextField();
        NombreText = new JTextField();
        ApellidoPaternoTxt = new JTextField();
        ApellidoMaternoText = new JTextField();

        combGenero = new JComboBox<>();
        combGenero.addItem("MASCULINO");
        combGenero.addItem("FEMENINO");

        txtZona = new JTextField();
        txtBarrio = new JTextField();
        txtAvCalle = new JTextField();
        txtNumeroCasa = new JTextField();

        txtArea = new JTextField();
        txtNumeroTelefono = new JTextField();
        txtEmail = new JTextField();

        agregarCampo(panelIngreso, "Código:", CodigoText, 20, 25, 210);
        agregarCampo(panelIngreso, "* DNI:", DniTx, 250, 25, 210);
        agregarCampo(panelIngreso, "* Nombres:", NombreText, 480, 25, 210);

        agregarCampo(panelIngreso, "* Apellido Paterno:", ApellidoPaternoTxt, 20, 75, 210);
        agregarCampo(panelIngreso, "Apellido Materno:", ApellidoMaternoText, 250, 75, 210);
        agregarCampo(panelIngreso, "* Sexo:", combGenero, 480, 75, 210);

        agregarCampo(panelIngreso, "* Zona:", txtZona, 20, 125, 210);
        agregarCampo(panelIngreso, "Barrio:", txtBarrio, 250, 125, 210);
        agregarCampo(panelIngreso, "* Av/Calle:", txtAvCalle, 480, 125, 210);

        agregarCampo(panelIngreso, "Número casa:", txtNumeroCasa, 20, 175, 210);
        agregarCampo(panelIngreso, "Teléfono (área):", txtArea, 250, 175, 210);
        agregarCampo(panelIngreso, "* Teléfono (número):", txtNumeroTelefono, 480, 175, 210);

        agregarCampo(panelIngreso, "Email:", txtEmail, 20, 225, 440);

        add(panelIngreso);

        JPanel panelMantenimiento = new JPanel(null);
        panelMantenimiento.setBackground(Color.WHITE);
        panelMantenimiento.setBorder(BorderFactory.createTitledBorder("Mantenimiento"));
        panelMantenimiento.setBounds(740, 40, 170, 290);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBounds(25, 35, 120, 35);
        btnGuardar.addActionListener(e -> guardarCliente());

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setBounds(25, 100, 120, 35);
        btnActualizar.addActionListener(e -> modificarCliente());

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBounds(25, 165, 120, 35);
        btnEliminar.addActionListener(e -> eliminarCliente());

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
                cargarClienteSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Listado de Clientes"));
        scroll.setBounds(20, 340, 1080, 180);
        add(scroll);

        lblRegistros = new JLabel("# de registros: 0", SwingConstants.RIGHT);
        lblRegistros.setBounds(20, 525, 1080, 20);
        add(lblRegistros);

        cargarTablaClientes();
    }

    private void agregarCampo(JPanel panel, String titulo, JComponent campo, int x, int y, int ancho) {
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setBounds(x, y, ancho, 18);
        campo.setBounds(x, y + 18, ancho, 25);
        panel.add(etiqueta);
        panel.add(campo);
    }

    private void guardarCliente() {
        try {
            Direccion direccion = new Direccion();
            direccion.setZona(txtZona.getText());
            direccion.setBarrio(txtBarrio.getText());
            direccion.setAvCalle(txtAvCalle.getText());
            direccion.setNumeroCasa(txtNumeroCasa.getText());

            Telefono telefono = new Telefono();
            telefono.setArea(txtArea.getText());
            telefono.setNumero(txtNumeroTelefono.getText());
            telefono.setTelefonoTipo("Celular");

            Correo correo = new Correo();
            correo.setEmail(txtEmail.getText());
            correo.setEmailTipo("Personal");

            Persona persona = new Persona();
            persona.setNombre(NombreText.getText());
            persona.setApellidoPaterno(ApellidoPaternoTxt.getText());
            persona.setApellidoMaterno(ApellidoMaternoText.getText());
            persona.setDocumentoIdentidad(DniTx.getText());

            if (combGenero.getSelectedItem().toString().equals("MASCULINO")) {
                persona.setIdGenero(1);
            } else {
                persona.setIdGenero(2);
            }

            ClienteDAO dao = new ClienteDAO();

            if (dao.registrarCliente(direccion, telefono, correo, persona)) {
                JOptionPane.showMessageDialog(this, "Cliente registrado correctamente");
                limpiarCampos();
                cargarTablaClientes();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar cliente");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void modificarCliente() {
        if (idClienteSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla.");
            return;
        }
        try {
            Direccion direccion = new Direccion();
            direccion.setZona(txtZona.getText());
            direccion.setBarrio(txtBarrio.getText());
            direccion.setAvCalle(txtAvCalle.getText());
            direccion.setNumeroCasa(txtNumeroCasa.getText());

            Telefono telefono = new Telefono();
            telefono.setArea(txtArea.getText());
            telefono.setNumero(txtNumeroTelefono.getText());
            telefono.setTelefonoTipo("Celular");

            Correo correo = new Correo();
            correo.setEmail(txtEmail.getText());
            correo.setEmailTipo("Personal");

            Persona persona = new Persona();
            persona.setNombre(NombreText.getText());
            persona.setApellidoPaterno(ApellidoPaternoTxt.getText());
            persona.setApellidoMaterno(ApellidoMaternoText.getText());
            persona.setDocumentoIdentidad(DniTx.getText());

            if (combGenero.getSelectedItem().toString().equals("MASCULINO")) {
                persona.setIdGenero(1);
            } else {
                persona.setIdGenero(2);
            }

            ClienteDAO dao = new ClienteDAO();

            boolean actualizado = dao.modificarCliente(
                    idPersonaSeleccionada,
                    idDireccionSeleccionada,
                    idTelefonoSeleccionado,
                    idCorreoSeleccionado,
                    direccion,
                    telefono,
                    correo,
                    persona
            );

            if (actualizado) {
                JOptionPane.showMessageDialog(this, "Cliente actualizado correctamente.");
                limpiarCampos();
                cargarTablaClientes();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void eliminarCliente() {
        if (idClienteSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar este cliente?", "Confirmar", JOptionPane.YES_NO_OPTION);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        ClienteDAO dao = new ClienteDAO();
        if (dao.eliminarCliente(
                idClienteSeleccionado,
                idPersonaSeleccionada,
                idDireccionSeleccionada,
                idTelefonoSeleccionado,
                idCorreoSeleccionado)) {
            JOptionPane.showMessageDialog(this, "Cliente eliminado.");
            limpiarCampos();
            cargarTablaClientes();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo eliminar (puede tener ventas registradas).");
        }
    }

    private void limpiarCampos() {
        CodigoText.setText("");
        DniTx.setText("");
        NombreText.setText("");
        ApellidoPaternoTxt.setText("");
        ApellidoMaternoText.setText("");

        txtZona.setText("");
        txtBarrio.setText("");
        txtAvCalle.setText("");
        txtNumeroCasa.setText("");

        txtArea.setText("");
        txtNumeroTelefono.setText("");
        txtEmail.setText("");

        combGenero.setSelectedIndex(0);

        idClienteSeleccionado = -1;
        idPersonaSeleccionada = -1;
        idDireccionSeleccionada = -1;
        idTelefonoSeleccionado = -1;
        idCorreoSeleccionado = -1;

        tabla.clearSelection();
    }

    private void cargarTablaClientes() {
        try {
            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("ID");
            modelo.addColumn("DNI");
            modelo.addColumn("Nombres");
            modelo.addColumn("Apellido P.");
            modelo.addColumn("Apellido M.");
            modelo.addColumn("Email");
            modelo.addColumn("Teléfono");

            ClienteDAO dao = new ClienteDAO();
            ResultSet rs = dao.listarClientes();

            int registros = 0;
            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id_cliente"),
                        rs.getString("documento_identidad"),
                        rs.getString("nombre"),
                        rs.getString("apellido_paterno"),
                        rs.getString("apellido_materno"),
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

    private void cargarClienteSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1)
            return;

        try {
            int idCliente = Integer.parseInt(tabla.getValueAt(fila, 0).toString());
            idClienteSeleccionado = idCliente;

            ClienteDAO dao = new ClienteDAO();
            ResultSet rs = dao.obtenerCliente(idCliente);
            if (rs.next()) {
                idPersonaSeleccionada = rs.getInt("id_persona");
                idDireccionSeleccionada = rs.getInt("id_direccion");
                idTelefonoSeleccionado = rs.getInt("id_telefono");
                idCorreoSeleccionado = rs.getInt("id_correo");

                CodigoText.setText(String.valueOf(idCliente));
                DniTx.setText(rs.getString("documento_identidad"));
                NombreText.setText(rs.getString("nombre"));
                ApellidoPaternoTxt.setText(rs.getString("apellido_paterno"));
                ApellidoMaternoText.setText(rs.getString("apellido_materno"));

                txtZona.setText(rs.getString("zona"));
                txtBarrio.setText(rs.getString("barrio"));
                txtAvCalle.setText(rs.getString("av_calle"));
                txtNumeroCasa.setText(rs.getString("numero_casa"));

                txtArea.setText(rs.getString("area"));
                txtNumeroTelefono.setText(rs.getString("numero"));
                txtEmail.setText(rs.getString("email"));

                if (rs.getInt("id_genero") == 1) {
                    combGenero.setSelectedItem("MASCULINO");
                } else {
                    combGenero.setSelectedItem("FEMENINO");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
