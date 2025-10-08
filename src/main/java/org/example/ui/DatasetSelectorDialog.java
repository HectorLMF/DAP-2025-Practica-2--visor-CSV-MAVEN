package org.example.ui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.SwingWorker;
import javax.swing.DefaultComboBoxModel;
import javax.swing.SwingUtilities;
import java.util.List;
import java.util.ArrayList;

public class DatasetSelectorDialog extends JDialog {
    private final JComboBox<String> datasetCombo;
    private String selectedDataset;
    private boolean accepted = false;

    public DatasetSelectorDialog(Frame parent, List<String> datasets) {
        super(parent, "Selecciona dataset", true);
        setLayout(new BorderLayout());
        datasetCombo = new JComboBox<>(datasets.toArray(new String[0]));
        // Panel central con disposición vertical para el selector y el bloque de "URL / Nombre / Guardar"
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        // Fila del selector existente
        JPanel selectRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectRow.add(new JLabel("Dataset:"));
        selectRow.add(datasetCombo);
        centerPanel.add(selectRow);

        // Nuevo bloque: URL, Nombre del fichero y botón "Guardar como CSV" (sin funcionalidad)
        JPanel urlRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        urlRow.add(new JLabel("URL:"));
        JTextField urlField = new JTextField(25);
        urlRow.add(urlField);
        urlRow.add(new JLabel("Nombre del fichero:"));
        JTextField nameField = new JTextField(15);
        urlRow.add(nameField);
        JButton guardarBtn = new JButton("Guardar como CSV");
        // Acción: descargar la URL y guardar como CSV en la carpeta `data` en background
        guardarBtn.addActionListener(evt -> {
            String urlText = urlField.getText() != null ? urlField.getText().trim() : "";
            String nameText = nameField.getText() != null ? nameField.getText().trim() : "";
            if (urlText.isEmpty()) {
                JOptionPane.showMessageDialog(DatasetSelectorDialog.this, "Introduce una URL.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            URL url;
            try {
                url = new URL(urlText);
            } catch (MalformedURLException ex) {
                JOptionPane.showMessageDialog(DatasetSelectorDialog.this, "URL inválida.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String fileName = nameText;
            if (fileName.isEmpty()) {
                String path = url.getPath();
                int lastSlash = path.lastIndexOf('/');
                fileName = lastSlash >= 0 ? path.substring(lastSlash + 1) : path;
                if (fileName.isEmpty()) fileName = "download.csv";
            }
            if (!fileName.toLowerCase().endsWith(".csv")) fileName += ".csv";

            File dataDir = new File("data");
            if (!dataDir.exists()) {
                boolean ok = dataDir.mkdirs();
                if (!ok) {
                    JOptionPane.showMessageDialog(DatasetSelectorDialog.this, "No se pudo crear la carpeta 'data'.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            File outFile = new File(dataDir, fileName);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try (InputStream in = url.openStream()) {
                        Files.copy(in, outFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get(); // rethrow exceptions
                        java.util.List<String> updated = detectDatasets("data");
                        SwingUtilities.invokeLater(() -> datasetCombo.setModel(new DefaultComboBoxModel<>(updated.toArray(new String[0]))));
                        JOptionPane.showMessageDialog(DatasetSelectorDialog.this, "Fichero guardado en data/" + outFile.getName(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        JOptionPane.showMessageDialog(DatasetSelectorDialog.this, "Descarga interrumpida.", "Error", JOptionPane.ERROR_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(DatasetSelectorDialog.this, "Error guardando el fichero: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        });
        urlRow.add(guardarBtn);
        centerPanel.add(urlRow);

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
