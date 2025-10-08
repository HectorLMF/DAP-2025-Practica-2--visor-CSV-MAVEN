package org.example.visualization;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import javax.swing.JPanel;
import java.util.List;

public class PieChartStrategy implements DataVisualizationStrategy {
    @Override
    public JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol) {
        DefaultPieDataset dataset = new DefaultPieDataset();


        boolean isBoolean = true;
        boolean isNumeric = true;
        boolean isList = true;
        int trueCount = 0, falseCount = 0;
        for (int i = 1; i < data.size(); i++) {
            String etiqueta = data.get(i)[etiquetasCol];
            String datoStr = data.get(i)[datosCol];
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
                continue;
            } else {
                isNumeric = false;
            }
            if (isList && datoStr.startsWith("[") && datoStr.endsWith("]")) {
                int count = datoStr.substring(1, datoStr.length()-1).split(",").length;
                dataset.setValue(etiqueta, count);
                continue;
            } else {
                isList = false;
            }
        }
        if (isBoolean && (trueCount > 0 || falseCount > 0)) {
            dataset.setValue("True", trueCount);
            dataset.setValue("False", falseCount);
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
