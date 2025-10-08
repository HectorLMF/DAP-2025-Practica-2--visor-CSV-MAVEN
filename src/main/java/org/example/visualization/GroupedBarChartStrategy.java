package org.example.visualization;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import javax.swing.JPanel;
import java.util.List;

public class GroupedBarChartStrategy implements DataVisualizationStrategy {
    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 1; i < data.size(); i++) {
            String categoria = data.get(i)[etiquetasCol];
            String grupo = data.get(i)[datosCol];
            try {
                double valor = Double.parseDouble(grupo.replace(",", "."));
                dataset.addValue(valor, headers[datosCol], categoria);
            } catch (Exception ignored) {}
        }
        JFreeChart chart = ChartFactory.createBarChart(
            "Gráfico de barras agrupadas",
            headers[etiquetasCol],
            headers[datosCol],
            dataset
        );
        return new ChartPanel(chart);
    }

    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol, int datosYCol) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 1; i < data.size(); i++) {
            String categoria = data.get(i)[etiquetasCol];
            String grupo = data.get(i)[datosCol];
            String valorStr = (datosYCol < data.get(i).length) ? data.get(i)[datosYCol] : "";
            try {
                double valor = Double.parseDouble(valorStr.replace(",", "."));
                dataset.addValue(valor, headers[datosYCol], categoria);
            } catch (Exception ignored) {}
        }
        JFreeChart chart = ChartFactory.createBarChart(
            "Gráfico de barras agrupadas",
            headers[etiquetasCol],
            headers[datosYCol],
            dataset
        );
        return new ChartPanel(chart);
    }
}
