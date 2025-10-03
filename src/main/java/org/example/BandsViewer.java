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

            categoryCombo = new JComboBox<>(headers);
            JButton barChartButton = new JButton("Mostrar gráfica de barras");
            JButton zoomInButton = new JButton("Aumentar escala");
            JButton zoomOutButton = new JButton("Reducir escala");
            barChartButton.addActionListener(e -> showBarChart());
            zoomInButton.addActionListener(e -> changeScale(1.2));
            zoomOutButton.addActionListener(e -> changeScale(0.8));
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topPanel.add(new JLabel("Selecciona categoría:"));
            topPanel.add(categoryCombo);
            topPanel.add(barChartButton);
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

            // Navegación de páginas (ahora alineada a la derecha)
            prevPageButton = new JButton("Anterior");
            nextPageButton = new JButton("Siguiente");
            pageLabel = new JLabel();
            prevPageButton.addActionListener(e -> {
                if (currentPage > 1) {
                    currentPage--;
                    updateTable();
                }
            });
            nextPageButton.addActionListener(e -> {
                int totalPages = (int) Math.ceil((rawData.size() - 1) / (double) pageSize);
                if (currentPage < totalPages) {
                    currentPage++;
                    updateTable();
                }
            });
            JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            pagePanel.add(prevPageButton);
            pagePanel.add(pageLabel);
            pagePanel.add(nextPageButton);
            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.add(pagePanel, BorderLayout.EAST);
            add(bottomPanel, BorderLayout.SOUTH);

            // Panel de filtros debajo de la tabla
            filterFieldCombo = new JComboBox<>(headers);
            filterValueCombo = new JComboBox<>();
            applyFilterButton = new JButton("Aplicar filtro");
            cancelFilterButton = new JButton("Cancelar filtro");
            JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            filterPanel.add(new JLabel("Filtrar por campo:"));
            filterPanel.add(filterFieldCombo);
            filterPanel.add(new JLabel("Valor:"));
            filterPanel.add(filterValueCombo);
            filterPanel.add(applyFilterButton);
            filterPanel.add(cancelFilterButton);
            add(filterPanel, BorderLayout.AFTER_LAST_LINE);

            // Rellenar valores únicos al cambiar campo
            filterFieldCombo.addActionListener(e -> {
                String selectedField = (String) filterFieldCombo.getSelectedItem();
                filterValueCombo.removeAllItems();
                int fieldIndex = -1;
                for (int i = 0; i < headers.length; i++) {
                    if (headers[i].equals(selectedField)) {
                        fieldIndex = i;
                        break;
                    }
                }
                java.util.Set<String> values = new java.util.TreeSet<>();
                for (int i = 1; i < rawData.size(); i++) {
                    String[] row = rawData.get(i);
                    if (row.length == headers.length) {
                        values.add(row[fieldIndex]);
                    }
                }
                for (String v : values) filterValueCombo.addItem(v);
            });
            // Inicializar valores únicos del primer campo
            filterFieldCombo.setSelectedIndex(0);

            applyFilterButton.addActionListener(e -> {
                filterField = (String) filterFieldCombo.getSelectedItem();
                filterValue = (String) filterValueCombo.getSelectedItem();
                if (filterField != null && filterValue != null) {
                    int fieldIndex = -1;
                    for (int i = 0; i < headers.length; i++) {
                        if (headers[i].equals(filterField)) {
                            fieldIndex = i;
                            break;
                        }
                    }
                    filteredData = new java.util.ArrayList<>();
                    filteredData.add(headers);
                    for (int i = 1; i < rawData.size(); i++) {
                        String[] row = rawData.get(i);
                        if (row.length == headers.length && row[fieldIndex].equals(filterValue)) {
                            filteredData.add(row);
                        }
                    }
                    currentPage = 1;
                    updateTable();
                }
            });
            cancelFilterButton.addActionListener(e -> {
                filterField = null;
                filterValue = null;
                filteredData = null;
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

    private void updateTable() {
        List<String[]> dataToShow = (filteredData != null) ? filteredData : rawData;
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
            updateBarChart();
        }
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

    public void showBarChart() {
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
            JOptionPane.showMessageDialog(this, "Demasiados valores individuales en la página (" + valueCounts.size() + "). Limita el nº de elementos por página o elige otra categoría.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (valueCounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay datos válidos para la categoría seleccionada en esta página.");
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
        axis.setCategoryLabelPositions(org.jfree.chart.axis.CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 2)); // Rotar 90° vertical
        axis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        axis.setMaximumCategoryLabelWidthRatio(1.0f);
        org.jfree.chart.renderer.category.BarRenderer renderer = (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
        renderer.setDefaultItemLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        renderer.setItemMargin(0.3); // Más espacio entre barras
        chartPanel = new ChartPanel(barChart);
        int baseWidth = 800, baseHeight = 600;
        int chartWidth = Math.max((int)(baseWidth * zoomFactor), valueCounts.size() * 40); // Asegura espacio por barra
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
}
