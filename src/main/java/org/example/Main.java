package org.example;

import org.example.analysis.CsvAnalysisStrategy;
import org.example.analysis.XmlAnalysisStrategy;
import org.example.context.DataContext;
import org.example.ui.DataViewer;
import org.example.ui.DatasetSelectorDialog;

import javax.swing.*;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            String dataDir = "data";
            List<String> datasets = DatasetSelectorDialog.detectDatasets(dataDir);
            if (datasets.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No se han encontrado datasets en la carpeta 'data'.", "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
            DatasetSelectorDialog dialog = new DatasetSelectorDialog(null, datasets);
            dialog.setVisible(true);
            String selected = dialog.getSelectedDataset();
            if (selected == null) {
                System.exit(0);
            }
            String datasetPath = dataDir + "/" + selected;
            DataContext context = new DataContext();
            try {
                if (selected.toLowerCase().endsWith(".xml")) {
                    context.setAnalysisStrategy(new XmlAnalysisStrategy());
                } else {
                    context.setAnalysisStrategy(new CsvAnalysisStrategy());
                }
                context.analyze(datasetPath);
                // Análisis de columnas usando el patrón Strategy
                java.util.List<String[]> datos = context.getData();
                new org.example.analysis.ColumnAnalyzer().analyzeColumns(datos);
                DataViewer viewer = new DataViewer(context);
                viewer.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error al analizar el archivo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}