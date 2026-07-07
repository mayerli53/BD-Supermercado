package ventanas;

import javax.swing.*;

public class VentanaMenuPrincipal extends JFrame{

    public VentanaMenuPrincipal(){
        setTitle("Supermercado") ;
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane pestañas = new JTabbedPane();

        JPanel inventario = new JPanel();
        JPanel ventas = new JPanel();
        JPanel historial = new JPanel();
        JPanel clientes = new JPanel();
        JPanel empleados = new JPanel();

        pestañas.addTab("Inventario", inventario);
        pestañas.addTab("Ventas", ventas);
        pestañas.addTab("Historial de ventas", historial);
        pestañas.addTab("Clientes", clientes);
        pestañas.addTab("Empleados", empleados);

        add(pestañas);

        setVisible(true);
    }
}
