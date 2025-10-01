package org.example;

import org.example.analysis.BMBandInfoCsvAnalysisStrategy;
import org.example.analysis.DataAnalysisStrategy;
import org.example.ui.BandsViewer;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        DataAnalysisStrategy strategy = new BMBandInfoCsvAnalysisStrategy();
        javax.swing.SwingUtilities.invokeLater(() -> {
            BandsViewer viewer = new BandsViewer(strategy);
            viewer.setVisible(true);
        });
    }
}