package org.example;

import org.example.analysis.BMBandInfoCsvAnalysisStrategy;
import org.example.analysis.DataAnalysisStrategy;
import org.example.ui.BandsViewer;
import org.example.ui.DatasetSelectorDialog;

import javax.swing.*;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            String dataDir = "data";
            List<String> datasets = DatasetSelectorDialog.detectDatasets(dataDir);
            if (datasets.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No se han encontrado datasets CSV en la carpeta 'data'.", "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
            DatasetSelectorDialog dialog = new DatasetSelectorDialog(null, datasets);
            dialog.setVisible(true);
            String selected = dialog.getSelectedDataset();
            if (selected == null) {
                System.exit(0);
            }
            String datasetPath = dataDir + "/" + selected;
            DataAnalysisStrategy strategy = new BMBandInfoCsvAnalysisStrategy(datasetPath);
            BandsViewer viewer = new BandsViewer(strategy);
            viewer.setVisible(true);
        });
    }
}