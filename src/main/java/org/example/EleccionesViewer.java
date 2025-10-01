package org.example.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import org.example.analysis.EleccionesOdsAnalysisStrategy;

public class EleccionesViewer extends JFrame {
    private JTable table;
    private JComboBox<String> categoryCombo;
    private List<String[]> rawData;

    public EleccionesViewer(String url) {
        setTitle("Visualizador de Elecciones Generales 2023");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        try {
            EleccionesOdsAnalysisStrategy strategy = new EleccionesOdsAnalysisStrategy();
            rawData = (List<String[]>) strategy.analyze(url);
            if (rawData.isEmpty()) throw new Exception("No hay datos");
            String[] headers = rawData.get(0);
            DefaultTableModel model = new DefaultTableModel(headers, 0);
            for (int i = 1; i < rawData.size(); i++) {
                model.addRow(rawData.get(i));
            }
            table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            add(scrollPane, BorderLayout.CENTER);

            categoryCombo = new JComboBox<>(headers);
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topPanel.add(new JLabel("Selecciona categoría:"));
            topPanel.add(categoryCombo);
            add(topPanel, BorderLayout.NORTH);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando datos: " + e.getMessage());
        }
    }

    public String getSelectedCategory() {
        return (String) categoryCombo.getSelectedItem();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String url = "https://dadesobertes.gva.es/dataset/2c0614bf-b543-4be5-81be-28d8eff162b3/resource/4829cca8-2ae3-4605-88f0-1722c37e8287/download/resultados-elecciones-generales_2023.ods";
            new EleccionesViewer(url).setVisible(true);
        });
    }
}
