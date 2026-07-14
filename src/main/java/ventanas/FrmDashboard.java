package ventanas;
import javax.swing.*;
import java.awt.*;
import DAO.ProductoDAO;
import conexion.Conexion;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;

public class FrmDashboard extends JPanel {

    private final JPanel panelGraficos;
    private final PanelEstadisticoDashboard panelReportes;

    public FrmDashboard() {
        setLayout(new BorderLayout());

        JTabbedPane pestanas = new JTabbedPane();

        JPanel panelGeneral = new JPanel(new BorderLayout(10, 10));
        panelGeneral.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Dashboard Estadistico", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        panelGeneral.add(titulo, BorderLayout.NORTH);

        panelGraficos = new JPanel(new GridLayout(1, 2, 15, 15));

        panelGeneral.add(panelGraficos, BorderLayout.CENTER);

        cargarGraficoCategorias(panelGraficos);
        cargarGraficoProveedores(panelGraficos);

        panelReportes = new PanelEstadisticoDashboard();

        pestanas.addTab("General", panelGeneral);
        pestanas.addTab("Reportes", panelReportes);

        add(pestanas, BorderLayout.CENTER);
    }

    public void refrescarDatos() {
        panelGraficos.removeAll();
        cargarGraficoCategorias(panelGraficos);
        cargarGraficoProveedores(panelGraficos);
        panelGraficos.revalidate();
        panelGraficos.repaint();

        panelReportes.refrescarDatos();
    }
    private void cargarGraficoCategorias(JPanel panelGraficos) {
        try {
            DefaultPieDataset<String> dataset = new DefaultPieDataset<>();

            ProductoDAO dao = new ProductoDAO();
            ResultSet rs = dao.obtenerProductosPorCategoria();

            while (rs.next()) {
                dataset.setValue(rs.getString("nombre_categoria"), rs.getInt("cantidad"));
            }

            JFreeChart grafico = ChartFactory.createPieChart("Productos por Categoria",
                    dataset, true, true, false);

            ChartPanel panelGrafico = new ChartPanel(grafico);
            panelGraficos.add(panelGrafico);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarGraficoProveedores(JPanel panel) {

        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();

        try (Connection con = Conexion.conectar()) {

            String sql = """
                SELECT pr.nombre_proveedor,
                       COUNT(pp.id_producto) AS cantidad
                FROM Proveedor pr
                INNER JOIN Producto_Proveedor pp
                    ON pr.id_proveedor = pp.id_proveedor
                GROUP BY pr.nombre_proveedor
               """;

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                dataset.setValue(rs.getString("nombre_proveedor"), rs.getInt("cantidad")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        JFreeChart grafico = ChartFactory.createPieChart(
                "Productos por Proveedor", dataset, true, true, false
        );

        PiePlot<?> plot = (PiePlot<?>) grafico.getPlot();
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator(
                "{0}: {1} ({2})"
        ));

        ChartPanel chartPanel = new ChartPanel(grafico);
        panel.add(chartPanel);
    }
}