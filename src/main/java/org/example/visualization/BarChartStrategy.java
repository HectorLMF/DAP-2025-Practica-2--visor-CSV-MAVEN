package org.example.visualization;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import javax.swing.JPanel;
import java.util.List;

public class BarChartStrategy implements DataVisualizationStrategy {
    private static class OneVarResult {
        String etiqueta;
        double valor;
        OneVarResult(String etiqueta, double valor) {
            this.etiqueta = etiqueta;
            this.valor = valor;
        }
    }
    private List<OneVarResult> processOneVariableData(List<String[]> data, int etiquetasCol, int datosCol) {
        java.util.List<OneVarResult> results = new java.util.ArrayList<>();
        int trueCount = 0, falseCount = 0;
        boolean isBoolean = true;
        for (int i = 1; i < data.size(); i++) {
            String etiqueta = data.get(i)[etiquetasCol];
            String datoStr = data.get(i)[datosCol];
            // Etiquetas solo cualitativas
            if (isNumeric(etiqueta) || isBoolean(etiqueta)) continue;
            // Booleanos
            if (isBoolean && (datoStr.equalsIgnoreCase("true") || datoStr.equalsIgnoreCase("false"))) {
                if (datoStr.equalsIgnoreCase("true")) trueCount++;
                else falseCount++;
                continue;
            } else {
                isBoolean = false;
            }
            // Numéricos
            if (isNumeric(datoStr)) {
                double dato = Double.parseDouble(datoStr.replace(",", "."));
                results.add(new OneVarResult(etiqueta, dato));
                continue;
            }
            // Listas
            if (datoStr.startsWith("[") && datoStr.endsWith("]")) {
                int count = datoStr.substring(1, datoStr.length()-1).split(",").length;
                results.add(new OneVarResult(etiqueta, (double) count));
                continue;
            }
        }
        System.out.println("[DEBUG] Datos usados en la gráfica de barras (BarChartStrategy):");
        for (OneVarResult r : results) {
            System.out.println(r.etiqueta + " -> " + r.valor);
        }
        return results;
    }
    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str.replace(",", "."));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    private boolean isBoolean(String str) {
        return str.equalsIgnoreCase("true") || str.equalsIgnoreCase("false");
    }
    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (OneVarResult r : processOneVariableData(data, etiquetasCol, datosCol)) {
            dataset.addValue(r.valor, "Datos", r.etiqueta);
        }
        JFreeChart chart = ChartFactory.createBarChart(
            "Gráfica de barras",
            headers[etiquetasCol],
            headers[datosCol],
            dataset
        );
        return new ChartPanel(chart);
    }
    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol, int datosYCol) {
        // Ignora datosYCol, delega al método de 4 argumentos
        return visualize(data, headers, etiquetasCol, datosCol);
    }
}
