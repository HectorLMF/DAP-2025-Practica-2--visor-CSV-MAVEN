package org.example.ui;

import org.example.columnmodel.ColumnInfo;
import org.example.visualization.DataVisualizationStrategy;
import org.example.visualization.BarChartStrategy;
import org.example.visualization.PieChartStrategy;
import org.example.util.Paginator;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChartWindow extends JFrame {
    public ChartWindow(Frame owner, DataVisualizationStrategy strategy, List<String[]> rows, String[] headers, java.util.List<ColumnInfo> columnInfos, int etiquetasCol, int datosXCol, int datosYCol) {
        super("Gráfica");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900,600);
        setLocationRelativeTo(owner);
        JPanel mainPanel = new JPanel(new BorderLayout());
        JComboBox<DataViewer.ComboColumnItem> etiquetasCombo = new JComboBox<>();
        JComboBox<DataViewer.ComboColumnItem> datosXCombo = new JComboBox<>();
        JComboBox<DataViewer.ComboColumnItem> datosYCombo = new JComboBox<>();
        for (int i = 0; i < columnInfos.size(); i++) {
            ColumnInfo tipo = columnInfos.get(i);
            String nombre = tipo.getName() + (tipo.getType() == org.example.columnmodel.ColumnType.CUANTITATIVA ? " (cuan)" : " (cual)");
            if (columnInfos.get(i).getType() == org.example.columnmodel.ColumnType.CUALITATIVA) {
                etiquetasCombo.addItem(new DataViewer.ComboColumnItem(nombre, i));
            }
            if (columnInfos.get(i).getType() == org.example.columnmodel.ColumnType.CUANTITATIVA) {
                datosXCombo.addItem(new DataViewer.ComboColumnItem(nombre, i));
                datosYCombo.addItem(new DataViewer.ComboColumnItem(nombre, i));
            }
        }

        boolean isBar = strategy instanceof BarChartStrategy;
        boolean isPie = strategy instanceof PieChartStrategy;

        if (etiquetasCombo.getItemCount() > 0) {
            int sel = findComboIndex(etiquetasCombo, etiquetasCol);
            if (sel >= 0 && sel < etiquetasCombo.getItemCount()) etiquetasCombo.setSelectedIndex(sel);
            else etiquetasCombo.setSelectedIndex(0);
        }
        if (datosXCombo.getItemCount() > 0) {
            int sel = findComboIndex(datosXCombo, datosXCol);
            if (sel >= 0 && sel < datosXCombo.getItemCount()) datosXCombo.setSelectedIndex(sel);
            else datosXCombo.setSelectedIndex(0);
        }
        if (datosYCombo.getItemCount() > 0) {
            int sel = findComboIndex(datosYCombo, datosYCol);
            if (sel >= 0 && sel < datosYCombo.getItemCount()) datosYCombo.setSelectedIndex(sel);
            else datosYCombo.setSelectedIndex(0);
        }

        JComboBox<Integer> entriesPerPageCombo = new JComboBox<>(new Integer[]{10,20,50,100,200});
        JLabel pageLabel = new JLabel();
        JButton prevChartPageButton = new JButton("<");
        JButton nextChartPageButton = new JButton(">");
        JComboBox<String> sortCombo = new JComboBox<>(new String[]{"Mayor a menor (valor)", "Menor a mayor (valor)"});
        JLabel ordenandoPorLabel = new JLabel();
        JPanel controlsPanel = new JPanel();

        if (isBar) {
            controlsPanel.add(new JLabel("Etiquetas (X):"));
            controlsPanel.add(etiquetasCombo);
            controlsPanel.add(new JLabel("Valores (Y):"));
            controlsPanel.add(datosXCombo);
            controlsPanel.add(new JLabel("Entradas por página:"));
            controlsPanel.add(entriesPerPageCombo);
            controlsPanel.add(prevChartPageButton);
            controlsPanel.add(pageLabel);
            controlsPanel.add(nextChartPageButton);
            controlsPanel.add(new JLabel("Ordenar:"));
            controlsPanel.add(sortCombo);
            controlsPanel.add(ordenandoPorLabel);
        } else {
            controlsPanel.add(new JLabel("Etiquetas:"));
            controlsPanel.add(etiquetasCombo);
            controlsPanel.add(new JLabel("Datos X:"));
            controlsPanel.add(datosXCombo);
            controlsPanel.add(new JLabel("Datos Y:"));
            controlsPanel.add(datosYCombo);
            controlsPanel.add(new JLabel("Entradas por página:"));
            controlsPanel.add(entriesPerPageCombo);
            controlsPanel.add(prevChartPageButton);
            controlsPanel.add(pageLabel);
            controlsPanel.add(nextChartPageButton);
            controlsPanel.add(new JLabel("Ordenar:"));
            controlsPanel.add(sortCombo);
            controlsPanel.add(ordenandoPorLabel);
        }

        mainPanel.add(controlsPanel, BorderLayout.SOUTH);
        add(mainPanel);

        final int[] chartPage = {0};
        final int[] chartEntriesPerPage = {100};
        entriesPerPageCombo.setSelectedItem(100);
        chartEntriesPerPage[0] = 100;
        chartPage[0] = 0;

        Runnable updateChart = () -> {
            java.util.List<String[]> filteredData = new java.util.ArrayList<>(rows.subList(1, rows.size()));
            int etiquetasColActual = etiquetasCombo.getSelectedItem() != null ? ((DataViewer.ComboColumnItem) etiquetasCombo.getSelectedItem()).index : -1;
            int datosXColActual = datosXCombo.getSelectedItem() != null ? ((DataViewer.ComboColumnItem) datosXCombo.getSelectedItem()).index : -1;
            int datosYColActual = datosYCombo.getSelectedItem() != null ? ((DataViewer.ComboColumnItem) datosYCombo.getSelectedItem()).index : -1;

            Paginator<String[]> paginator = new Paginator<>(filteredData, chartEntriesPerPage[0]);
            int totalPages = paginator.getTotalPages();
            java.util.List<String[]> pageData = paginator.getPage(chartPage[0]);

            pageLabel.setText("Página " + (Math.min(chartPage[0], Math.max(0, totalPages-1)) + 1) + " de " + totalPages);
            java.util.List<String[]> chartRows = new java.util.ArrayList<>();
            chartRows.add(headers);
            chartRows.addAll(pageData);

            JPanel chartPanelSwing = null;
            try {
                if (isBar || isPie) {
                    if (etiquetasColActual < 0 || datosXColActual < 0) {
                        JPanel placeholder = new JPanel(new BorderLayout());
                        placeholder.add(new JLabel("Selecciona columnas válidas: etiquetas cualitativas y valores cuantitativos."), BorderLayout.CENTER);
                        chartPanelSwing = placeholder;
                    } else {
                        chartPanelSwing = strategy.visualize(chartRows, headers, etiquetasColActual, datosXColActual);
                    }
                } else {
                    if (etiquetasColActual < 0 || datosXColActual < 0 || datosYColActual < 0) {
                        JPanel placeholder = new JPanel(new BorderLayout());
                        placeholder.add(new JLabel("Selecciona columnas válidas para la gráfica (etiquetas y dos variables)."), BorderLayout.CENTER);
                        chartPanelSwing = placeholder;
                    } else {
                        chartPanelSwing = strategy.visualize(chartRows, headers, etiquetasColActual, datosXColActual, datosYColActual);
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(ChartWindow.this, "Error generando la gráfica: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

            mainPanel.removeAll();
            if (chartPanelSwing != null) mainPanel.add(chartPanelSwing, BorderLayout.CENTER);
            mainPanel.add(controlsPanel, BorderLayout.SOUTH);
            mainPanel.revalidate();
            mainPanel.repaint();
        };

        entriesPerPageCombo.addActionListener(e -> {
            Integer sel = (Integer) entriesPerPageCombo.getSelectedItem();
            chartEntriesPerPage[0] = sel != null ? sel : chartEntriesPerPage[0];
            chartPage[0] = 0;
            updateChart.run();
        });
        prevChartPageButton.addActionListener(e -> {
            if (chartPage[0] > 0) { chartPage[0]--; updateChart.run(); }
        });
        nextChartPageButton.addActionListener(e -> {
            java.util.List<String[]> filteredData = new java.util.ArrayList<>(rows.subList(1, rows.size()));
            Paginator<String[]> paginator = new Paginator<>(filteredData, chartEntriesPerPage[0]);
            int totalPages = paginator.getTotalPages();
            if (chartPage[0] < totalPages-1) { chartPage[0]++; updateChart.run(); }
        });

        etiquetasCombo.addActionListener(e -> updateChart.run());
        datosXCombo.addActionListener(e -> updateChart.run());
        datosYCombo.addActionListener(e -> updateChart.run());

        updateChart.run();
        setVisible(true);
    }

    private int findComboIndex(JComboBox<DataViewer.ComboColumnItem> combo, int colIndex) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).index == colIndex) return i;
        }
        return 0;
    }
}
