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
            for (int i = 1; i < rawData.size(); i++) {
                model.addRow(rawData.get(i));
            }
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
            add(topPanel, BorderLayout.NORTH);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando datos: " + e.getMessage());
        }
    }

    public String getSelectedCategory() {
        return (String) categoryCombo.getSelectedItem();
    }

    public void showBarChart() {
        String category = getSelectedCategory();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        int categoryIndex = -1;
        String[] headers = rawData.get(0);
        for (int i = 0; i < headers.length; i++) {
            if (headers[i].equals(category)) {
                categoryIndex = i;
                break;
            }
        }
        if (categoryIndex == -1) return;
        java.util.Map<String, Integer> valueCounts = new java.util.HashMap<>();
        for (int i = 1; i < rawData.size(); i++) {
            String[] row = rawData.get(i);
            if (row.length != headers.length) continue;
            String value = row[categoryIndex];
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
        }
        if (valueCounts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay datos válidos para la categoría seleccionada.");
            return;
        }
        for (java.util.Map.Entry<String, Integer> entry : valueCounts.entrySet()) {
            dataset.addValue(entry.getValue(), category, entry.getKey());
        }
        JFreeChart barChart = ChartFactory.createBarChart(
                "Frecuencia de valores en: " + category,
                category,
                "Cantidad",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false);
        // Mejorar legibilidad de etiquetas y espacio entre barras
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

    private void changeScale(double factor) {
        zoomFactor *= factor;
        if (chartPanel != null && chartFrame != null) {
            int baseWidth = 800, baseHeight = 600;
            chartPanel.setPreferredSize(new Dimension((int)(baseWidth * zoomFactor), (int)(baseHeight * zoomFactor)));
            chartPanel.revalidate();
            chartFrame.pack();
        }
    }
}
