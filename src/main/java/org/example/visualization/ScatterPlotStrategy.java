package org.example.visualization;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import javax.swing.JPanel;
import java.util.List;

public class ScatterPlotStrategy implements DataVisualizationStrategy {
    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol) {
        // Por compatibilidad, datosCol será X y Y consecutivos
        XYSeries series = new XYSeries("Datos");
        XYSeriesCollection dataset = new XYSeriesCollection();
        for (int i = 1; i < data.size(); i++) {
            String etiqueta = data.get(i)[etiquetasCol];
            String xStr = data.get(i)[datosCol];
            String yStr = (datosCol + 1 < data.get(i).length) ? data.get(i)[datosCol + 1] : "";
            try {
                double x = Double.parseDouble(xStr.replace(",", "."));
                double y = Double.parseDouble(yStr.replace(",", "."));
                series.add(x, y);
            } catch (Exception ignored) {}
        }
        dataset.addSeries(series);
        JFreeChart chart = ChartFactory.createScatterPlot(
            "Gráfico de dispersión",
            headers[datosCol],
            (datosCol + 1 < headers.length) ? headers[datosCol + 1] : "Y",
            dataset
        );
        // Mostrar etiquetas como tooltip
        chart.getXYPlot().getRenderer().setDefaultToolTipGenerator((xyDataset, seriesIdx, itemIdx) -> {
            int row = itemIdx + 1;
            if (row < data.size()) {
                return data.get(row)[etiquetasCol];
            }
            return "";
        });
        return new ChartPanel(chart);
    }

    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol, int datosYCol) {
        // Ignora datosYCol, llama al método de 4 argumentos
        return visualize(data, headers, etiquetasCol, datosCol);
    }
}
