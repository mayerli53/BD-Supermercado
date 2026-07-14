package ventanas;

import conexion.Conexion;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PanelEstadisticoDashboard extends JPanel {

    private JComboBox<String> selectorReporte;
    private JFreeChart grafico;
    private ChartPanel panelGrafico;
    private DefaultPieDataset<String> dataset;
    private JTable tablaResultados;
    private DefaultTableModel modeloTabla;

    public PanelEstadisticoDashboard() {
        setLayout(new BorderLayout());

        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel lblSeleccionar = new JLabel("Seleccione Reporte a Analizar: ");
        lblSeleccionar.setFont(new Font("Arial", Font.BOLD, 14));

        String[] reportes = {
            "1. Ventas por Categoria de Producto",
            "2. Métodos de Pago mas Utilizados",
            "3. Top 5 Productos mas Vendidos",
            "4. Ingresos por Clientes VIP",
            "5. Ventas por Dia de la Semana",
            "6. Distribucion de Ventas por Horario",
            "7. Ventas por Empleado (Vendedor)",
            "8. Productos con Stock Critico",
            "9. Ventas por Mes",
            "10. Distribucion Stock por Categoria"
        };
        selectorReporte = new JComboBox<>(reportes);
        selectorReporte.setFont(new Font("Arial", Font.PLAIN, 13));
        selectorReporte.setPreferredSize(new Dimension(350, 30));

        selectorReporte.addActionListener(e -> cargarDatosReporte());

        panelSuperior.add(lblSeleccionar);
        panelSuperior.add(selectorReporte);
        add(panelSuperior, BorderLayout.NORTH);

        JSplitPane panelDividido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        panelDividido.setDividerLocation(600);
        panelDividido.setResizeWeight(0.5);

        dataset = new DefaultPieDataset<>();
        grafico = ChartFactory.createPieChart(
                "Estadistica de Ventas",
                dataset, true, true, false
        );

        PiePlot<?> plot = (PiePlot<?>) grafico.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setLabelFont(new Font("Arial", Font.PLAIN, 11));

        panelGrafico = new ChartPanel(grafico);
        panelGrafico.setBorder(BorderFactory.createTitledBorder("Representacion Grafica"));
        panelDividido.setLeftComponent(panelGrafico);

        modeloTabla = new DefaultTableModel(new Object[]{"Concepto / Detalle", "Monto Total / Cantidad"}, 0);
        tablaResultados = new JTable(modeloTabla);
        tablaResultados.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaResultados.setRowHeight(25);

        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Detalle Ventas e Ingresos"));
        panelDividido.setRightComponent(scrollTabla);

        add(panelDividido, BorderLayout.CENTER);

        cargarDatosReporte();
    }

    public void refrescarDatos() {
        cargarDatosReporte();
    }


    private void cargarDatosReporte() {
        int seleccion = selectorReporte.getSelectedIndex();
        String sql = "";
        String tituloGrafico = "";
        String columnaConcepto = "";
        String columnaValor = "";

        switch (seleccion) {
            case 0: // 1 Ventas por Categoría
                sql = """
                    SELECT c.nombre_categoria AS concepto,
                           SUM(dv.cantidad_producto * dv.precio_aplicado) AS valor
                    FROM Detalle_Venta dv
                    JOIN Producto p ON dv.id_producto = p.id_producto
                    JOIN Categoria c ON p.id_categoria = c.id_categoria
                    GROUP BY c.nombre_categoria
                    """;
                tituloGrafico = "Distribucion de Ventas por Categoria";
                columnaConcepto = "Categoria";
                columnaValor = "Total Recaudado";
                break;
            case 1: // 2 Métodos de pago
                sql = """
                    SELECT tipo_pago AS concepto, SUM(monto_pago) AS valor
                    FROM Pago
                    GROUP BY tipo_pago
                    """;
                tituloGrafico = "Participacion por Tipo de Pago";
                columnaConcepto = "Metodo de Pago";
                columnaValor = "Total Recaudado";
                break;
            case 2: // 3. Top 5 productos
                sql = """
                    SELECT p.nombre_producto AS concepto,
                           SUM(dv.cantidad_producto) AS valor
                    FROM Detalle_Venta dv
                    JOIN Producto p ON dv.id_producto = p.id_producto
                    GROUP BY p.nombre_producto
                    ORDER BY valor DESC
                    LIMIT 5
                    """;
                tituloGrafico = "Top 5 Productos mas Vendidos";
                columnaConcepto = "Producto";
                columnaValor = "Unidades Vendidas";
                break;
            case 3:
                sql = """
                    SELECT CONCAT(pe.nombre, ' ', pe.apellido_paterno) AS concepto,
                           SUM(dv.cantidad_producto * dv.precio_aplicado) AS valor
                    FROM Venta v
                    JOIN Detalle_Venta dv ON v.id_venta = dv.id_venta
                    JOIN Cliente cl ON v.id_cliente = cl.id_cliente
                    JOIN Persona pe ON cl.id_persona = pe.id_persona
                    GROUP BY concepto
                    ORDER BY valor DESC
                    LIMIT 5
                    """;
                tituloGrafico = "Clientes que más Compras Realizan";
                columnaConcepto = "Cliente";
                columnaValor = "Total Comprado";
                break;
            case 4:
                sql = """
                    SELECT DAYNAME(v.fecha_venta) AS concepto,
                           SUM(dv.cantidad_producto * dv.precio_aplicado) AS valor
                    FROM Venta v
                    JOIN Detalle_Venta dv ON v.id_venta = dv.id_venta
                    GROUP BY concepto
                    ORDER BY FIELD(concepto, 'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday')
                    """;
                tituloGrafico = "Volumen de Ventas por Dia";
                columnaConcepto = "Dia";
                columnaValor = "Total de Ingresos";
                break;
            case 5:
                sql = """
                    SELECT CASE
                             WHEN HOUR(hora_venta) BETWEEN 6 AND 11 THEN 'Mañana (06:00 - 11:59)'
                             WHEN HOUR(hora_venta) BETWEEN 12 AND 17 THEN 'Tarde (12:00 - 17:59)'
                             ELSE 'Noche (18:00 - 23:59)'
                           END AS concepto,
                           COUNT(*) AS valor
                    FROM Venta
                    GROUP BY concepto
                    """;
                tituloGrafico = "Transacciones segun Franja Horaria";
                columnaConcepto = "Franja Horaria";
                columnaValor = "Nro. de Transacciones";
                break;
            case 6:
                sql = """
                    SELECT CONCAT(pe.nombre, ' ', pe.apellido_paterno) AS concepto,
                           SUM(dv.cantidad_producto * dv.precio_aplicado) AS valor
                    FROM Venta v
                    JOIN Detalle_Venta dv ON v.id_venta = dv.id_venta
                    JOIN Empleado e ON v.id_empleado = e.id_empleado
                    JOIN Persona pe ON e.id_persona = pe.id_persona
                    GROUP BY concepto
                    """;
                tituloGrafico = "Ingresos por Empleado (Vendedor)";
                columnaConcepto = "Empleado";
                columnaValor = "Monto Total";
                break;
            case 7:
                sql = """
                    SELECT c.nombre_categoria AS concepto, COUNT(*) AS valor
                    FROM Inventario i
                    JOIN Producto p ON i.id_producto = p.id_producto
                    JOIN Categoria c ON p.id_categoria = c.id_categoria
                    WHERE i.stock_actual <= i.punto_reorden
                    GROUP BY c.nombre_categoria
                    """;
                tituloGrafico = "Productos con Alerta de Stock Bajo";
                columnaConcepto = "Categoria";
                columnaValor = "Productos a Reponer";
                break;
            case 8:
                sql = """
                    SELECT MONTHNAME(v.fecha_venta) AS concepto,
                           SUM(dv.cantidad_producto * dv.precio_aplicado) AS valor
                    FROM Venta v
                    JOIN Detalle_Venta dv ON v.id_venta = dv.id_venta
                    GROUP BY concepto, MONTH(v.fecha_venta)
                    ORDER BY MONTH(v.fecha_venta)
                    """;
                tituloGrafico = "Ingresos por Mes";
                columnaConcepto = "Mes";
                columnaValor = "Total de Ingresos";
                break;
            case 9:
                sql = """
                    SELECT c.nombre_categoria AS concepto,
                           SUM(i.stock_actual) AS valor
                    FROM Inventario i
                    JOIN Producto p ON i.id_producto = p.id_producto
                    JOIN Categoria c ON p.id_categoria = c.id_categoria
                    GROUP BY c.nombre_categoria
                    """;
                tituloGrafico = "Distribucion de Stock por Categoria";
                columnaConcepto = "Categoria";
                columnaValor = "Unidades en Stock";
                break;
        }

        dataset.clear();
        modeloTabla.setRowCount(0);
        modeloTabla.setColumnIdentifiers(new Object[]{columnaConcepto, columnaValor});
        grafico.setTitle(tituloGrafico);

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean hayResultados = false;
            while (rs.next()) {
                hayResultados = true;
                String concepto = rs.getString("concepto");
                double valor = rs.getDouble("valor");

                dataset.setValue(concepto, valor);
                modeloTabla.addRow(new Object[]{concepto, valor});
            }

            if (!hayResultados) {
                dataset.setValue("Sin registros", 1);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar reporte: " + e.getMessage(),
                    "Error de SQL", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
