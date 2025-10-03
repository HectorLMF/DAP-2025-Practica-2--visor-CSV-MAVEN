package org.example.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.plot.PlotOrientation;
import org.example.analysis.DataAnalysisStrategy;

public class BandsViewer extends JFrame {
    private JTable table;
    private JComboBox<String> categoryCombo;
    private List<String[]> rawData;
    private double zoomFactor = 1.0;
    private JFrame chartFrame;
    private ChartPanel chartPanel;
    private int currentPage = 1;
    private int pageSize = 20;
    private JLabel pageLabel;
    private JComboBox<Integer> pageSizeCombo;
    private JButton prevPageButton;
    private JButton nextPageButton;
    private static final int MAX_BARS_PER_PAGE = 50;
    private String filterField = null;
    private String filterValue = null;
    private JComboBox<String> filterFieldCombo;
    private JComboBox<String> filterValueCombo;
    private JButton applyFilterButton;
    private JButton cancelFilterButton;
    private List<String[]> filteredData;
    private JComboBox<String> modeCombo;
    private JComboBox<String> fieldCombo1;
    private JComboBox<String> fieldCombo2;
    private JComboBox<Integer> entriesCombo;
    private JButton generateChartButton;
    private JPanel dynamicPanel;
    private String[] headers;

    public BandsViewer(DataAnalysisStrategy strategy) {
        setTitle("Visualizador de Bandas Black Metal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        try {
            rawData = (List<String[]>) strategy.analyze("");
            if (rawData.isEmpty()) throw new Exception("No hay datos");
            String[] headers = rawData.get(0);
            DefaultTableModel model = new DefaultTableModel(headers, 0);
            table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            add(scrollPane, BorderLayout.CENTER);

            // Panel superior para controles
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

            // Controles de zoom
            JButton zoomInButton = new JButton("Aumentar escala");
            JButton zoomOutButton = new JButton("Reducir escala");
            zoomInButton.addActionListener(e -> changeScale(1.2));
            zoomOutButton.addActionListener(e -> changeScale(0.8));
            topPanel.add(zoomInButton);
            topPanel.add(zoomOutButton);

            // Selector de tamaño de página
            pageSizeCombo = new JComboBox<>(new Integer[]{10, 20, 50, 100});
            pageSizeCombo.setSelectedItem(pageSize);
            pageSizeCombo.addActionListener(e -> {
                pageSize = (Integer) pageSizeCombo.getSelectedItem();
                currentPage = 1;
                updateTable();
            });
            topPanel.add(new JLabel("Elementos por página:"));
            topPanel.add(pageSizeCombo);

            // Selector de modo (1 variable / 2 variables)
            modeCombo = new JComboBox<>(new String[]{"1 variable", "2 variables"});
            topPanel.add(new JLabel("Modo:"));
            topPanel.add(modeCombo);

            // Panel dinámico para controles según modo
            dynamicPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topPanel.add(dynamicPanel);

            // Inicializar combos de campos y entradas
            this.headers = rawData.get(0);
            fieldCombo1 = new JComboBox<>(headers);
            fieldCombo2 = new JComboBox<>(headers);
            // Listeners para actualizar el panel dinámico al cambiar campos
            fieldCombo1.addActionListener(e -> updateDynamicPanel());
            fieldCombo2.addActionListener(e -> updateDynamicPanel());
            entriesCombo = new JComboBox<>(new Integer[]{10, 20, 50, 100});
            entriesCombo.setSelectedItem(pageSize);
            generateChartButton = new JButton("Generar gráfica");

            // Listener para cambiar controles según modo
            modeCombo.addActionListener(e -> updateDynamicPanel());
            updateDynamicPanel();

            // Listener para nº de entradas
            entriesCombo.addActionListener(e -> {
                pageSize = (Integer) entriesCombo.getSelectedItem();
                currentPage = 1;
                updateTable();
            });

            // Listener para generar gráfica
            generateChartButton.addActionListener(e -> {
                if (modeCombo.getSelectedIndex() == 0) {
                    showBarChartCustom((String) fieldCombo1.getSelectedItem());
                } else {
                    String chartType = (String) chartTypeCombo.getSelectedItem();
                    String xField = (String) fieldCombo1.getSelectedItem();
                    String yField = (String) fieldCombo2.getSelectedItem();
                    switch (chartType) {
                        case "Barras agrupadas":
                            showGroupedBarChart(xField, yField);
                            break;
                        case "Dispersión":
                            showScatterChart(xField, yField);
                            break;
                        // Otros tipos: implementar si lo necesitas
                        default:
                            JOptionPane.showMessageDialog(this, "Tipo de gráfica no implementado.");
                    }
                }
            });

            add(topPanel, BorderLayout.NORTH);

            // Panel de filtros en la parte inferior izquierda
            JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JComboBox<String> filterFieldCombo = new JComboBox<>(headers);
            JComboBox<String> filterValueCombo = new JComboBox<>();
            JButton applyFilterButton = new JButton("Aplicar filtro");
            JButton clearFilterButton = new JButton("Quitar filtro");
            filterPanel.add(new JLabel("Filtrar por:"));
            filterPanel.add(filterFieldCombo);
            filterPanel.add(new JLabel("Valor:"));
            filterPanel.add(filterValueCombo);
            filterPanel.add(applyFilterButton);
            filterPanel.add(clearFilterButton);

            // Panel de paginación en la parte inferior derecha
            pageLabel = new JLabel();
            prevPageButton = new JButton("Anterior");
            nextPageButton = new JButton("Siguiente");
            prevPageButton.addActionListener(e -> {
                if (currentPage > 1) {
                    currentPage--;
                    updateTable();
                }
            });
            nextPageButton.addActionListener(e -> {
                int totalPages = (int) Math.ceil((getCurrentData().size() - 1) / (double) pageSize);
                if (currentPage < totalPages) {
                    currentPage++;
                    updateTable();
                }
            });
            JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            pagePanel.add(prevPageButton);
            pagePanel.add(pageLabel);
            pagePanel.add(nextPageButton);

            // Panel de ordenación en la fila inferior
            JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JComboBox<String> sortOrderCombo = new JComboBox<>(new String[]{"Mayor a menor", "Menor a mayor"});
            JComboBox<String> sortFieldCombo = new JComboBox<>(headers);
            JButton applySortButton = new JButton("Ordenar");
            sortPanel.add(new JLabel("Ordenar por:"));
            sortPanel.add(sortFieldCombo);
            sortPanel.add(sortOrderCombo);
            sortPanel.add(applySortButton);

            // Panel inferior con dos filas: filtros/paginación y ordenación
            JPanel bottomPanel = new JPanel(new BorderLayout());
            JPanel bottomRow1 = new JPanel(new BorderLayout());
            bottomRow1.add(filterPanel, BorderLayout.WEST);
            bottomRow1.add(pagePanel, BorderLayout.EAST);
            JPanel bottomRow2 = new JPanel(new BorderLayout());
            bottomRow2.add(sortPanel, BorderLayout.WEST);
            bottomPanel.add(bottomRow1, BorderLayout.NORTH);
            bottomPanel.add(bottomRow2, BorderLayout.SOUTH);
            add(bottomPanel, BorderLayout.SOUTH);

            // Actualizar valores únicos al cambiar campo
            filterFieldCombo.addActionListener(e -> {
                filterValueCombo.removeAllItems();
                int fieldIndex = filterFieldCombo.getSelectedIndex();
                java.util.Set<String> values = new java.util.TreeSet<>();
                for (int i = 1; i < rawData.size(); i++) {
                    String[] row = rawData.get(i);
                    if (row.length == headers.length) {
                        values.add(row[fieldIndex]);
                    }
                }
                for (String v : values) filterValueCombo.addItem(v);
            });
            filterFieldCombo.setSelectedIndex(0);

            // Aplicar filtro
            applyFilterButton.addActionListener(e -> {
                int fieldIndex = filterFieldCombo.getSelectedIndex();
                String value = (String) filterValueCombo.getSelectedItem();
                if (value != null) {
                    filteredData = new java.util.ArrayList<>();
                    filteredData.add(headers);
                    for (int i = 1; i < rawData.size(); i++) {
                        String[] row = rawData.get(i);
                        if (row.length == headers.length && row[fieldIndex].equals(value)) {
                            filteredData.add(row);
                        }
                    }
                    currentPage = 1;
                    updateTable();
                }
            });
            // Quitar filtro
            clearFilterButton.addActionListener(e -> {
                filteredData = null;
                currentPage = 1;
                updateTable();
            });

            // Aplicar ordenación
            applySortButton.addActionListener(e -> {
                int sortIndex = sortFieldCombo.getSelectedIndex();
                boolean descending = sortOrderCombo.getSelectedIndex() == 0;
                List<String[]> dataToSort = getCurrentData();
                if (dataToSort.size() <= 1) return;
                List<String[]> rows = new java.util.ArrayList<>(dataToSort.subList(1, dataToSort.size()));
                try {
                    rows.sort((a, b) -> {
                        String va = a[sortIndex].replace(',', '.');
                        String vb = b[sortIndex].replace(',', '.');
                        double da, db;
                        try {
                            da = Double.parseDouble(va);
                            db = Double.parseDouble(vb);
                        } catch (NumberFormatException ex) {
                            return descending ? vb.compareTo(va) : va.compareTo(vb);
                        }
                        return descending ? Double.compare(db, da) : Double.compare(da, db);
                    });
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al ordenar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                List<String[]> sorted = new java.util.ArrayList<>();
                sorted.add(headers);
                sorted.addAll(rows);
                if (filteredData != null) {
                    filteredData = sorted;
                } else {
                    rawData = sorted;
                }
                currentPage = 1;
                updateTable();
            });

            updateTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public String getSelectedCategory() {
        return (String) categoryCombo.getSelectedItem();
    }

    private void changeScale(double factor) {
        zoomFactor *= factor;
        if (chartPanel != null && chartFrame != null) {
            int baseWidth = 800, baseHeight = 600;
            chartPanel.setPreferredSize(new Dimension((int)(baseWidth * zoomFactor), (int)(baseHeight * zoomFactor)));
            chartPanel.revalidate();
            chartFrame.pack();
        }
    }

    // Devuelve los datos actuales (filtrados o no)
    private List<String[]> getCurrentData() {
        return (filteredData != null) ? filteredData : rawData;
    }

    private void updateTable() {
        List<String[]> dataToShow = getCurrentData();
        if (dataToShow == null || dataToShow.isEmpty()) return;
        String[] headers = dataToShow.get(0);
        DefaultTableModel model = new DefaultTableModel(headers, 0);
        int start = (currentPage - 1) * pageSize + 1;
        int end = Math.min(start + pageSize, dataToShow.size());
        for (int i = start; i < end; i++) {
            model.addRow(dataToShow.get(i));
        }
        table.setModel(model);
        int totalPages = (int) Math.ceil((dataToShow.size() - 1) / (double) pageSize);
        pageLabel.setText("Página " + currentPage + " de " + totalPages);
        prevPageButton.setEnabled(currentPage > 1);
        nextPageButton.setEnabled(currentPage < totalPages);
        // Actualizar gráfica si está abierta
        if (chartFrame != null && chartFrame.isVisible()) {
            if (modeCombo.getSelectedIndex() == 0) {
                showBarChartCustom((String) fieldCombo1.getSelectedItem());
            } else {
                showGroupedBarChart((String) fieldCombo1.getSelectedItem(), (String) fieldCombo2.getSelectedItem());
            }
        }
    }

    // Detecta si un campo es cuantitativo (numérico)
    private boolean isQuantitative(String field) {
        int idx = -1;
        for (int i = 0; i < headers.length; i++) {
            if (headers[i].equals(field)) {
                idx = i;
                break;
            }
        }
        if (idx == -1) return false;
        List<String[]> data = getCurrentData();
        for (int i = 1; i < data.size(); i++) {
            String v = data.get(i)[idx].replace(',', '.');
            if (v.isEmpty()) continue;
            try {
                Double.parseDouble(v);
            } catch (NumberFormatException ex) {
                return false;
            }
        }
        return true;
    }

    // Panel dinámico para controles según modo
    private JComboBox<String> chartTypeCombo;
    private void updateDynamicPanel() {
        dynamicPanel.removeAll();
        if (modeCombo.getSelectedIndex() == 0) { // 1 variable
            dynamicPanel.add(new JLabel("Campo:"));
            dynamicPanel.add(fieldCombo1);
            dynamicPanel.add(new JLabel("Entradas:"));
            dynamicPanel.add(entriesCombo);
            dynamicPanel.add(generateChartButton);
        } else { // 2 variables
            dynamicPanel.add(new JLabel("Campo X:"));
            dynamicPanel.add(fieldCombo1);
            dynamicPanel.add(new JLabel("Campo Y:"));
            dynamicPanel.add(fieldCombo2);
            dynamicPanel.add(new JLabel("Entradas:"));
            dynamicPanel.add(entriesCombo);
            // Detectar tipos y mostrar combo de gráficas
            String xField = (String) fieldCombo1.getSelectedItem();
            String yField = (String) fieldCombo2.getSelectedItem();
            boolean xQuant = isQuantitative(xField);
            boolean yQuant = isQuantitative(yField);
            chartTypeCombo = new JComboBox<>();
            if (!xQuant && yQuant) {
                chartTypeCombo.addItem("Barras agrupadas");
                chartTypeCombo.addItem("Boxplot");
            } else if (!xQuant && !yQuant) {
                chartTypeCombo.addItem("Heatmap");
                chartTypeCombo.addItem("Mosaico");
            } else if (xQuant && yQuant) {
                chartTypeCombo.addItem("Dispersión");
                chartTypeCombo.addItem("Líneas");
            } else {
                chartTypeCombo.addItem("No soportado");
            }
            dynamicPanel.add(new JLabel("Tipo de gráfica:"));
            dynamicPanel.add(chartTypeCombo);
            dynamicPanel.add(generateChartButton);
        }
        dynamicPanel.revalidate();
        dynamicPanel.repaint();
    }


    private void updateBarChart() {
        List<String[]> dataToShow = (filteredData != null) ? filteredData : rawData;
        String category = getSelectedCategory();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        int categoryIndex = -1;
        String[] headers = dataToShow.get(0);
        for (int i = 0; i < headers.length; i++) {
            if (headers[i].equals(category)) {
                categoryIndex = i;
                break;
            }
        }
        if (categoryIndex == -1) return;
        java.util.Map<String, Integer> valueCounts = new java.util.HashMap<>();
        int start = (currentPage - 1) * pageSize + 1;
        int end = Math.min(start + pageSize, dataToShow.size());
        for (int i = start; i < end; i++) {
            String[] row = dataToShow.get(i);
            if (row.length != headers.length) continue;
            String value = row[categoryIndex];
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
        }
        if (valueCounts.size() > MAX_BARS_PER_PAGE) {
            chartPanel.setChart(null);
            JOptionPane.showMessageDialog(this, "Demasiados valores individuales en la página (" + valueCounts.size() + "). Limita el nº de elementos por página o elige otra categoría.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (valueCounts.isEmpty()) {
            chartPanel.setChart(null);
            return;
        }
        for (java.util.Map.Entry<String, Integer> entry : valueCounts.entrySet()) {
            dataset.addValue(entry.getValue(), category, entry.getKey());
        }
        JFreeChart barChart = ChartFactory.createBarChart(
                "Frecuencia de valores en: " + category + " (Página " + currentPage + ")",
                category,
                "Cantidad",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false);
        org.jfree.chart.plot.CategoryPlot plot = barChart.getCategoryPlot();
        org.jfree.chart.axis.CategoryAxis axis = plot.getDomainAxis();
        axis.setCategoryLabelPositions(org.jfree.chart.axis.CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 2));
        axis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        axis.setMaximumCategoryLabelWidthRatio(1.0f);
        org.jfree.chart.renderer.category.BarRenderer renderer = (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
        renderer.setDefaultItemLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        renderer.setItemMargin(0.3);
        int baseWidth = 800, baseHeight = 600;
        int chartWidth = Math.max((int)(baseWidth * zoomFactor), valueCounts.size() * 40);
        chartPanel.setPreferredSize(new Dimension(chartWidth, (int)(baseHeight * zoomFactor)));
        chartPanel.setChart(barChart);
        chartPanel.revalidate();
        chartFrame.pack();
    }

    // Gráfica de barras para 1 variable personalizada
    private void showBarChartCustom(String category) {
        List<String[]> dataToShow = getCurrentData();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        int categoryIndex = -1;
        for (int i = 0; i < headers.length; i++) {
            if (headers[i].equals(category)) {
                categoryIndex = i;
                break;
            }
        }
        if (categoryIndex == -1) return;
        java.util.LinkedHashMap<String, String> valueLabels = new java.util.LinkedHashMap<>();
        java.util.LinkedHashMap<String, Integer> valueCounts = new java.util.LinkedHashMap<>();
        int start = (currentPage - 1) * pageSize + 1;
        int end = Math.min(start + pageSize, dataToShow.size());
        for (int i = start; i < end; i++) {
            String[] row = dataToShow.get(i);
            if (row.length != headers.length) continue;
            String value = row[categoryIndex];
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            StringBuilder labelBuilder = new StringBuilder();
            for (int j = 0; j < headers.length; j++) {
                if (j != categoryIndex) {
                    labelBuilder.append(headers[j]).append(": ").append(row[j]).append(" | ");
                }
            }
            valueLabels.put(value, labelBuilder.toString());
        }
        if (valueCounts.size() > MAX_BARS_PER_PAGE) {
            JOptionPane.showMessageDialog(this, "Demasiados valores individuales en la página (" + valueCounts.size() + "). Limita el nº de elementos por página o elige otra categoría.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (valueCounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay datos válidos para la categoría seleccionada en esta página.");
            return;
        }
        for (String key : valueCounts.keySet()) {
            dataset.addValue(valueCounts.get(key), category, key);
        }
        JFreeChart barChart = ChartFactory.createBarChart(
                "Frecuencia de valores en: " + category + " (Página " + currentPage + ")",
                category,
                "Cantidad",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false);
        org.jfree.chart.plot.CategoryPlot plot = barChart.getCategoryPlot();
        org.jfree.chart.axis.CategoryAxis axis = plot.getDomainAxis();
        axis.setCategoryLabelPositions(org.jfree.chart.axis.CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 2));
        axis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        axis.setMaximumCategoryLabelWidthRatio(1.0f);
        org.jfree.chart.renderer.category.BarRenderer renderer = (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
        renderer.setDefaultItemLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        renderer.setItemMargin(0.3);
        renderer.setDefaultToolTipGenerator((dataset1, row, column) -> {
            String key = (String) dataset1.getColumnKey(column);
            String label = valueLabels.getOrDefault(key, "");
            return key + "\n" + label;
        });
        chartPanel = new ChartPanel(barChart);
        int baseWidth = 800, baseHeight = 600;
        int chartWidth = Math.max((int)(baseWidth * zoomFactor), valueCounts.size() * 40);
        chartPanel.setPreferredSize(new Dimension(chartWidth, (int)(baseHeight * zoomFactor)));
        JScrollPane scrollPane = new JScrollPane(chartPanel);
        scrollPane.setPreferredSize(new Dimension(800, 600));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        if (chartFrame != null) chartFrame.dispose();
        chartFrame = new JFrame("Gráfica de barras");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.add(scrollPane);
        chartFrame.pack();
        chartFrame.setLocationRelativeTo(this);
        chartFrame.setVisible(true);
    }

    // Gráfica de barras agrupadas para 2 variables
    private void showGroupedBarChart(String fieldX, String fieldY) {
        List<String[]> dataToShow = getCurrentData();
        int indexX = -1, indexY = -1;
        for (int i = 0; i < headers.length; i++) {
            if (headers[i].equals(fieldX)) indexX = i;
            if (headers[i].equals(fieldY)) indexY = i;
        }
        if (indexX == -1 || indexY == -1) return;
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        int start = (currentPage - 1) * pageSize + 1;
        int end = Math.min(start + pageSize, dataToShow.size());
        for (int i = start; i < end; i++) {
            String[] row = dataToShow.get(i);
            if (row.length != headers.length) continue;
            String xValue = row[indexX];
            String yValueStr = row[indexY].replace(',', '.');
            double yValue;
            try {
                yValue = Double.parseDouble(yValueStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El campo Y debe ser numérico.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            dataset.addValue(yValue, fieldY, xValue);
        }
        JFreeChart barChart = ChartFactory.createBarChart(
                fieldY + " por " + fieldX + " (Página " + currentPage + ")",
                fieldX,
                fieldY,
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false);
        org.jfree.chart.plot.CategoryPlot plot = barChart.getCategoryPlot();
        org.jfree.chart.axis.CategoryAxis axis = plot.getDomainAxis();
        axis.setCategoryLabelPositions(org.jfree.chart.axis.CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 2));
        axis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        axis.setMaximumCategoryLabelWidthRatio(1.0f);
        org.jfree.chart.renderer.category.BarRenderer renderer = (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
        renderer.setDefaultItemLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        renderer.setItemMargin(0.3);
        chartPanel = new ChartPanel(barChart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        JScrollPane scrollPane = new JScrollPane(chartPanel);
        scrollPane.setPreferredSize(new Dimension(800, 600));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        if (chartFrame != null) chartFrame.dispose();
        chartFrame = new JFrame("Gráfica de barras agrupadas");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.add(scrollPane);
        chartFrame.pack();
        chartFrame.setLocationRelativeTo(this);
        chartFrame.setVisible(true);
    }

    // Gráfica de dispersión para 2 variables cuantitativas
    private void showScatterChart(String fieldX, String fieldY) {
        List<String[]> dataToShow = getCurrentData();
        int indexX = -1, indexY = -1;
        for (int i = 0; i < headers.length; i++) {
            if (headers[i].equals(fieldX)) indexX = i;
            if (headers[i].equals(fieldY)) indexY = i;
        }
        if (indexX == -1 || indexY == -1) return;
        org.jfree.data.xy.XYSeries series = new org.jfree.data.xy.XYSeries(fieldX + " vs " + fieldY);
        int start = (currentPage - 1) * pageSize + 1;
        int end = Math.min(start + pageSize, dataToShow.size());
        for (int i = start; i < end; i++) {
            String[] row = dataToShow.get(i);
            if (row.length != headers.length) continue;
            try {
                double x = Double.parseDouble(row[indexX].replace(',', '.'));
                double y = Double.parseDouble(row[indexY].replace(',', '.'));
                series.add(x, y);
            } catch (NumberFormatException ex) {
                // Ignorar valores no numéricos
            }
        }
        org.jfree.data.xy.XYSeriesCollection dataset = new org.jfree.data.xy.XYSeriesCollection(series);
        JFreeChart scatterChart = org.jfree.chart.ChartFactory.createScatterPlot(
                fieldX + " vs " + fieldY + " (Página " + currentPage + ")",
                fieldX,
                fieldY,
                dataset,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true, true, false);
        chartPanel = new ChartPanel(scatterChart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        JScrollPane scrollPane = new JScrollPane(chartPanel);
        scrollPane.setPreferredSize(new Dimension(800, 600));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        if (chartFrame != null) chartFrame.dispose();
        chartFrame = new JFrame("Gráfica de dispersión");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.add(scrollPane);
        chartFrame.pack();
        chartFrame.setLocationRelativeTo(this);
        chartFrame.setVisible(true);
    }
}
