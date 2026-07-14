package ventanas;

import javax.swing.*;
import java.awt.*;

public class FrmMenuPrincipal extends JFrame {

    private final JLabel lblModulo;
    private final JPanel panelContenido;
    private final CardLayout cardLayout;

    private FrmVentas panelVentas;
    private FrmHistorialVentas panelHistorial;
    private FrmReporteVentas panelReporteVentas;
    private FrmReporteProductos panelReporteProductos;
    private FrmDashboard panelDashboard;

    public FrmMenuPrincipal() {
        this("admin");
    }

    public FrmMenuPrincipal(String usuario) {
        setTitle("Punto de venta - Supermercado");
        setSize(1150, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JMenuBar menuBar = new JMenuBar();

        JMenu menuInformacion = new JMenu("Información");
        JMenuItem itemAcercaDe = new JMenuItem("Acerca de");
        itemAcercaDe.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "Sistema de Supermercado\nBase de Datos - Proyecto")
        );
        menuInformacion.add(itemAcercaDe);

        JMenu menuSesion = new JMenu("Sesión");
        JMenuItem itemCerrarSesion = new JMenuItem("Cerrar sesión");
        itemCerrarSesion.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        menuSesion.add(itemCerrarSesion);

        menuBar.add(menuInformacion);
        menuBar.add(menuSesion);
        setJMenuBar(menuBar);

        JToolBar barra = new JToolBar();
        barra.setFloatable(false);

        JButton btnClientes = new JButton("Clientes");
        JButton btnProductos = new JButton("Productos");
        JButton btnVentas = new JButton("Ventas");
        JButton btnHistorial = new JButton("Buscar Venta");
        JButton btnEmpleados = new JButton("Empleados");
        JButton btnProveedores = new JButton("Proveedores");
        JButton btnReporteVentas = new JButton("Reporte Ventas");
        JButton btnReporteProductos = new JButton("Reporte Productos");
        JButton btnDashboard = new JButton("Dashboard");

        barra.add(btnClientes);
        barra.addSeparator();
        barra.add(btnProductos);
        barra.addSeparator();
        barra.add(btnVentas);
        barra.addSeparator();
        barra.add(btnHistorial);
        barra.addSeparator();
        barra.add(btnEmpleados);
        barra.addSeparator();
        barra.add(btnProveedores);
        barra.addSeparator();
        barra.add(btnReporteVentas);
        barra.addSeparator();
        barra.add(btnReporteProductos);
        barra.add(btnDashboard);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        lblModulo = new JLabel("Clientes");
        lblModulo.setFont(lblModulo.getFont().deriveFont(Font.BOLD, 20f));

        JLabel lblUsuario = new JLabel("Usuario: " + usuario);

        cabecera.add(lblModulo, BorderLayout.WEST);
        cabecera.add(lblUsuario, BorderLayout.EAST);

        JPanel panelNorte = new JPanel(new BorderLayout());
        panelNorte.add(barra, BorderLayout.NORTH);
        panelNorte.add(cabecera, BorderLayout.SOUTH);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);

        panelVentas = new FrmVentas();
        panelHistorial = new FrmHistorialVentas();
        panelReporteVentas = new FrmReporteVentas();
        panelReporteProductos = new FrmReporteProductos();
        panelDashboard = new FrmDashboard();

        panelContenido.add(new FrmClientes(), "Clientes");
        panelContenido.add(new FrmProductos(), "Productos");
        panelContenido.add(panelVentas, "Ventas");
        panelContenido.add(panelHistorial, "Buscar Venta");
        panelContenido.add(new FrmEmpleados(), "Empleados");
        panelContenido.add(new FrmProveedores(), "Proveedores");
        panelContenido.add(panelReporteVentas, "Reporte Ventas");
        panelContenido.add(panelReporteProductos, "Reporte Productos");
        panelContenido.add(panelDashboard, "Dashboard");

        btnClientes.addActionListener(e -> mostrarModulo("Clientes"));
        btnProductos.addActionListener(e -> mostrarModulo("Productos"));
        btnVentas.addActionListener(e -> mostrarModulo("Ventas"));
        btnHistorial.addActionListener(e -> mostrarModulo("Buscar Venta"));
        btnEmpleados.addActionListener(e -> mostrarModulo("Empleados"));
        btnProveedores.addActionListener(e -> mostrarModulo("Proveedores"));
        btnReporteVentas.addActionListener(e -> mostrarModulo("Reporte Ventas"));
        btnReporteProductos.addActionListener(e -> mostrarModulo("Reporte Productos"));
        btnDashboard.addActionListener(e -> mostrarModulo("Dashboard"));

        add(panelNorte, BorderLayout.NORTH);
        add(panelContenido, BorderLayout.CENTER);

        setVisible(true);
    }

    private void mostrarModulo(String nombre) {
        lblModulo.setText(nombre);

        if (nombre.equals("Ventas")) {
            panelVentas.refrescarDatos();
        } else if (nombre.equals("Buscar Venta")) {
            panelHistorial.refrescarDatos();
        } else if (nombre.equals("Reporte Ventas")) {
            panelReporteVentas.refrescarDatos();
        } else if (nombre.equals("Reporte Productos")) {
            panelReporteProductos.refrescarDatos();
        } else if (nombre.equals("Dashboard")) {
            panelDashboard.refrescarDatos();
        }

        cardLayout.show(panelContenido, nombre);
    }
}
