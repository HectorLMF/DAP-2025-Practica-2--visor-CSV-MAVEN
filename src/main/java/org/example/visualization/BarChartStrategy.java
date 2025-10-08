package org.example.visualization;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import javax.swing.JLabel;
import java.util.ArrayList;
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
        if (data == null || data.size() <= 1) return results; // no hay filas con datos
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
                results.add(new OneVarResult(etiqueta, count));
            }
        }
        // Si todos los valores eran booleanos, añadir las dos barras True/False
        if (isBoolean && (trueCount > 0 || falseCount > 0)) {
            results.add(new OneVarResult("True", trueCount));
            results.add(new OneVarResult("False", falseCount));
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
        System.out.println("[DEBUG] BarChartStrategy.visualize called");
        System.out.println("[DEBUG] headers: " + java.util.Arrays.toString(headers));
        System.out.println("[DEBUG] etiquetasCol: " + etiquetasCol + ", datosCol: " + datosCol);
        System.out.println("[DEBUG] data rows: " + (data == null ? 0 : data.size()));
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (data == null || data.size() <= 1) {
            JPanel placeholder = new JPanel(new BorderLayout());
            placeholder.add(new JLabel("No hay datos para mostrar en la gráfica de barras."), BorderLayout.CENTER);
            return placeholder;
        }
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
        System.out.println("[DEBUG] BarChartStrategy.visualize (5-args) called - delegating to 4-arg version");
        System.out.println("[DEBUG] headers: " + java.util.Arrays.toString(headers));
        System.out.println("[DEBUG] etiquetasCol: " + etiquetasCol + ", datosCol: " + datosCol + ", datosYCol: " + datosYCol);
        System.out.println("[DEBUG] data rows: " + (data == null ? 0 : data.size()));
        // Ignora datosYCol, delega al método de 4 argumentos
        return visualize(data, headers, etiquetasCol, datosCol);
    }
    // Implementar el método getProcessedData para devolver los datos en formato "etiqueta - x - y"
    @Override
    public List<String> getProcessedData(List<String[]> data, int etiquetasCol, int datosCol, int datosYCol) {
        List<String> processedData = new ArrayList<>();
        for (OneVarResult r : processOneVariableData(data, etiquetasCol, datosCol)) {
            String valorY = (datosYCol >= 0 && datosYCol < data.get(0).length) ? data.get(0)[datosYCol] : "N/A";
            processedData.add(r.etiqueta + " - " + r.valor + " - " + valorY);
        }
        return processedData;
    }
}
