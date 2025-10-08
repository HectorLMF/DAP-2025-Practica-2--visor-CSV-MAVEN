package org.example.visualization;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import javax.swing.JPanel;
import java.util.ArrayList;
import java.util.List;

public class GroupedBarChartStrategy implements DataVisualizationStrategy {
    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol) {
        System.out.println("[DEBUG] GroupedBarChartStrategy.visualize called");
        System.out.println("[DEBUG] headers: " + java.util.Arrays.toString(headers));
        System.out.println("[DEBUG] etiquetasCol: " + etiquetasCol + ", datosCol: " + datosCol);
        System.out.println("[DEBUG] data rows: " + (data == null ? 0 : data.size()));
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 1; i < data.size(); i++) {
            String categoria = data.get(i)[etiquetasCol];
            String grupo = data.get(i)[datosCol];
            try {
                double valor = Double.parseDouble(grupo.replace(",", "."));
                dataset.addValue(valor, headers[datosCol], categoria);
                System.out.println("[DEBUG] GroupedBar add: serie='" + headers[datosCol] + "' categoria='" + categoria + "' valor='" + valor + "'");
            } catch (Exception ignored) {}
        }
        // Imprimir contenido final del dataset
        System.out.println("[DEBUG] GroupedBar dataset contents:");
        for (Object keyObj : dataset.getRowKeys()) {
            Comparable rowKey = (Comparable) keyObj;
            for (Object colObj : dataset.getColumnKeys()) {
                Comparable colKey = (Comparable) colObj;
                Number val = dataset.getValue(rowKey, colKey);
                if (val != null) System.out.println("  serie='" + rowKey + "' categoria='" + colKey + "' -> " + val);
            }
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
        System.out.println("[DEBUG] GroupedBarChartStrategy.visualize (5-args) called");
        System.out.println("[DEBUG] headers: " + java.util.Arrays.toString(headers));
        System.out.println("[DEBUG] etiquetasCol: " + etiquetasCol + ", datosCol: " + datosCol + ", datosYCol: " + datosYCol);
        System.out.println("[DEBUG] data rows: " + (data == null ? 0 : data.size()));
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 1; i < data.size(); i++) {
            String categoria = data.get(i)[etiquetasCol];
            String grupo = data.get(i)[datosCol];
            String valorStr = (datosYCol < data.get(i).length) ? data.get(i)[datosYCol] : "";
            try {
                double valor = Double.parseDouble(valorStr.replace(",", "."));
                dataset.addValue(valor, headers[datosYCol], categoria);
                System.out.println("[DEBUG] GroupedBar add (Y): serie='" + headers[datosYCol] + "' categoria='" + categoria + "' valor='" + valor + "'");
            } catch (Exception ignored) {}
        }
        // Imprimir contenido final del dataset
        System.out.println("[DEBUG] GroupedBar dataset contents (5-args):");
        for (Object keyObj : dataset.getRowKeys()) {
            Comparable rowKey = (Comparable) keyObj;
            for (Object colObj : dataset.getColumnKeys()) {
                Comparable colKey = (Comparable) colObj;
                Number val = dataset.getValue(rowKey, colKey);
                if (val != null) System.out.println("  serie='" + rowKey + "' categoria='" + colKey + "' -> " + val);
            }
        }
        JFreeChart chart = ChartFactory.createBarChart(
            "Gráfico de barras agrupadas",
            headers[etiquetasCol],
            headers[datosYCol],
            dataset
        );
        return new ChartPanel(chart);
    }

    // Implementar el método getProcessedData para devolver los datos en formato "etiqueta - x - y"
    @Override
    public List<String> getProcessedData(List<String[]> data, int etiquetasCol, int datosCol, int datosYCol) {
        List<String> processedData = new ArrayList<>();
        for (int i = 1; i < data.size(); i++) {
            String categoria = data.get(i)[etiquetasCol];
            String grupo = data.get(i)[datosCol];
            String valorStr = (datosYCol < data.get(i).length) ? data.get(i)[datosYCol] : "N/A";
            processedData.add(categoria + " - " + grupo + " - " + valorStr);
        }
        return processedData;
    }
}
