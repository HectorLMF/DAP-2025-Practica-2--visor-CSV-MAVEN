package org.example.visualization;
import javax.swing.JPanel;
import java.util.List;

public interface DataVisualizationStrategy {
    JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol);
    JPanel visualize(List<String[]> data, String[] headers, int etiquetasCol, int datosCol, int datosYCol);
    List<String> getProcessedData(List<String[]> data, int etiquetasCol, int datosCol, int datosYCol);
}
