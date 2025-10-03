package org.example.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;
import java.util.ArrayList;

public class DatasetSelectorDialog extends JDialog {
    private JComboBox<String> datasetCombo;
    private String selectedDataset;
    private boolean accepted = false;

    public DatasetSelectorDialog(Frame parent, List<String> datasets) {
        super(parent, "Selecciona dataset", true);
        setLayout(new BorderLayout());
        datasetCombo = new JComboBox<>(datasets.toArray(new String[0]));
        JPanel centerPanel = new JPanel();
        centerPanel.add(new JLabel("Dataset:"));
        centerPanel.add(datasetCombo);
        add(centerPanel, BorderLayout.CENTER);
        JButton acceptButton = new JButton("Aceptar");
        JButton closeButton = new JButton("Cerrar");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(acceptButton);
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
        acceptButton.addActionListener(e -> {
            selectedDataset = (String) datasetCombo.getSelectedItem();
            accepted = true;
            setVisible(false);
        });
        closeButton.addActionListener(e -> {
            accepted = false;
            setVisible(false);
        });
        pack();
        setLocationRelativeTo(parent);
    }

    public String getSelectedDataset() {
        return accepted ? selectedDataset : null;
    }

    public static List<String> detectDatasets(String dataDir) {
        List<String> datasets = new ArrayList<>();
        File dir = new File(dataDir);
        File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".csv"));
        if (files != null) {
            for (File f : files) datasets.add(f.getName());
        }
        return datasets;
    }
}

