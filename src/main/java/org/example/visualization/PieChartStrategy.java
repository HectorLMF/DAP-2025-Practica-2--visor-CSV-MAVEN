package org.example.visualization;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import javax.swing.JPanel;
import java.util.ArrayList;
import java.util.List;
import java.awt.BorderLayout;
import javax.swing.JLabel;

public class PieChartStrategy implements DataVisualizationStrategy {
    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol) {
        System.out.println("[DEBUG] PieChartStrategy.visualize called");
        System.out.println("[DEBUG] headers: " + java.util.Arrays.toString(headers));
        System.out.println("[DEBUG] etiquetasCol: " + etiquetasCol + ", datosCol: " + datosCol);
        System.out.println("[DEBUG] data rows: " + (data == null ? 0 : data.size()));
        DefaultPieDataset dataset = new DefaultPieDataset();

        if (data == null || data.size() <= 1) {
            JPanel placeholder = new JPanel(new BorderLayout());
            placeholder.add(new JLabel("No hay datos para mostrar en la gráfica de tarta."), BorderLayout.CENTER);
            return placeholder;
        }

        boolean isBoolean = true;
        boolean isNumeric = true;
        boolean isList = true;
        int trueCount = 0, falseCount = 0;
        for (int i = 1; i < data.size(); i++) {
            String[] row = data.get(i);
            if (row == null) continue;
            if (etiquetasCol < 0 || etiquetasCol >= row.length || datosCol < 0 || datosCol >= row.length) continue;
            String etiqueta = row[etiquetasCol];
            String datoStr = row[datosCol];
            if (etiqueta == null || datoStr == null) continue;
            // Etiquetas solo cualitativas
            if (isNumeric(etiqueta) || isBoolean(etiqueta)) continue;
            // Detectar tipo de dato
            if (isBoolean && (datoStr.equalsIgnoreCase("true") || datoStr.equalsIgnoreCase("false"))) {
                if (datoStr.equalsIgnoreCase("true")) trueCount++;
                else falseCount++;
                continue;
            } else {
                isBoolean = false;
            }
            if (isNumeric && isNumeric(datoStr)) {
                double dato = Double.parseDouble(datoStr.replace(",", "."));
                dataset.setValue(etiqueta, dato);
                System.out.println("[DEBUG] PieChart add numeric: " + etiqueta + " -> " + dato);
                continue;
            } else {
                isNumeric = false;
            }
            if (isList && datoStr.startsWith("[") && datoStr.endsWith("]")) {
                int count = datoStr.substring(1, datoStr.length()-1).split(",").length;
                dataset.setValue(etiqueta, count);
                System.out.println("[DEBUG] PieChart add list-count: " + etiqueta + " -> " + count);
            } else {
                isList = false;
            }
        }
        if (isBoolean && (trueCount > 0 || falseCount > 0)) {
            dataset.setValue("True", trueCount);
            dataset.setValue("False", falseCount);
            System.out.println("[DEBUG] PieChart add booleans: True -> " + trueCount + ", False -> " + falseCount);
        }

        // Si el dataset quedó vacío, devolver placeholder
        if (dataset.getItemCount() == 0) {
            JPanel placeholder = new JPanel(new BorderLayout());
            placeholder.add(new JLabel("No hay valores válidos para construir la gráfica de tarta."), BorderLayout.CENTER);
            return placeholder;
        }

        // Imprimir contenido final del dataset
        System.out.println("[DEBUG] PieChart dataset contents:");
        for (Object keyObj : dataset.getKeys()) {
            Comparable key = (Comparable) keyObj;
            Number val = dataset.getValue(key);
            System.out.println("  " + key + " -> " + val);
        }

        JFreeChart chart = ChartFactory.createPieChart(
            "Gráfica de tarta",
            dataset,
            true,
            true,
            false
        );
        return new ChartPanel(chart);
    }
    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol, int datosYCol) {
        // Ignora datosYCol, delega al método de 4 argumentos
        return visualize(data, headers, etiquetasCol, datosCol);
    }
    // Implementar el método getProcessedData para devolver los datos en formato "etiqueta - x - y"
    @Override
    public List<String> getProcessedData(List<String[]> data, int etiquetasCol, int datosCol, int datosYCol) {
        List<String> processedData = new ArrayList<>();
        for (int i = 1; i < data.size(); i++) {
            String etiqueta = data.get(i)[etiquetasCol];
            String datoStr = data.get(i)[datosCol];
            String valorY = (datosYCol >= 0 && datosYCol < data.get(i).length) ? data.get(i)[datosYCol] : "N/A";
            processedData.add(etiqueta + " - " + datoStr + " - " + valorY);
        }
        return processedData;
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
}
